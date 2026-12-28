package cunoc.compi2.c3d_resistance.ui.theme;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Window;
import java.io.InputStream;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;
import org.fife.ui.rsyntaxtextarea.SyntaxScheme;
import org.fife.ui.rsyntaxtextarea.Theme;
import org.fife.ui.rsyntaxtextarea.TokenTypes;

public final class ThemeManager {

    private static final String LIGHT_EDITOR_THEME = "/org/fife/ui/rsyntaxtextarea/themes/idea.xml";
    private static final String DARK_EDITOR_THEME = "/org/fife/ui/rsyntaxtextarea/themes/dark.xml";

    private boolean dark;

    public ThemeManager(boolean dark) {
        this.dark = dark;
    }

    public boolean isDark() {
        return dark;
    }

    public void toggle(Window window) {
        setDark(!dark, window);
    }

    public void setDark(boolean dark, Window window) {
        this.dark = dark;
        install(dark);
        if (window != null) {
            SwingUtilities.updateComponentTreeUI(window);
            window.repaint();
        }
    }

    public static void install(boolean dark) {
        if (dark) {
            FlatDarkLaf.setup();
        } else {
            FlatLightLaf.setup();
        }
        UIManager.put("Component.arc", 12);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.innerFocusWidth", 1);
        UIManager.put("Button.arc", 12);
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("ScrollBar.width", 12);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("SplitPane.dividerSize", 8);
        UIManager.put("TabbedPane.tabHeight", 34);
        UIManager.put("TabbedPane.showTabSeparators", true);
        UIManager.put("TabbedPane.showContentSeparator", true);
        UIManager.put("Table.showHorizontalLines", false);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.intercellSpacing", new Dimension(0, 0));
        UIManager.put("Table.alternateRowColor", dark ? new Color(0x2A2C30) : new Color(0xF4F6F9));
        UIManager.put("Tree.rowHeight", 26);
        UIManager.put("Tree.paintLines", false);
        UIManager.put("TitlePane.unifiedBackground", false);
    }

    public static void styleEditor(RSyntaxTextArea area, boolean dark) {
        String path = dark ? DARK_EDITOR_THEME : LIGHT_EDITOR_THEME;
        try (InputStream in = ThemeManager.class.getResourceAsStream(path)) {
            if (in != null) {
                Theme.load(in).apply(area);
            }
        } catch (Exception ignored) {
        }
        area.setAntiAliasingEnabled(true);
        area.setBracketMatchingEnabled(true);
        area.setAutoIndentEnabled(true);
        area.setCodeFoldingEnabled(true);
        area.setTabsEmulated(true);
        area.setTabSize(4);
        area.setLineWrap(false);
        area.setPaintTabLines(true);
        area.setMarkOccurrences(true);
        area.setMarkOccurrencesColor(dark ? new Color(0x3A3D41) : new Color(0xFFF3B0));
        area.setMatchedBracketBGColor(dark ? new Color(0x3A3D41) : new Color(0xFFF0C2));
        area.setMatchedBracketBorderColor(dark ? new Color(0x5A5D61) : new Color(0xD7BA7A));
        area.setSelectionColor(dark ? new Color(0x2E436E) : new Color(0xCCE5FF));
        area.setHighlightCurrentLine(true);
        area.setCurrentLineHighlightColor(lineHighlight(dark));
        area.setBackground(dark ? new Color(0x1E1F22) : new Color(0xFFFFFF));
        area.setForeground(dark ? new Color(0xD4D4D4) : new Color(0x1F2328));
        area.setCaretColor(dark ? new Color(0xE6E6E6) : new Color(0x1F2328));
        colorearTokens(area.getSyntaxScheme(), dark);
        area.repaint();
    }

    // Paleta propia para los tokens que clasifica nuestro lexer.
    private static void colorearTokens(SyntaxScheme esquema, boolean dark) {
        pintar(esquema, dark ? 0xC586C0 : 0x8B1FA9, TokenTypes.RESERVED_WORD);
        pintar(esquema, dark ? 0x569CD6 : 0x0550AE, TokenTypes.DATA_TYPE);
        pintar(esquema, dark ? 0x4EC9B0 : 0x007A6C, TokenTypes.VARIABLE);
        pintar(esquema, dark ? 0xDCDCAA : 0x8A5A00, TokenTypes.FUNCTION);
        pintar(esquema, dark ? 0x4FC1FF : 0x1A4FD6, TokenTypes.LITERAL_BOOLEAN);
        pintar(esquema, dark ? 0xCE9178 : 0x1A7F37,
                TokenTypes.LITERAL_STRING_DOUBLE_QUOTE, TokenTypes.LITERAL_CHAR);
        pintar(esquema, dark ? 0xB5CEA8 : 0xB35900,
                TokenTypes.LITERAL_NUMBER_DECIMAL_INT, TokenTypes.LITERAL_NUMBER_FLOAT);
        pintar(esquema, dark ? 0x6A9955 : 0x6E7781, TokenTypes.COMMENT_EOL, TokenTypes.COMMENT_MULTILINE);
        pintar(esquema, dark ? 0xD7BA7D : 0xBC4C00, TokenTypes.ANNOTATION, TokenTypes.PREPROCESSOR);
        pintar(esquema, dark ? 0xD4D4D4 : 0x1F2328,
                TokenTypes.IDENTIFIER, TokenTypes.OPERATOR, TokenTypes.SEPARATOR);
        pintar(esquema, dark ? 0xF44747 : 0xCF222E, TokenTypes.ERROR_STRING_DOUBLE, TokenTypes.ERROR_CHAR);
    }

    private static void pintar(SyntaxScheme esquema, int color, int... tokens) {
        for (int token : tokens) {
            esquema.getStyle(token).foreground = new Color(color);
        }
    }

    public static Color lineHighlight(boolean dark) {
        return dark ? new Color(0x2A2D2E) : new Color(0xF2F3F5);
    }
}
