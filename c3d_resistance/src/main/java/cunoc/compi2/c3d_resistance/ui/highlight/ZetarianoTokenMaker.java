package cunoc.compi2.c3d_resistance.ui.highlight;

import java.util.Set;

public final class ZetarianoTokenMaker extends AbstractLanguageTokenMaker {

    private static final Set<String> KEYWORDS = Set.of(
            "class", "extends", "public", "private", "protected", "void", "new", "this", "super",
            "package", "import",
            "if", "else", "switch", "case", "default", "break", "continue", "for", "while", "do",
            "return");

    private static final Set<String> DATA_TYPES = Set.of(
            "int", "double", "char", "boolean", "String", "float", "long", "byte", "short");

    private static final Set<String> LITERALS = Set.of("true", "false", "null");

    private static final Set<String> FUNCTIONS = Set.of("print", "println", "readln");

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
    protected boolean supportsAnnotations() {
        return true;
    }
}
