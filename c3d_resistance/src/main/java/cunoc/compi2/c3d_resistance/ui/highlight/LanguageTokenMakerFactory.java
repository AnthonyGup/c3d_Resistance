package cunoc.compi2.c3d_resistance.ui.highlight;

import java.nio.file.Path;
import java.util.Set;
import org.fife.ui.rsyntaxtextarea.TokenMaker;
import org.fife.ui.rsyntaxtextarea.TokenMakerFactory;

public final class LanguageTokenMakerFactory extends TokenMakerFactory {

    public static final String STYLE_Y = "text/y";
    public static final String STYLE_ZETARIANO = "text/zetariano";
    public static final String STYLE_PIG_LATIN = "text/piglatin";
    public static final String STYLE_C = "text/c";
    public static final String STYLE_RISCV = "text/riscv";

    private static final Set<String> KEYS = Set.of(
            STYLE_Y, STYLE_ZETARIANO, STYLE_PIG_LATIN, STYLE_C, STYLE_RISCV);

    public static void install() {
        TokenMakerFactory.setDefaultInstance(new LanguageTokenMakerFactory());
    }

    @Override
    protected TokenMaker getTokenMakerImpl(String style) {
        if (STYLE_Y.equals(style)) {
            return new YLanguageTokenMaker();
        }
        if (STYLE_ZETARIANO.equals(style)) {
            return new ZetarianoTokenMaker();
        }
        if (STYLE_PIG_LATIN.equals(style)) {
            return new PigLatinTokenMaker();
        }
        if (STYLE_C.equals(style)) {
            return new CTokenMaker();
        }
        if (STYLE_RISCV.equals(style)) {
            return new RiscVTokenMaker();
        }
        return null;
    }

    @Override
    public Set<String> keySet() {
        return KEYS;
    }

    public static String styleFor(Path file) {
        String extension = extension(file);
        return switch (extension) {
            case "y" -> STYLE_Y;
            case "z" -> STYLE_ZETARIANO;
            case "pig" -> STYLE_PIG_LATIN;
            case "c" -> STYLE_C;
            case "s", "asm" -> STYLE_RISCV;
            default -> STYLE_Y;
        };
    }

    public static String displayName(Path file) {
        String extension = extension(file);
        return switch (extension) {
            case "y" -> "Y?";
            case "z" -> "Zetariano";
            case "pig" -> "Pig Latin";
            case "c" -> "C";
            case "s", "asm" -> "RISC-V";
            default -> "Texto";
        };
    }

    public static String extension(Path file) {
        if (file == null) {
            return "";
        }
        String name = file.getFileName().toString();
        int dot = name.lastIndexOf('.');
        if (dot < 0 || dot == name.length() - 1) {
            return "";
        }
        return name.substring(dot + 1).toLowerCase();
    }
}
