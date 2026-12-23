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

        if (opened > 0) {
            return nextToken();
        }

        int indent = calcularIndentacionSiguienteLinea();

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

    private int calcularIndentacionSiguienteLinea() {
        int indent = 0;
        int i = 1;
        while (true) {
            int t = _input.LA(i);
            if (t == IntStream.EOF) {
                return 0;
            }
            if (t == ' ') {
                indent++;
                i++;
            } else if (t == '\t') {
                indent += 4;
                i++;
            } else if (t == '\r' || t == '\n') {
                indent = 0;
                i++;
            } else {
                return indent;
            }
        }
    }

    private Token fabricarToken(int tipo) {
        CommonToken t = new CommonToken(tipo, tipo == INDENT ? "<INDENT>" : "<DEDENT>");
        t.setLine(getLine());
        t.setCharPositionInLine(getCharPositionInLine());
        return t;
    }
}

// ========== marcadores de seccion =========================

ESTRUCTURAS_MARKER  : '%estructuras';
FUNCIONES_MARKER    : '%funciones';

// ============ PALABRAS RESERVADAS =======================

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

// ================ OPERADORES ========================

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

// =============== MACROS ==========================

NUMERO        : [0-9]+;
DECIMAL       : [0-9]+ '.' [0-9]+;
CADENA        : '"' ( '\\' . | ~["\\] )* '"';
CARACTER      : '\'' ( '\\' . | ~['\\] ) '\'';
IDENTIFICADOR : [a-zA-Z_][a-zA-Z0-9_]*;

// ============== COMENTARIOS =========================================

COMENTARIO_LINEA  : '//' ~[\r\n]* -> channel(HIDDEN);
COMENTARIO_BLOQUE : '/*' .*? '*/' -> channel(HIDDEN);
WS_INTERNO        : [ \t]+ -> channel(HIDDEN);

NEWLINE : '\r'? '\n' | '\r';