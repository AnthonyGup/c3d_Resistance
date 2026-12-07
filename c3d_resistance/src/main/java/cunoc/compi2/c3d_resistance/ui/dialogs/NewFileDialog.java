package cunoc.compi2.c3d_resistance.ui.dialogs;

import cunoc.compi2.c3d_resistance.ui.workspace.WorkspaceManager;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public final class NewFileDialog {

    private NewFileDialog() {
    }

    public static String showDialog(Component parent, String defaultExtension) {
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, "Nuevo archivo", JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JTextField nameField = new JTextField(22);
        nameField.putClientProperty("JTextField.placeholderText", "mi_programa");
        JComboBox<String> extensionBox = new JComboBox<>(
                new String[]{".y", ".z", ".pig", ".c", ".s"});
        extensionBox.setSelectedItem(defaultExtension == null ? ".y" : defaultExtension);
        extensionBox.setPreferredSize(new Dimension(90, 28));

        JLabel title = new JLabel("Crear archivo");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));

        JLabel description = new JLabel("Escribe el nombre y selecciona la extensión del lenguaje.");
        description.setForeground(new Color(0x8A94A6));
        description.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JLabel error = new JLabel(" ");
        error.setForeground(new Color(0xE06C5A));
        error.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        JPanel nameRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        nameRow.setOpaque(false);
        nameRow.add(nameField);
        nameRow.add(extensionBox);

        JButton cancel = new JButton("Cancelar");
        JButton create = new JButton("Crear");
        create.putClientProperty("JButton.buttonType", "roundRect");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(cancel);
        buttons.add(create);

        JPanel content = new JPanel();
        content.setBorder(BorderFactory.createEmptyBorder(20, 22, 18, 22));
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.add(title);
        content.add(Box.createVerticalStrut(4));
        content.add(description);
        content.add(Box.createVerticalStrut(16));
        content.add(nameRow);
        content.add(Box.createVerticalStrut(6));
        content.add(error);
        content.add(Box.createVerticalStrut(10));
        content.add(buttons);

        String[] result = {null};
        Runnable accept = () -> {
            String name = WorkspaceManager.sanitizeName(nameField.getText());
            if (name == null) {
                error.setText("El nombre no es válido.");
                nameField.requestFocusInWindow();
                return;
            }
            if (!name.contains(".")) {
                name = name + extensionBox.getSelectedItem();
            }
            result[0] = name;
            dialog.dispose();
        };

        create.addActionListener(e -> accept.run());
        cancel.addActionListener(e -> dialog.dispose());
        nameField.addActionListener(e -> accept.run());
        nameField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                error.setText(" ");
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                error.setText(" ");
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                error.setText(" ");
            }
        });

        dialog.getRootPane().setDefaultButton(create);
        dialog.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "close");
        dialog.getRootPane().getActionMap().put("close", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                dialog.dispose();
            }
        });

        dialog.setContentPane(content);
        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(parent);
        SwingUtilities.invokeLater(nameField::requestFocusInWindow);
        dialog.setVisible(true);
        return result[0];
    }
}
