package cunoc.compi2.c3d_resistance.ui.dialogs;

import cunoc.compi2.c3d_resistance.ui.util.Icons;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public final class AboutDialog extends JDialog {

    public AboutDialog(Component parent) {
        super(ownerOf(parent), "Acerca de c3d_Resistance", Dialog.ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JLabel icon = new JLabel(Icons.app(56));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("c3d_Resistance");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel version = new JLabel("Versión 0.1.0");
        version.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        version.setForeground(new Color(0x8A94A6));
        version.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel description = new JLabel("<html><div style='text-align:center;width:430px'>"
                + "Entorno de desarrollo para los lenguajes Y?, Zetariano y Pig Latin. "
                + "Incluye editor con resaltado de sintaxis, explorador de archivos, "
                + "consola y paneles de reportes."
                + "</div></html>");
        description.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        description.setForeground(new Color(0x8A94A6));
        description.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel chips = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 4));
        chips.setOpaque(false);
        chips.add(chip("Java 21"));
        chips.add(chip("ANTLR 4"));
        chips.add(chip("FlatLaf"));
        chips.add(chip("RSyntaxTextArea"));
        chips.add(chip("Maven"));

        JLabel project = new JLabel("Proyecto de Compiladores 2");
        project.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        project.setForeground(new Color(0x8A94A6));
        project.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton close = new JButton("Cerrar");
        close.putClientProperty("JButton.buttonType", "roundRect");
        close.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttons.setOpaque(false);
        buttons.add(close);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(24, 30, 20, 30));
        content.add(icon);
        content.add(Box.createVerticalStrut(12));
        content.add(title);
        content.add(Box.createVerticalStrut(4));
        content.add(version);
        content.add(Box.createVerticalStrut(18));
        content.add(description);
        content.add(Box.createVerticalStrut(16));
        content.add(chips);
        content.add(Box.createVerticalStrut(8));
        content.add(project);
        content.add(Box.createVerticalStrut(16));
        content.add(buttons);

        setContentPane(content);
        getRootPane().setDefaultButton(close);
        pack();
        setResizable(false);
        setLocationRelativeTo(parent);
    }

    private JLabel chip(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        label.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x3C4048)),
                BorderFactory.createEmptyBorder(4, 9, 4, 9)));
        return label;
    }

    private static Window ownerOf(Component parent) {
        if (parent == null) {
            return null;
        }
        Window window = SwingUtilities.getWindowAncestor(parent);
        return window != null ? window : parent instanceof Window w ? w : null;
    }
}
