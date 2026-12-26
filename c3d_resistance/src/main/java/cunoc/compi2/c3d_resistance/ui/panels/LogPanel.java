package cunoc.compi2.c3d_resistance.ui.panels;

import cunoc.compi2.c3d_resistance.ui.util.Icons;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.UIManager;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultStyledDocument;
import javax.swing.text.Style;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

public final class LogPanel extends JPanel {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final Color SUCCESS = new Color(0x3FB27F);
    private static final Color WARNING = new Color(0xE3A33B);
    private static final Color ERROR = new Color(0xE06C5A);
    private static final Color MUTED = new Color(0x8A94A6);

    private final JTextPane textPane;
    private final StyledDocument document;

    public LogPanel() {
        super(new BorderLayout());
        document = new DefaultStyledDocument();
        textPane = new JTextPane(document);
        textPane.setEditable(false);
        textPane.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        textPane.setFont(new Font("Consolas", Font.PLAIN, 12));

        JButton clearButton = new JButton(Icons.trash());
        clearButton.setToolTipText("Limpiar consola");
        clearButton.setFocusable(false);
        clearButton.putClientProperty("JButton.buttonType", "toolBarButton");
        clearButton.addActionListener(e -> clear());

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        toolbar.add(clearButton, BorderLayout.EAST);

        JScrollPane scrollPane = new JScrollPane(textPane);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        add(toolbar, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        createStyles();
    }

    public void info(String message) {
        append(message, "info");
    }

    public void print(String message) {
        if (message == null || message.isEmpty()) {
            return;
        }
        try {
            document.insertString(document.getLength(), message, document.getStyle("info"));
            textPane.setCaretPosition(document.getLength());
        } catch (BadLocationException ignored) {
        }
    }

    public void success(String message) {
        append(message, "success");
    }

    public void warning(String message) {
        append(message, "warning");
    }

    public void error(String message) {
        append(message, "error");
    }

    public String input(String prompt) {
        String value = JOptionPane.showInputDialog(this, prompt, "Entrada", JOptionPane.QUESTION_MESSAGE);
        if (value != null) {
            info("> " + prompt + " " + value);
        }
        return value;
    }

    public void clear() {
        try {
            document.remove(0, document.getLength());
        } catch (BadLocationException ignored) {
        }
    }

    public void applyTheme(boolean dark) {
        Style info = document.getStyle("info");
        StyleConstants.setForeground(info, foreground());
        textPane.setBackground(background());
        textPane.setForeground(foreground());
        textPane.repaint();
    }

    public void applyFont(Font font) {
        for (String name : new String[]{"info", "success", "warning", "error", "timestamp"}) {
            Style style = document.getStyle(name);
            StyleConstants.setFontFamily(style, font.getFamily());
            StyleConstants.setFontSize(style, name.equals("timestamp") ? Math.max(10, font.getSize() - 1) : font.getSize());
        }
    }

    private void append(String message, String styleName) {
        try {
            document.insertString(document.getLength(),
                    "[" + LocalTime.now().format(TIME) + "] ", document.getStyle("timestamp"));
            document.insertString(document.getLength(), message + "\n", document.getStyle(styleName));
            textPane.setCaretPosition(document.getLength());
        } catch (BadLocationException ignored) {
        }
    }

    private void createStyles() {
        Style base = document.addStyle("base", null);
        StyleConstants.setFontFamily(base, "Consolas");
        StyleConstants.setFontSize(base, 12);

        Style timestamp = document.addStyle("timestamp", base);
        StyleConstants.setForeground(timestamp, MUTED);

        Style info = document.addStyle("info", base);
        StyleConstants.setForeground(info, foreground());

        Style success = document.addStyle("success", base);
        StyleConstants.setForeground(success, SUCCESS);

        Style warning = document.addStyle("warning", base);
        StyleConstants.setForeground(warning, WARNING);

        Style error = document.addStyle("error", base);
        StyleConstants.setForeground(error, ERROR);

        textPane.setBackground(background());
        textPane.setForeground(foreground());
    }

    private static Color foreground() {
        Color color = UIManager.getColor("Label.foreground");
        return color != null ? color : new Color(0x1F2328);
    }

    private static Color background() {
        Color color = UIManager.getColor("TextArea.background");
        return color != null ? color : new Color(0xFFFFFF);
    }
}
