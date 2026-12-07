package cunoc.compi2.c3d_resistance.ui.panels;

import cunoc.compi2.c3d_resistance.ui.highlight.LanguageTokenMakerFactory;
import cunoc.compi2.c3d_resistance.ui.util.Icons;
import cunoc.compi2.c3d_resistance.ui.workspace.WorkspaceManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;

public final class EditorTabsPanel extends JPanel {

    private static final Color ACCENT = new Color(0x4C8DFF);

    private final JTabbedPane tabs;
    private final Map<Path, EditorPanel> editors = new LinkedHashMap<>();
    private final Map<EditorPanel, TabHeader> headers = new HashMap<>();
    private final WelcomePanel welcome;
    private final BiConsumer<Integer, Integer> caretConsumer;
    private boolean dark;
    private Font editorFont = EditorPanel.defaultEditorFont();
    private Consumer<EditorPanel> onActiveEditorChanged;

    public EditorTabsPanel(boolean dark, BiConsumer<Integer, Integer> caretConsumer,
            Runnable openFolderAction, Runnable newFileAction, Runnable aboutAction) {
        super(new BorderLayout());
        this.dark = dark;
        this.caretConsumer = caretConsumer;
        this.tabs = new JTabbedPane();
        this.tabs.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
        this.welcome = new WelcomePanel(openFolderAction, newFileAction, aboutAction);
        this.tabs.addTab("Inicio", Icons.app(16), welcome);
        this.tabs.addChangeListener(e -> fireActiveEditor());
        add(tabs, BorderLayout.CENTER);
    }

    public void setOnActiveEditorChanged(Consumer<EditorPanel> onActiveEditorChanged) {
        this.onActiveEditorChanged = onActiveEditorChanged;
    }

