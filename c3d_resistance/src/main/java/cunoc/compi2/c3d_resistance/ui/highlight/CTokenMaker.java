package cunoc.compi2.c3d_resistance.ui.highlight;

import java.util.Set;

public final class CTokenMaker extends AbstractLanguageTokenMaker {

    private static final Set<String> KEYWORDS = Set.of(
            "if", "else", "for", "while", "do", "return", "break", "continue", "switch",
            "case", "default", "struct", "typedef", "sizeof", "const", "static", "extern",
            "goto", "enum", "union", "volatile", "register");

    private static final Set<String> DATA_TYPES = Set.of(
            "int", "float", "char", "double", "void", "long", "short", "unsigned", "signed", "bool");

    private static final Set<String> LITERALS = Set.of("true", "false", "NULL");

    private static final Set<String> FUNCTIONS = Set.of(
            "printf", "scanf", "malloc", "calloc", "realloc", "free", "strlen", "strcpy", "strcmp");

    @Override
    protected boolean supportsTypeNames() {
        return false;
    }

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
}
