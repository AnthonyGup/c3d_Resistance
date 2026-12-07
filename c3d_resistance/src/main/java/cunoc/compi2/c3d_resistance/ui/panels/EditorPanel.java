package cunoc.compi2.c3d_resistance.ui.panels;

import cunoc.compi2.c3d_resistance.ui.highlight.LanguageTokenMakerFactory;
import cunoc.compi2.c3d_resistance.ui.theme.ThemeManager;
import cunoc.compi2.c3d_resistance.ui.util.Icons;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.nio.file.Path;
import java.util.function.BiConsumer;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.event.CaretEvent;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.BadLocationException;
import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;
import org.fife.ui.rtextarea.RTextScrollPane;

public final class EditorPanel extends JPanel {

    private static final Color MUTED = new Color(0x8A94A6);

    private final RSyntaxTextArea textArea;
    private final RTextScrollPane scrollPane;
    private final JLabel nameLabel;
    private final JLabel directoryLabel;
    private final JLabel languageLabel;
    private Path file;
    private boolean dark;
    private boolean dirty;
    private boolean loading;
    private Runnable onDirtyChanged;
    private BiConsumer<Integer, Integer> onCaretChanged;

    public EditorPanel(Path file, String content, boolean dark,
            BiConsumer<Integer, Integer> onCaretChanged) {
        super(new BorderLayout());
        this.file = file;
        this.dark = dark;
        this.onCaretChanged = onCaretChanged;
        this.textArea = new RSyntaxTextArea();
        this.scrollPane = new RTextScrollPane(textArea);

        textArea.setSyntaxEditingStyle(LanguageTokenMakerFactory.styleFor(file));
        textArea.setFont(defaultEditorFont());
        loading = true;
        textArea.setText(content);
        textArea.setCaretPosition(0);
        textArea.discardAllEdits();
        loading = false;
        ThemeManager.styleEditor(textArea, dark);
        textArea.setFont(defaultEditorFont());

        scrollPane.setLineNumbersEnabled(true);
        scrollPane.setFoldIndicatorEnabled(true);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        nameLabel = new JLabel();
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        directoryLabel = new JLabel();
        directoryLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        directoryLabel.setForeground(MUTED);
        languageLabel = new JLabel();
        languageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        languageLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x3C4048)),
                BorderFactory.createEmptyBorder(3, 8, 3, 8)));

        JPanel breadcrumb = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        breadcrumb.setOpaque(false);
        breadcrumb.add(nameLabel);
        breadcrumb.add(directoryLabel);

        JPanel header = new JPanel(new BorderLayout(8, 0));
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0x3C4048)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        header.add(breadcrumb, BorderLayout.WEST);
        header.add(languageLabel, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        refreshHeader();

        textArea.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                markDirty();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                markDirty();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                markDirty();
            }
        });

        textArea.addCaretListener(this::caretMoved);
    }

    public static Font defaultEditorFont() {
        String family = System.getProperty("os.name", "").toLowerCase().contains("win")
                ? "Consolas" : "Monospaced";
        return new Font(family, Font.PLAIN, 14);
    }

    public void setOnDirtyChanged(Runnable onDirtyChanged) {
        this.onDirtyChanged = onDirtyChanged;
    }

    public void setOnCaretChanged(BiConsumer<Integer, Integer> onCaretChanged) {
        this.onCaretChanged = onCaretChanged;
        reportCaret();
    }

    public void reportCaret() {
        if (onCaretChanged != null) {
            onCaretChanged.accept(getCaretLine(), getCaretColumn());
        }
    }

    public RSyntaxTextArea getTextArea() {
        return textArea;
    }

    public Path getFile() {
        return file;
    }

    public String getText() {
        return textArea.getText();
    }

    public boolean isDirty() {
        return dirty;
    }

    public int getCaretLine() {
        return textArea.getCaretLineNumber() + 1;
    }

    public int getCaretColumn() {
        return textArea.getCaretOffsetFromLineStart() + 1;
    }

    public void setFile(Path file) {
        this.file = file;
        textArea.setSyntaxEditingStyle(LanguageTokenMakerFactory.styleFor(file));
        refreshHeader();
    }

    public void markSaved() {
        dirty = false;
        notifyDirty();
    }

    public void setText(String content) {
        loading = true;
        textArea.setText(content);
        textArea.setCaretPosition(0);
        textArea.discardAllEdits();
        loading = false;
        dirty = false;
        notifyDirty();
        reportCaret();
    }

    public void applyTheme(boolean dark) {
        this.dark = dark;
        Font font = textArea.getFont();
        ThemeManager.styleEditor(textArea, dark);
        textArea.setFont(font);
    }

    public void applyFont(Font font) {
        textArea.setFont(font);
    }

    public void goTo(int line, int column) {
        try {
            int lineIndex = Math.max(0, Math.min(line - 1, textArea.getLineCount() - 1));
            int start = textArea.getLineStartOffset(lineIndex);
            int end = textArea.getLineEndOffset(lineIndex);
            int offset = Math.min(start + Math.max(0, column - 1), end);
            textArea.setCaretPosition(offset);
            textArea.requestFocusInWindow();
        } catch (BadLocationException ignored) {
        }
    }

    private void refreshHeader() {
        String extension = LanguageTokenMakerFactory.extension(file);
        nameLabel.setIcon(Icons.file(extension));
        nameLabel.setText(file.getFileName().toString());
        Path parent = file.getParent();
        directoryLabel.setText(parent == null ? "" : parent.toString());
        languageLabel.setText(LanguageTokenMakerFactory.displayName(file));
    }

    private void markDirty() {
        if (!loading && !dirty) {
            dirty = true;
            notifyDirty();
        }
        reportCaret();
    }

    private void notifyDirty() {
        if (onDirtyChanged != null) {
            onDirtyChanged.run();
        }
    }

    private void caretMoved(CaretEvent event) {
        reportCaret();
    }

    public boolean isDark() {
        return dark;
    }
}
