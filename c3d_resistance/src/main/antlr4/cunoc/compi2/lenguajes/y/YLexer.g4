lexer grammar YLexer;

tokens { INDENT, DEDENT }

@members {
    private final java.util.LinkedList<Integer> indentStack = new java.util.LinkedList<>();
    private final java.util.LinkedList<Token> tokenQueue = new java.util.LinkedList<>();
    private int opened = 0;
    private boolean eofHandled = false;

    { indentStack.push(0); }

    @Override
    public void reset() {
        super.reset();
        indentStack.clear();
        indentStack.push(0);
        tokenQueue.clear();
        opened = 0;
        eofHandled = false;
    }

    @Override
    public Token nextToken() {
        if (!tokenQueue.isEmpty()) {
            return tokenQueue.poll();
        }

        Token next = super.nextToken();

        if (next.getType() == PAREN_IZQ || next.getType() == CORCHETE_IZQ || next.getType() == LLAVE_IZQ) {
            opened++;
        } else if ((next.getType() == PAREN_DER || next.getType() == CORCHETE_DER || next.getType() == LLAVE_DER) && opened > 0) {
            opened--;
        }

        // Fin de archivo: cerrar todos los bloques abiertos
        if (next.getType() == Token.EOF) {
            if (!eofHandled) {
                eofHandled = true;
                while (indentStack.peek() != 0) {
                    indentStack.pop();
                    tokenQueue.offer(fabricarToken(DEDENT));
                }
            }
            tokenQueue.offer(next);
            return tokenQueue.poll();
        }

        if (next.getType() != NEWLINE) {
            return next;
        }

        // Dentro de ( [ { los saltos de línea no cuentan
        if (opened > 0) {
            return nextToken();
        }

        // El token NEWLINE ya contiene todos los saltos de línea, líneas en blanco
        // y líneas de solo comentario; la indentación de la línea real es el
        // espacio en blanco que queda al final del texto del token.
        int indent = calcularIndentacion(next.getText());

        // Comentario '//' sin salto de línea al final del archivo, o espacios finales
        if (_input.LA(1) == IntStream.EOF || (_input.LA(1) == '/' && _input.LA(2) == '/')) {
            indent = 0;
        }

        int nivelActual = indentStack.peek();
        if (indent > nivelActual) {
            indentStack.push(indent);
            tokenQueue.offer(next);
            tokenQueue.offer(fabricarToken(INDENT));
        } else if (indent < nivelActual) {
            tokenQueue.offer(next);
            while (indentStack.peek() > indent) {
                indentStack.pop();
                tokenQueue.offer(fabricarToken(DEDENT));
            }
            if (indentStack.peek() != indent) {
                getErrorListenerDispatch().syntaxError(this, null, getLine(),
                        getCharPositionInLine(), "Indentación inconsistente", null);
                indentStack.push(indent);
            }
        } else {
            tokenQueue.offer(next);
        }

        return tokenQueue.poll();
    }

    /** Cuenta el espacio en blanco al final del texto (tabulación = 4). */
    private int calcularIndentacion(String texto) {
        int indent = 0;
        for (int i = texto.length() - 1; i >= 0; i--) {
            char c = texto.charAt(i);
            if (c == ' ') {
                indent++;
            } else if (c == '\t') {
                indent += 4;
            } else {
                break;
            }
        }
        return indent;
    }

    private Token fabricarToken(int tipo) {
        CommonToken t = new CommonToken(tipo, tipo == INDENT ? "<INDENT>" : "<DEDENT>");
        t.setLine(getLine());
        t.setCharPositionInLine(getCharPositionInLine());
        return t;
    }
}

ESTRUCTURAS_MARKER  : '%estructuras';
FUNCIONES_MARKER    : '%funciones';

ESTRUCTURA      : 'estructura';
DEFINIR         : 'definir';
RETORNAR        : 'retornar';
SI              : 'si';
ENTONCES        : 'entonces';
SINO            : 'sino';
CONTRARIO       : 'contrario';
ELEGIR          : 'elegir';
CASO            : 'caso';
SIEMPRE         : 'siempre';
ROMPER          : 'romper';
CONTINUAR       : 'continuar';
PARA            : 'para';
MIENTRAS        : 'mientras';
HACER           : 'hacer';
IMPRIMIR        : 'imprimir';
LEER            : 'leer';
ENTERO          : 'entero';
FLOTANTE        : 'flotante';
CADENA_TIPO     : 'cadena';
CARACTER_TIPO   : 'caracter';
BOOL            : 'bool';
VERDADERO       : 'verdadero';
FALSO           : 'falso';

OR              : '||';
AND             : '&&';
IGUAL           : '==';
DISTINTO        : '!=';
MENOR_IGUAL     : '<=';
MAYOR_IGUAL     : '>=';
INCREMENTO      : '++';
DECREMENTO      : '--';
FLECHA          : '->';
NEGACION        : '!';
MENOR           : '<';
MAYOR           : '>';
ASIGNACION      : '=';
MAS             : '+';
MENOS           : '-';
POR             : '*';
DIV             : '/';
MODULO          : '%';

CORCHETES_VACIOS    : '[]';
LLAVES_VACIAS       : '{}';
PAREN_IZQ           : '(';
PAREN_DER           : ')';
LLAVE_IZQ           : '{';
LLAVE_DER           : '}';
CORCHETE_IZQ        : '[';
CORCHETE_DER        : ']';
DOS_PUNTOS          : ':';
PUNTO_COMA          : ';';
PUNTO               : '.';
COMA                : ',';

NUMERO        : [0-9]+;
DECIMAL       : [0-9]+ '.' [0-9]+;
CADENA        : '"' ( '\\' . | ~["\\] )* '"';
CARACTER      : '\'' ( '\\' . | ~['\\] ) '\'';
IDENTIFICADOR : [a-zA-Z_][a-zA-Z0-9_]*;

COMENTARIO_LINEA  : '//' ~[\r\n]* -> channel(HIDDEN);
COMENTARIO_BLOQUE : '/*' .*? '*/' -> channel(HIDDEN);
WS_INTERNO        : [ \t]+ -> channel(HIDDEN);

// Un solo NEWLINE agrupa: el salto de línea, las líneas en blanco, las líneas
// que solo tienen comentarios y la indentación de la siguiente línea real.
NEWLINE
    : ( '\r'? '\n' | '\r' )
      ( [ \t]* ( '//' ~[\r\n]* | '/*' .*? '*/' )? ( '\r'? '\n' | '\r' ) )*
      [ \t]*
    ;
