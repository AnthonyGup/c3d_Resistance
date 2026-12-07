package cunoc.compi2.c3d_resistance;

import cunoc.compi2.c3d_resistance.ui.MainFrame;
import cunoc.compi2.c3d_resistance.ui.theme.ThemeManager;
import javax.swing.SwingUtilities;

public class C3dResistanceApplication {

    public static void main(String[] args) {
        ThemeManager.install(false);
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }

}