    public boolean openFile(Path file) {
        Path normalized = file.toAbsolutePath().normalize();
        EditorPanel existing = editors.get(normalized);
        if (existing != null) {
            tabs.setSelectedComponent(existing);
            return true;
        }
        String content;
        try {
            content = WorkspaceManager.read(normalized);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo abrir el archivo:\n" + normalized + "\n\n" + ex.getMessage(),
                    "Error al abrir", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        removeWelcome();
        EditorPanel editor = new EditorPanel(normalized, content, dark, caretConsumer);
        editor.applyFont(editorFont);
        editor.setOnDirtyChanged(() -> updateTabHeader(editor));
        editors.put(normalized, editor);
        tabs.addTab(normalized.getFileName().toString(),
                Icons.file(LanguageTokenMakerFactory.extension(normalized)), editor);
        int index = tabs.indexOfComponent(editor);
        TabHeader header = new TabHeader(editor);
        headers.put(editor, header);
        tabs.setTabComponentAt(index, header.panel);
        updateTabHeader(editor);
        tabs.setSelectedComponent(editor);
        return true;
    }

    public EditorPanel getSelectedEditor() {
        Component selected = tabs.getSelectedComponent();
        return selected instanceof EditorPanel editor ? editor : null;
    }

    public boolean saveCurrent() {
        EditorPanel editor = getSelectedEditor();
        return editor != null && saveEditor(editor);
    }

    public boolean saveCurrentAs() {
        EditorPanel editor = getSelectedEditor();
        if (editor == null) {
            return false;
        }
        Path target = WorkspaceManager.chooseSaveFile(this, editor.getFile().getFileName().toString());
        if (target == null) {
            return false;
        }
        try {
            WorkspaceManager.write(target, editor.getText());
            Path oldPath = editor.getFile();
            editors.remove(oldPath);
            editor.setFile(target.toAbsolutePath().normalize());
            editors.put(editor.getFile(), editor);
            editor.markSaved();
            updateTabHeader(editor);
            return true;
        } catch (IOException ex) {
            showError("No se pudo guardar el archivo.", ex);
            return false;
        }
    }

    public boolean closeCurrent() {
        EditorPanel editor = getSelectedEditor();
        return editor == null || closeEditor(editor);
    }

    public boolean closeFile(Path file) {
        EditorPanel editor = editors.get(file.toAbsolutePath().normalize());
        return editor == null || closeEditor(editor);
    }

    public void renameOpenFile(Path oldPath, Path newPath) {
        EditorPanel editor = editors.remove(oldPath.toAbsolutePath().normalize());
        if (editor != null) {
            editor.setFile(newPath.toAbsolutePath().normalize());
            editors.put(editor.getFile(), editor);
            updateTabHeader(editor);
        }
    }

    public boolean canCloseAll() {
        for (EditorPanel editor : new ArrayList<>(editors.values())) {
            if (editor.isDirty()) {
                tabs.setSelectedComponent(editor);
                if (!confirmClose(editor)) {
                    return false;
                }
            }
        }
        return true;
    }

    public boolean hasOpenEditors() {
        return !editors.isEmpty();
    }

    public int getDirtyCount() {
        int count = 0;
        for (EditorPanel editor : editors.values()) {
            if (editor.isDirty()) {
                count++;
            }
        }
        return count;
    }

    public void applyTheme(boolean dark) {
        this.dark = dark;
        for (EditorPanel editor : editors.values()) {
            editor.applyTheme(dark);
        }
        welcome.repaint();
    }

    public void applyFont(Font font) {
        this.editorFont = font;
        for (EditorPanel editor : editors.values()) {
            editor.applyFont(font);
        }
    }

    private boolean saveEditor(EditorPanel editor) {
        try {
            WorkspaceManager.write(editor.getFile(), editor.getText());
            editor.markSaved();
            updateTabHeader(editor);
            return true;
        } catch (IOException ex) {
            showError("No se pudo guardar el archivo.", ex);
            return false;
        }
    }

    private boolean closeEditor(EditorPanel editor) {
        if (!confirmClose(editor)) {
            return false;
        }
        editors.remove(editor.getFile());
        headers.remove(editor);
        tabs.remove(editor);
        if (editors.isEmpty()) {
            showWelcome();
        }
        fireActiveEditor();
        return true;
    }

    private boolean confirmClose(EditorPanel editor) {
        if (!editor.isDirty()) {
            return true;
        }
        tabs.setSelectedComponent(editor);
        Object[] options = {"Guardar", "No guardar", "Cancelar"};
        int choice = JOptionPane.showOptionDialog(this,
                "El archivo \"" + editor.getFile().getFileName() + "\" tiene cambios sin guardar.\n"
                        + "¿Deseas guardarlos antes de cerrar?",
                "Cerrar archivo", JOptionPane.YES_NO_CANCEL_OPTION,
                JOptionPane.WARNING_MESSAGE, null, options, options[0]);
        if (choice == 0) {
            return saveEditor(editor);
        }
        return choice == 1;
    }

    private void updateTabHeader(EditorPanel editor) {
        TabHeader header = headers.get(editor);
        if (header != null) {
            header.update(editor);
        }
    }

    private void fireActiveEditor() {
        EditorPanel editor = getSelectedEditor();
        if (editor != null) {
            editor.reportCaret();
        }
        if (onActiveEditorChanged != null) {
            onActiveEditorChanged.accept(editor);
        }
    }

    private void removeWelcome() {
        if (tabs.indexOfComponent(welcome) >= 0) {
            tabs.remove(welcome);
        }
    }

    private void showWelcome() {
        if (tabs.indexOfComponent(welcome) < 0) {
            tabs.addTab("Inicio", Icons.app(16), welcome);
        }
        tabs.setSelectedComponent(welcome);
    }

    private void showError(String message, Exception ex) {
        JOptionPane.showMessageDialog(this, message + "\n\n" + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }

    private final class TabHeader {

        private final JPanel panel;
        private final JLabel nameLabel;
        private final JLabel dirtyLabel;
        private final JButton closeButton;

        private TabHeader(EditorPanel editor) {
            panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
            panel.setOpaque(false);
            panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

            nameLabel = new JLabel();
            nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            nameLabel.setVerticalAlignment(SwingConstants.CENTER);

            dirtyLabel = new JLabel("●");
            dirtyLabel.setForeground(ACCENT);
            dirtyLabel.setToolTipText("Cambios sin guardar");

            closeButton = new JButton(Icons.close());
            closeButton.setBorderPainted(false);
            closeButton.setContentAreaFilled(false);
            closeButton.setFocusable(false);
            closeButton.setPreferredSize(new Dimension(18, 18));
            closeButton.setToolTipText("Cerrar");
            closeButton.putClientProperty("JButton.buttonType", "toolBarButton");
            closeButton.addActionListener(e -> closeEditor(editor));

            MouseAdapter selectListener = new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    tabs.setSelectedComponent(editor);
                }
            };
            panel.addMouseListener(selectListener);
            nameLabel.addMouseListener(selectListener);
            dirtyLabel.addMouseListener(selectListener);

            panel.add(nameLabel);
            panel.add(dirtyLabel);
            panel.add(closeButton);
            update(editor);
        }

        private void update(EditorPanel editor) {
            Path file = editor.getFile();
            nameLabel.setIcon(Icons.file(LanguageTokenMakerFactory.extension(file)));
            nameLabel.setText(file.getFileName().toString());
            nameLabel.setToolTipText(file.toString());
            dirtyLabel.setVisible(editor.isDirty());
            panel.setToolTipText(file.toString());
        }
    }
}
