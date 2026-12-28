package cunoc.compi2.c3d_resistance.ui.highlight;

import javax.swing.text.Segment;
import org.fife.ui.rsyntaxtextarea.AbstractTokenMaker;
import org.fife.ui.rsyntaxtextarea.Token;
import org.fife.ui.rsyntaxtextarea.TokenMap;
import org.fife.ui.rsyntaxtextarea.TokenTypes;

public abstract class AbstractLanguageTokenMaker extends AbstractTokenMaker {

    private int offsetShift;

    @Override
    public TokenMap getWordsToHighlight() {
        return null;
    }

    @Override
    public Token getTokenList(Segment text, int initialTokenType, int startOffset) {
        resetTokenList();
        offsetShift = startOffset - text.offset;
        char[] array = text.array;
        int offset = text.offset;
        int end = offset + text.count;
        int i = offset;
        boolean comentarioAbierto = false;
        if (initialTokenType == TokenTypes.COMMENT_MULTILINE && supportsBlockComments()) {
            int close = scanBlockCommentEnd(array, offset, end);
            comentarioAbierto = close < 0;
            if (comentarioAbierto) {
                close = end;
            }
            // Tambien en lineas vacias: el token de largo cero mantiene el estado de comentario.
            addToken(array, offset, close - 1, TokenTypes.COMMENT_MULTILINE, startOffset);
            i = close;
        } else if (supportsSectionMarkers() && isSectionLine(new String(array, offset, text.count))) {
            int first = offset;
            while (first < end && Character.isWhitespace(array[first])
                    && array[first] != '\n' && array[first] != '\r') {
                first++;
            }
            if (first > offset) {
                add(array, offset, first - 1, TokenTypes.WHITESPACE);
            }
            if (first < end) {
                add(array, first, end - 1, TokenTypes.PREPROCESSOR);
            }
            addNullToken();
            return firstToken;
        }

        while (i < end) {
            char c = array[i];

            if (Character.isWhitespace(c)) {
                int start = i;
                while (i < end && Character.isWhitespace(array[i])) {
                    i++;
                }
                add(array, start, i - 1, TokenTypes.WHITESPACE);
            } else if (supportsBlockComments() && c == '/' && i + 1 < end && array[i + 1] == '*') {
                int start = i;
                i = scanBlockCommentEnd(array, i + 2, end);
                comentarioAbierto = i < 0;
                if (comentarioAbierto) {
                    i = end;
                }
                add(array, start, i - 1, TokenTypes.COMMENT_MULTILINE);
            } else if (c == '/' && i + 1 < end && array[i + 1] == '/') {
                int start = i;
                while (i < end && array[i] != '\n' && array[i] != '\r') {
                    i++;
                }
                add(array, start, i - 1, TokenTypes.COMMENT_EOL);
            } else if (supportsHashComments() && c == '#') {
                int start = i;
                while (i < end && array[i] != '\n' && array[i] != '\r') {
                    i++;
                }
                add(array, start, i - 1, TokenTypes.COMMENT_EOL);
            } else if (supportsAnnotations() && c == '@' && i + 1 < end
                    && Character.isJavaIdentifierStart(array[i + 1])) {
                int start = i++;
                while (i < end && Character.isJavaIdentifierPart(array[i])) {
                    i++;
                }
                add(array, start, i - 1, TokenTypes.ANNOTATION);
            } else if (c == '"') {
                int start = i++;
                boolean closed = false;
                while (i < end) {
                    char d = array[i];
                    if (d == '\\' && i + 1 < end) {
                        i += 2;
                        continue;
                    }
                    if (d == '"') {
                        i++;
                        closed = true;
                        break;
                    }
                    if (d == '\n' || d == '\r') {
                        break;
                    }
                    i++;
                }
                add(array, start, i - 1,
                        closed ? TokenTypes.LITERAL_STRING_DOUBLE_QUOTE : TokenTypes.ERROR_STRING_DOUBLE);
            } else if (c == '\'') {
                int start = i++;
                boolean closed = false;
                while (i < end) {
                    char d = array[i];
                    if (d == '\\' && i + 1 < end) {
                        i += 2;
                        continue;
                    }
                    if (d == '\'') {
                        i++;
                        closed = true;
                        break;
                    }
                    if (d == '\n' || d == '\r') {
                        break;
                    }
                    i++;
                }
                add(array, start, i - 1,
                        closed ? TokenTypes.LITERAL_CHAR : TokenTypes.ERROR_CHAR);
            } else if (Character.isDigit(c)) {
                int start = i++;
                while (i < end && Character.isDigit(array[i])) {
                    i++;
                }
                boolean decimal = false;
                if (i + 1 < end && array[i] == '.' && Character.isDigit(array[i + 1])) {
                    decimal = true;
                    i++;
                    while (i < end && Character.isDigit(array[i])) {
                        i++;
                    }
                }
                add(array, start, i - 1,
                        decimal ? TokenTypes.LITERAL_NUMBER_FLOAT : TokenTypes.LITERAL_NUMBER_DECIMAL_INT);
            } else if (Character.isLetter(c) || c == '_') {
                int start = i++;
                while (i < end && (Character.isLetterOrDigit(array[i]) || array[i] == '_' || array[i] == '$')) {
                    i++;
                }
                String word = new String(array, start, i - start);
                int tipo = classify(word);
                if (tipo == TokenTypes.IDENTIFIER && supportsTypeNames() && Character.isUpperCase(word.charAt(0))) {
                    tipo = TokenTypes.VARIABLE;
                } else if (tipo == TokenTypes.IDENTIFIER && siguienteEsParentesis(array, i, end)) {
                    tipo = TokenTypes.FUNCTION;
                }
                add(array, start, i - 1, tipo);
            } else if (isSeparator(c)) {
                add(array, i, i, TokenTypes.SEPARATOR);
                i++;
            } else if (isOperatorChar(c)) {
                int start = i++;
                while (i < end && isOperatorChar(array[i])) {
                    i++;
                }
                add(array, start, i - 1, TokenTypes.OPERATOR);
            } else {
                add(array, i, i, TokenTypes.OPERATOR);
                i++;
            }
        }

        // Sin token nulo, la linea siguiente arranca dentro del comentario.
        if (!comentarioAbierto) {
            addNullToken();
        }
        return firstToken;
    }

