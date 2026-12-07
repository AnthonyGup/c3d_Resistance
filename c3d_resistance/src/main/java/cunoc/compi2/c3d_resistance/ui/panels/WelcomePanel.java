package cunoc.compi2.c3d_resistance.ui.panels;

import cunoc.compi2.c3d_resistance.ui.util.Icons;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;

public final class WelcomePanel extends JPanel {

    private static final Color ACCENT = new Color(0x4C8DFF);

    public WelcomePanel(Runnable openFolderAction, Runnable newFileAction, Runnable aboutAction) {
        super(new GridBagLayout());
        setOpaque(false);
        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel icon = new JLabel(Icons.app(64));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("c3d_Resistance");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Compilador para Y?, Zetariano y Pig Latin");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(0x8A94A6));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel description = new JLabel("<html><div style='text-align:center;width:430px'>"
                + "Explora, edita y analiza tus programas desde un solo entorno. "
                + "Abre una carpeta para comenzar o crea un archivo nuevo."
                + "</div></html>");
        description.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        description.setForeground(new Color(0x8A94A6));
        description.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttons.setOpaque(false);
        buttons.setAlignmentX(Component.CENTER_ALIGNMENT);
        buttons.add(primaryButton("Abrir carpeta", Icons.folder(18), openFolderAction));
        buttons.add(secondaryButton("Nuevo archivo", Icons.newFile(), newFileAction));
        buttons.add(secondaryButton("Acerca de", Icons.info(), aboutAction));

        JPanel chips = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        chips.setOpaque(false);
        chips.setAlignmentX(Component.CENTER_ALIGNMENT);
        chips.add(chip("Y?", Icons.file("y", 16)));
        chips.add(chip("Zetariano", Icons.file("z", 16)));
        chips.add(chip("Pig Latin", Icons.file("pig", 16)));

        content.add(icon);
        content.add(Box.createVerticalStrut(14));
        content.add(title);
        content.add(Box.createVerticalStrut(4));
        content.add(subtitle);
        content.add(Box.createVerticalStrut(18));
        content.add(description);
        content.add(Box.createVerticalStrut(22));
        content.add(buttons);
        content.add(Box.createVerticalStrut(18));
        content.add(chips);
        add(content);
    }

    private JButton primaryButton(String text, javax.swing.Icon icon, Runnable action) {
        JButton button = new JButton(text, icon);
        button.setFocusPainted(false);
        button.setBackground(ACCENT);
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        button.putClientProperty("JButton.buttonType", "roundRect");
        button.addActionListener(e -> action.run());
        return button;
    }

    private JButton secondaryButton(String text, javax.swing.Icon icon, Runnable action) {
        JButton button = new JButton(text, icon);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        button.putClientProperty("JButton.buttonType", "roundRect");
        button.addActionListener(e -> action.run());
        return button;
    }

    private JLabel chip(String text, javax.swing.Icon icon) {
        JLabel label = new JLabel(text, icon, JLabel.LEFT);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x3C4048)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        label.setPreferredSize(new Dimension(label.getPreferredSize().width + 20, 28));
        return label;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        Color base = UIManager.getColor("Panel.background");
        if (base == null) {
            base = new Color(0xF7F8FA);
        }
        Color tint = mix(base, ACCENT, 0.08f);
        g2.setPaint(new GradientPaint(0, 0, base, 0, getHeight(), tint));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
        super.paintComponent(g);
    }

    private static Color mix(Color a, Color b, float ratio) {
        int r = (int) (a.getRed() * (1 - ratio) + b.getRed() * ratio);
        int g = (int) (a.getGreen() * (1 - ratio) + b.getGreen() * ratio);
        int bl = (int) (a.getBlue() * (1 - ratio) + b.getBlue() * ratio);
        return new Color(r, g, bl);
    }
}
