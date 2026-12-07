package cunoc.compi2.c3d_resistance.ui.dialogs;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.event.ChangeListener;

public final class PreferencesDialog extends JDialog {

    private final JRadioButton lightTheme;
    private final JRadioButton darkTheme;
    private final JComboBox<String> fontFamily;
    private final JSpinner fontSize;
    private boolean accepted;
    private boolean dark;

    public PreferencesDialog(Component parent, boolean dark, String family, int size) {
        super(ownerOf(parent), "Preferencias", Dialog.ModalityType.APPLICATION_MODAL);
        this.dark = dark;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        lightTheme = new JRadioButton("Claro");
        darkTheme = new JRadioButton("Oscuro");
        ButtonGroup group = new ButtonGroup();
        group.add(lightTheme);
        group.add(darkTheme);
        lightTheme.setSelected(!dark);
        darkTheme.setSelected(dark);

        DefaultComboBoxModel<String> familyModel = new DefaultComboBoxModel<>(
                new String[]{"Consolas", "JetBrains Mono", "Cascadia Code", "Monospaced", "Courier New"});
        if (family != null && familyModel.getIndexOf(family) < 0) {
            familyModel.insertElementAt(family, 0);
        }
        fontFamily = new JComboBox<>(familyModel);
        if (family != null) {
            fontFamily.setSelectedItem(family);
        }
        fontFamily.setPreferredSize(new java.awt.Dimension(170, 28));
        fontSize = new JSpinner(new SpinnerNumberModel(Math.max(10, size), 10, 28, 1));
        fontSize.setPreferredSize(new java.awt.Dimension(70, 28));

        JLabel preview = new JLabel("Aa Bb Cc 0123");
        preview.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x3C4048)),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));

        JLabel title = new JLabel("Preferencias");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        JLabel description = new JLabel("Personaliza la apariencia y la tipografía del editor.");
        description.setForeground(new Color(0x8A94A6));
        description.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JLabel appearance = section("Apariencia");
        JPanel themeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        themeRow.setOpaque(false);
        themeRow.add(lightTheme);
        themeRow.add(darkTheme);

        JLabel editor = section("Editor");
        JPanel fontRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        fontRow.setOpaque(false);
        fontRow.add(new JLabel("Fuente:"));
        fontRow.add(fontFamily);
        fontRow.add(new JLabel("Tamaño:"));
        fontRow.add(fontSize);

        Runnable updatePreview = () -> {
            int previewSize = Math.min(18, (Integer) fontSize.getValue());
            preview.setFont(new Font((String) fontFamily.getSelectedItem(), Font.PLAIN, previewSize));
        };
        fontFamily.addActionListener(e -> updatePreview.run());
        fontSize.addChangeListener((ChangeListener) e -> updatePreview.run());
        updatePreview.run();

        JButton cancel = new JButton("Cancelar");
        JButton apply = new JButton("Aplicar");
        apply.putClientProperty("JButton.buttonType", "roundRect");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(cancel);
        buttons.add(apply);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(20, 24, 18, 24));
        content.add(title);
        content.add(Box.createVerticalStrut(4));
        content.add(description);
        content.add(Box.createVerticalStrut(18));
        content.add(appearance);
        content.add(Box.createVerticalStrut(6));
        content.add(themeRow);
        content.add(Box.createVerticalStrut(18));
        content.add(editor);
        content.add(Box.createVerticalStrut(6));
        content.add(fontRow);
        content.add(Box.createVerticalStrut(12));
        content.add(preview);
        content.add(Box.createVerticalStrut(16));
        content.add(buttons);

        apply.addActionListener(e -> {
            this.dark = darkTheme.isSelected();
            accepted = true;
            dispose();
        });
        cancel.addActionListener(e -> dispose());

        setContentPane(content);
        getRootPane().setDefaultButton(apply);
        pack();
        setResizable(false);
        setLocationRelativeTo(parent);
    }

    public boolean isAccepted() {
        return accepted;
    }

    public boolean isDark() {
        return dark;
    }

    public String getFontFamily() {
        return (String) fontFamily.getSelectedItem();
    }

    public int getFontSize() {
        return (Integer) fontSize.getValue();
    }

    private JLabel section(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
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
