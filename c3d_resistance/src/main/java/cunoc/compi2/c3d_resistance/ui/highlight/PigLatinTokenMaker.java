package cunoc.compi2.c3d_resistance.ui.highlight;

import java.util.Set;

public final class PigLatinTokenMaker extends AbstractLanguageTokenMaker {

    private static final Set<String> KEYWORDS = Set.of(
            "import", "esto", "series", "novus", "si", "aliter", "finis", "FINIS", "dum",
            "facere", "per", "perge", "interrumpe", "null");

    private static final Set<String> DATA_TYPES = Set.of(
            "numerus", "decimalis", "littera", "textum");

    private static final Set<String> LITERALS = Set.of("verum", "falsus");

    private static final Set<String> FUNCTIONS = Set.of();

    @Override
    protected boolean isKeyword(String word) {
        return KEYWORDS.contains(word);
    }

    @Override
    protected boolean isDataType(String word) {
        return DATA_TYPES.contains(word);
    }

    @Override
    protected boolean isLiteral(String word) {
        return LITERALS.contains(word);
    }

    @Override
    protected boolean isBuiltinFunction(String word) {
        return FUNCTIONS.contains(word);
    }

    @Override
    protected boolean supportsBlockComments() {
        return false;
    }

    @Override
    protected boolean supportsSectionMarkers() {
        return true;
    }

    @Override
    protected boolean isSectionLine(String line) {
        String trimmed = line.trim();
        return trimmed.startsWith("##")
                || trimmed.matches("^(IMPORTACIONES|VARIABILES|MAIOR)>$");
    }
}
