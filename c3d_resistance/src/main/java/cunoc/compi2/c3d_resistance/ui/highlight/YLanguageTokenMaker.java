package cunoc.compi2.c3d_resistance.ui.highlight;

import java.util.Set;

public final class YLanguageTokenMaker extends AbstractLanguageTokenMaker {

    private static final Set<String> KEYWORDS = Set.of(
            "estructura", "definir", "retornar", "si", "entonces", "sino", "contrario",
            "elegir", "caso", "siempre", "romper", "continuar", "para", "mientras", "hacer");

    private static final Set<String> DATA_TYPES = Set.of(
            "entero", "flotante", "caracter", "cadena", "bool");

    private static final Set<String> LITERALS = Set.of("verdadero", "falso");

    private static final Set<String> FUNCTIONS = Set.of("imprimir", "leer");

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
    protected boolean supportsSectionMarkers() {
        return true;
    }

    @Override
    protected boolean isSectionLine(String line) {
        return line.trim().startsWith("%");
    }
}
