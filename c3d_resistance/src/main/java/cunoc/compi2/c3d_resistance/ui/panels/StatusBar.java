package cunoc.compi2.c3d_resistance.ui.panels;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;
import javax.swing.border.MatteBorder;

public final class StatusBar extends JPanel {

    private final JLabel messageLabel;
    private final JLabel languageLabel;
    private final JLabel caretLabel;
    private final JLabel encodingLabel;
    private final JLabel themeLabel;

    public StatusBar() {
        super(new BorderLayout());
        setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(1, 0, 0, 0, borderColor()),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));

        Font font = new Font("Segoe UI", Font.PLAIN, 12);
        messageLabel = new JLabel("Listo");
        messageLabel.setFont(font);
        languageLabel = new JLabel("Sin archivo");
        caretLabel = new JLabel("Ln 1, Col 1");
        encodingLabel = new JLabel("UTF-8");
        themeLabel = new JLabel("Claro");
        for (JLabel label : new JLabel[]{languageLabel, caretLabel, encodingLabel, themeLabel}) {
            label.setFont(font);
        }

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        right.add(languageLabel);
        right.add(separator());
        right.add(caretLabel);
        right.add(separator());
        right.add(encodingLabel);
        right.add(separator());
        right.add(themeLabel);
        right.add(Box.createHorizontalStrut(4));

        add(messageLabel, BorderLayout.WEST);
        add(right, BorderLayout.EAST);
    }

    public void setMessage(String message) {
        messageLabel.setText(message == null || message.isBlank() ? "Listo" : message);
    }

    public void setLanguage(String language) {
        languageLabel.setText(language == null || language.isBlank() ? "Sin archivo" : language);
    }

    public void setCaret(int line, int column) {
        caretLabel.setText("Ln " + line + ", Col " + column);
    }

    public void setTheme(String theme) {
        themeLabel.setText(theme);
    }

    public void setEncoding(String encoding) {
        encodingLabel.setText(encoding);
    }

    private static JLabel separator() {
        JLabel label = new JLabel("|");
        label.setForeground(new Color(0x8A94A6));
        return label;
    }

    private static Color borderColor() {
        Color color = UIManager.getColor("Component.borderColor");
        return color != null ? color : new Color(0x3C3F41);
    }
}
