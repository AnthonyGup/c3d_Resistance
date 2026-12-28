package cunoc.compi2.c3d_resistance.ui.panels;

import cunoc.compi2.c3d_resistance.ui.theme.ThemeManager;
import cunoc.compi2.c3d_resistance.ui.util.Icons;
import cunoc.compi2.c3d_resistance.ui.workspace.WorkspaceManager;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.io.IOException;
import java.nio.file.Path;
import java.util.function.Consumer;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;
import org.fife.ui.rtextarea.RTextScrollPane;

public final class CodeViewerPanel extends JPanel {

    private final RSyntaxTextArea textArea;
    private final RTextScrollPane scrollPane;
    private final String defaultFileName;
    private final String primaryLabel;
    private final JPanel actions;
    private JButton secondaryButton;
    private Runnable onPrimaryAction;
    private Consumer<String> onStatus;

    public CodeViewerPanel(String title, String syntaxStyle, String defaultFileName,
            String primaryLabel, boolean dark) {
        super(new BorderLayout());
        this.defaultFileName = defaultFileName;
        this.primaryLabel = primaryLabel;

        textArea = new RSyntaxTextArea();
        textArea.setSyntaxEditingStyle(syntaxStyle);
        textArea.setEditable(false);
        textArea.setFont(EditorPanel.defaultEditorFont());
        ThemeManager.styleEditor(textArea, dark);
        textArea.setFont(EditorPanel.defaultEditorFont());
        scrollPane = new RTextScrollPane(textArea);
        scrollPane.setLineNumbersEnabled(true);
        scrollPane.setFoldIndicatorEnabled(false);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));

        actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actions.setOpaque(false);
        actions.add(smallButton("Copiar", Icons.copy(), this::copyToClipboard));
        actions.add(smallButton("Guardar", Icons.download(), this::saveToFile));
        actions.add(smallButton(primaryLabel, primaryLabel.equals("Ejecutar") ? Icons.run() : Icons.compile(),
                this::runPrimaryAction));

        JPanel header = new JPanel(new BorderLayout(8, 0));
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0x3C4048)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        header.add(titleLabel, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        textArea.getInputMap(JComponent.WHEN_FOCUSED)
                .put(KeyStroke.getKeyStroke("ctrl S"), "saveViewer");
        textArea.getActionMap().put("saveViewer", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveToFile();
            }
        });
    }

    public void setOnPrimaryAction(Runnable onPrimaryAction) {
        this.onPrimaryAction = onPrimaryAction;
    }

    public void setOnSecondaryAction(String texto, Icon icono, Runnable onSecondaryAction) {
        if (secondaryButton != null) {
            actions.remove(secondaryButton);
        }
        Runnable accion = onSecondaryAction == null
                ? () -> status(texto + " estará disponible al conectar el backend.")
                : onSecondaryAction;
        secondaryButton = smallButton(texto, icono == null ? Icons.run() : icono, accion);
        actions.add(secondaryButton);
        actions.revalidate();
        actions.repaint();
    }

    public void setOnStatus(Consumer<String> onStatus) {
        this.onStatus = onStatus;
    }

    public void setContent(String content) {
        textArea.setText(content);
        textArea.setCaretPosition(0);
    }

    public String getContent() {
        return textArea.getText();
    }

    public void applyTheme(boolean dark) {
        Font font = textArea.getFont();
        ThemeManager.styleEditor(textArea, dark);
        textArea.setFont(font);
    }

    public void applyFont(Font font) {
        textArea.setFont(font);
    }

    private JButton smallButton(String text, javax.swing.Icon icon, Runnable action) {
        JButton button = new JButton(text, icon);
        button.setFocusable(false);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        button.putClientProperty("JButton.buttonType", "toolBarButton");
        button.addActionListener(e -> action.run());
        return button;
    }

    private void copyToClipboard() {
        String content = textArea.getText();
        if (content == null || content.isBlank()) {
            status("No hay contenido para copiar.");
            return;
        }
        WorkspaceManager.copyText(content);
        status("Código copiado al portapapeles.");
    }

    private void saveToFile() {
        String content = textArea.getText();
        if (content == null) {
            content = "";
        }
        Path target = WorkspaceManager.chooseSaveFile(this, defaultFileName);
        if (target == null) {
            return;
        }
        try {
            WorkspaceManager.write(target, content);
            status("Archivo guardado: " + target.getFileName());
        } catch (IOException ex) {
            status("No se pudo guardar el archivo.");
        }
    }

    private void runPrimaryAction() {
        if (onPrimaryAction != null) {
            onPrimaryAction.run();
        } else {
            status(primaryLabel + " estará disponible al conectar el backend.");
        }
    }

    private void status(String message) {
        if (onStatus != null) {
            SwingUtilities.invokeLater(() -> onStatus.accept(message));
        }
    }
}