    /** Los nombres con mayuscula inicial se colorean como clases o estructuras. */
    protected boolean supportsTypeNames() {
        return true;
    }

    private boolean siguienteEsParentesis(char[] array, int index, int end) {
        while (index < end && (array[index] == ' ' || array[index] == '\t')) {
            index++;
        }
        return index < end && array[index] == '(';
    }

    protected int classify(String word) {
        if (isLiteral(word)) {
            return TokenTypes.LITERAL_BOOLEAN;
        }
        if (isDataType(word)) {
            return TokenTypes.DATA_TYPE;
        }
        if (isKeyword(word)) {
            return TokenTypes.RESERVED_WORD;
        }
        if (isBuiltinFunction(word)) {
            return TokenTypes.FUNCTION;
        }
        return TokenTypes.IDENTIFIER;
    }

    protected boolean supportsBlockComments() {
        return true;
    }

    protected boolean supportsAnnotations() {
        return false;
    }

    protected boolean supportsSectionMarkers() {
        return false;
    }

    protected boolean supportsHashComments() {
        return false;
    }

    protected boolean isSectionLine(String line) {
        return false;
    }

    protected boolean isSeparator(char c) {
        return c == '(' || c == ')' || c == '{' || c == '}' || c == '[' || c == ']'
                || c == ',' || c == ';' || c == ':';
    }

    protected boolean isOperatorChar(char c) {
        return "+-*/%=<>!&|^~".indexOf(c) >= 0;
    }

    protected abstract boolean isKeyword(String word);

    protected abstract boolean isDataType(String word);

    protected abstract boolean isLiteral(String word);

    protected abstract boolean isBuiltinFunction(String word);

    /** Posicion despues del cierre, o -1 si el comentario sigue en la linea siguiente. */
    private int scanBlockCommentEnd(char[] array, int index, int end) {
        while (index < end) {
            if (array[index] == '*' && index + 1 < end && array[index + 1] == '/') {
                return index + 2;
            }
            index++;
        }
        return -1;
    }

    private void add(char[] array, int start, int endInclusive, int type) {
        if (start > endInclusive) {
            return;
        }
        addToken(array, start, endInclusive, type, start + offsetShift);
    }
}
