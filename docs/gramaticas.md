# Gramáticas

Especificación completa en formato ANTLR4 de los tres lenguajes. Las reglas en minúscula son sintácticas y las que están en mayúscula son léxicas.

## Y?

### `YLexer.g4`

```antlr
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
```

### `YParser.g4`

```antlr
parser grammar YParser;

options {
    tokenVocab=YLexer;
    }

programa
    : NEWLINE*  seccionEstructuras? NEWLINE* seccionFunciones NEWLINE* EOF
    ;

// ======================== ESTRUCTURAS ===============================

seccionEstructuras
    : ESTRUCTURAS_MARKER NEWLINE (estructura NEWLINE*)+
    ;

estructura
    : ESTRUCTURA IDENTIFICADOR DOS_PUNTOS NEWLINE INDENT campoEstructura+ DEDENT
    ;

campoEstructura
    : tipo IDENTIFICADOR (CORCHETE_IZQ NUMERO CORCHETE_DER)* NEWLINE?
    ;

// ================= FUNCIONES =======================

seccionFunciones
    : FUNCIONES_MARKER NEWLINE (funcion NEWLINE*)+
    ;

funcion
    : DEFINIR IDENTIFICADOR PAREN_IZQ parametros? PAREN_DER (FLECHA tipo)? DOS_PUNTOS NEWLINE INDENT sentencia+ DEDENT
    ;

parametros
    : parametro (COMA parametro)*
    ;

parametro
    : (CORCHETES_VACIOS | LLAVES_VACIAS)? tipo IDENTIFICADOR
    ;

tipo
    : tipoPrimitivo
    | IDENTIFICADOR
    ;

tipoPrimitivo
    : ENTERO
    | FLOTANTE
    | CADENA_TIPO
    | CARACTER_TIPO
    | BOOL
    ;

// ======================= SENTENCIAS ==================================

sentencia
    : estructura
    | declaracionVariable
    | asignacion
    | incremento
    | decremento
    | accesoVariable NEWLINE?
    | condicional
    | seleccion
    | paraCiclo
    | mientrasCiclo
    | hacerMientrasCiclo
    | retornoSentencia
    | imprimirSentencia
    | leerSentencia
    | ROMPER NEWLINE?
    | CONTINUAR NEWLINE?
    ;

imprimirSentencia
    : IMPRIMIR PAREN_IZQ expresion PAREN_DER NEWLINE?
    ;

leerSentencia
    : LEER PAREN_IZQ PAREN_DER NEWLINE?
    ;

declaracionVariable
    : tipo IDENTIFICADOR (CORCHETE_IZQ expresion CORCHETE_DER)* (ASIGNACION expresion)? NEWLINE?
    ;

asignacion
    : accesoVariable ASIGNACION expresion NEWLINE?
    ;

incremento
    : accesoVariable INCREMENTO NEWLINE?
    ;

decremento
    : accesoVariable DECREMENTO NEWLINE?
    ;

retornoSentencia
    : RETORNAR expresion? NEWLINE?
    ;

// ================ CONDICIONALES ============================

condicional
    : SI PAREN_IZQ expresion PAREN_DER ENTONCES NEWLINE INDENT sentencia+ DEDENT ramaSino* ramaContrario?
    ;

ramaSino
    : SINO PAREN_IZQ expresion PAREN_DER ENTONCES NEWLINE INDENT sentencia+ DEDENT
    ;

ramaContrario
    : CONTRARIO NEWLINE INDENT sentencia+ DEDENT
    ;

// =========================== SELECCION MULTIPLE ===============================

seleccion
    :  ELEGIR PAREN_IZQ expresion PAREN_DER DOS_PUNTOS NEWLINE INDENT casoBloque+ DEDENT
    ;

casoBloque
    : CASO expresion DOS_PUNTOS NEWLINE INDENT sentencia+ DEDENT
    | SIEMPRE DOS_PUNTOS NEWLINE INDENT sentencia+ DEDENT
    ;

// ================================== CICLOS ===============================


paraCiclo
    : PARA PAREN_IZQ inicializadorPara PUNTO_COMA expresion PUNTO_COMA pasoPara PAREN_DER DOS_PUNTOS NEWLINE INDENT sentencia+ DEDENT
    ;

inicializadorPara
    : tipoPrimitivo IDENTIFICADOR ASIGNACION expresion
    ;

pasoPara
    : IDENTIFICADOR (INCREMENTO | DECREMENTO)
    ;

mientrasCiclo
    : MIENTRAS PAREN_IZQ expresion PAREN_DER HACER NEWLINE INDENT sentencia+ DEDENT
    ;

hacerMientrasCiclo
    : HACER DOS_PUNTOS NEWLINE INDENT sentencia+ DEDENT MIENTRAS PAREN_IZQ expresion PAREN_DER NEWLINE?
    ;

// ================================ EXPRESIONES ============================

expresion
    : expresionOr
    ;

expresionOr
    : expresionAnd (OR expresionAnd)*
    ;

expresionAnd
    : expresionIgualdad (AND expresionIgualdad)*
    ;

expresionIgualdad
    : expresionRelacional ((IGUAL | DISTINTO ) expresionRelacional)*
    ;

expresionRelacional
    : expresionAditiva((MENOR | MAYOR | MENOR_IGUAL | MAYOR_IGUAL) expresionAditiva)*
    ;

expresionAditiva
    : expresionMultiplicativa ((MAS | MENOS) expresionMultiplicativa)*
    ;

expresionMultiplicativa
    : expresionUnaria ((POR | DIV | MODULO) expresionUnaria)*
    ;

expresionUnaria
    : NEGACION expresionUnaria
    | MENOS expresionUnaria
    | factor
    ;

// ================================ ACCESOS ================================

accesoVariable
    : IDENTIFICADOR sufijoAcceso*
    ;

sufijoAcceso
    : PUNTO IDENTIFICADOR
    | CORCHETE_IZQ expresion CORCHETE_DER
    | PAREN_IZQ argumentos? PAREN_DER
    ;

argumentos
    : expresion (COMA expresion) *
    ;

literal
    : LLAVE_IZQ expresion (COMA expresion)* LLAVE_DER
    ;

factor
    : NUMERO
    | DECIMAL
    | CADENA
    | CARACTER
    | VERDADERO
    | FALSO
    | LEER PAREN_IZQ PAREN_DER
    | accesoVariable
    | literal
    | PAREN_IZQ expresion PAREN_DER
    ;
```

## Zetariano

### `Zetariano.g4`

```antlr
grammar Zetariano;

// =======================================================
//                      PARSER
// =======================================================

programa
    : paquete? importacion* clase EOF
    ;

paquete
    : PACKAGE nombreCalificado PUNTO_COMA
    ;

importacion
    : IMPORT nombreCalificado (PUNTO POR)? PUNTO_COMA
    ;

nombreCalificado
    : IDENTIFICADOR (PUNTO IDENTIFICADOR)*
    ;

clase
    : PUBLIC? CLASS IDENTIFICADOR (EXTENDS IDENTIFICADOR)? LLAVE_IZQ miembroClase* LLAVE_DER
    ;

visibilidad
    : PUBLIC
    | PRIVATE
    | PROTECTED
    ;

miembroClase
    : campoAtributo
    | constructor
    | metodo
    ;

campoAtributo
    : visibilidad? tipo dimenArray? IDENTIFICADOR (ASIGNACION expresion)? PUNTO_COMA
    ;

constructor
    : visibilidad? IDENTIFICADOR PAREN_IZQ parametros? PAREN_DER bloque
    ;

metodo
    : OVERRIDE? visibilidad? (VOID | tipo dimenArray?) IDENTIFICADOR PAREN_IZQ parametros? PAREN_DER bloque
    ;

parametros
    : parametro (COMA parametro)*
    ;

parametro
    : tipo dimenArray? IDENTIFICADOR
    ;

dimenArray
    : (CORCHETE_IZQ CORCHETE_DER)+
    ;

// ============= TIPOS ==================
tipo
    : tipoPrimitivo
    | IDENTIFICADOR
    ;

tipoPrimitivo
    : INT
    | DOUBLE
    | CHAR
    | BOOLEAN
    | STRING
    ;

// ============= SENTENCIAS =================

bloque
    : LLAVE_IZQ sentencia* LLAVE_DER
    ;

sentencia
    : declaracionVariable
    | asignacion
    | asignacionCompuesta
    | incremento
    | decremento
    | llamada
    | imprimirSentencia
    | leerSentencia
    | condicional
    | seleccion
    | for
    | while
    | doWhile
    | retorno
    | BREAK PUNTO_COMA
    | CONTINUE PUNTO_COMA
    | bloque
    ;

imprimirSentencia
    : (PRINT | PRINTLN) PAREN_IZQ expresion PAREN_DER PUNTO_COMA
    ;

leerSentencia
    : READLN PAREN_IZQ PAREN_DER PUNTO_COMA
    ;

declaracionVariable
    : tipo dimenArray? IDENTIFICADOR (ASIGNACION expresion)? PUNTO_COMA
    ;

asignacion
    : accesoVariable ASIGNACION expresion PUNTO_COMA
    ;

asignacionCompuesta
    : accesoVariable (MAS_ASIGNA | MENOS_ASIGNA | POR_ASIGNA) expresion PUNTO_COMA
    ;

incremento
    : accesoVariable INCREMENTO PUNTO_COMA
    ;

decremento
    : accesoVariable DECREMENTO PUNTO_COMA
    ;

llamada
    : accesoVariable PUNTO_COMA
    ;

retorno
    : RETURN expresion? PUNTO_COMA
    ;

condicional
    : IF PAREN_IZQ expresion PAREN_DER sentencia (ELSE sentencia)?
    ;

seleccion
    : SWITCH PAREN_IZQ expresion PAREN_DER LLAVE_IZQ casoBloque* LLAVE_DER
    ;

casoBloque
    : CASE expresionOr DOS_PUNTOS sentencia*
    | DEFAULT DOS_PUNTOS sentencia*
    ;

// ============= CICLOS =================

for
    : FOR PAREN_IZQ forInit? PUNTO_COMA expresion? PUNTO_COMA forUpdate? PAREN_DER sentencia
    ;

forInit
    : tipo dimenArray? IDENTIFICADOR ASIGNACION expresion
    | accesoVariable ASIGNACION expresion
    ;

forUpdate
    : accesoVariable (INCREMENTO | DECREMENTO)
    | accesoVariable (ASIGNACION | MAS_ASIGNA | MENOS_ASIGNA | POR_ASIGNA) expresion
    ;

while
    : WHILE PAREN_IZQ expresion PAREN_DER sentencia
    ;

doWhile
    : DO sentencia WHILE PAREN_IZQ expresion PAREN_DER PUNTO_COMA
    ;

// ================== EXPRESIONES ==============

expresion
    : expresionOr (INTERROGACION expresion DOS_PUNTOS expresion)?
    ;

expresionOr
    : expresionAnd (OR expresionAnd)*
    ;

expresionAnd
    : expresionIgualdad (AND expresionIgualdad)*
    ;

expresionIgualdad
    : expresionRelacional ((IGUAL | DISTINTO) expresionRelacional)*
    ;

expresionRelacional
    : expresionAditiva ((MENOR | MAYOR | MENOR_IGUAL | MAYOR_IGUAL) expresionAditiva)*
    ;

expresionAditiva
    : expresionMultiplicativa ((MAS | MENOS) expresionMultiplicativa)*
    ;

expresionMultiplicativa
    : expresionUnaria ((POR | DIV | MODULO) expresionUnaria)*
    ;

expresionUnaria
    : NEGACION expresionUnaria
    | MENOS expresionUnaria
    | factor
    ;

// ================ ACCESOS ===============================

accesoVariable
    : baseAcceso sufijoAcceso*
    ;

baseAcceso
    : IDENTIFICADOR
    | THIS
    | SUPER
    ;

sufijoAcceso
    : PUNTO IDENTIFICADOR
    | CORCHETE_IZQ expresion CORCHETE_DER
    | PAREN_IZQ argumentos? PAREN_DER
    ;

argumentos
    : expresion (COMA expresion)*
    ;

literalArreglo
    : LLAVE_IZQ expresion (COMA expresion)* LLAVE_DER
    ;

factor
    : NUMERO
    | DECIMAL
    | CADENA
    | CARACTER
    | TRUE
    | FALSE
    | NULL
    | NEW IDENTIFICADOR PAREN_IZQ argumentos? PAREN_DER
    | NEW (tipoPrimitivo | IDENTIFICADOR) (CORCHETE_IZQ expresion CORCHETE_DER)+
    | accesoVariable INCREMENTO
    | accesoVariable DECREMENTO
    | accesoVariable
    | literalArreglo
    | PAREN_IZQ expresion PAREN_DER
    | READLN PAREN_IZQ PAREN_DER
    ;






// =======================================================
//                      LEXER
// =======================================================

PACKAGE : 'package';
IMPORT : 'import';
CLASS : 'class';
PUBLIC : 'public';
PRIVATE : 'private';
PROTECTED : 'protected';
EXTENDS : 'extends';
THIS : 'this';
SUPER : 'super';
OVERRIDE : '@Override';
VOID : 'void';
NEW : 'new';
NULL : 'null';
TRUE : 'true';
FALSE : 'false';
IF : 'if';
ELSE : 'else';
SWITCH : 'switch';
CASE : 'case';
DEFAULT : 'default';
BREAK : 'break';
CONTINUE : 'continue';
FOR : 'for';
WHILE : 'while';
DO : 'do';
RETURN : 'return';
PRINT : 'print';
PRINTLN : 'println';
READLN : 'readln';
INT : 'int';
DOUBLE : 'double';
CHAR : 'char';
BOOLEAN : 'boolean';
STRING : 'String';

OR : '||';
AND : '&&';
IGUAL : '==';
DISTINTO : '!=';
MENOR_IGUAL : '<=';
MAYOR_IGUAL : '>=';
INCREMENTO : '++';
DECREMENTO : '--';
MAS_ASIGNA : '+=';
MENOS_ASIGNA : '-=';
POR_ASIGNA : '*=';
NEGACION : '!';
MENOR : '<';
MAYOR : '>';
ASIGNACION : '=';
MAS : '+';
MENOS : '-';
POR : '*';
DIV : '/';
MODULO : '%';
INTERROGACION : '?';

PAREN_IZQ : '(';
PAREN_DER : ')';
LLAVE_IZQ : '{';
LLAVE_DER : '}';
CORCHETE_IZQ : '[';
CORCHETE_DER : ']';
DOS_PUNTOS : ':';
PUNTO_COMA : ';';
PUNTO : '.';
COMA : ',';

NUMERO        : [0-9]+;
DECIMAL       : [0-9]+ '.' [0-9]+;
CADENA        : '"' ( '\\' . | ~["\\] )* '"';
CARACTER      : '\'' ( '\\' . | ~['\\] ) '\'';
IDENTIFICADOR : [a-zA-Z_][a-zA-Z0-9_]*;

COMENTARIO_LINEA  : '//' ~[\r\n]* -> channel(HIDDEN);
COMENTARIO_BLOQUE : '/*' .*? '*/' -> channel(HIDDEN);
WS                : [ \t\r\n]+ -> channel(HIDDEN);
```

## Pig Latin

### `Piglatin.g4`

```antlr
grammar Piglatin;

// ====================================
//              PARSER
// ====================================

programa
    : importacion* seccionVariables? seccionPrincipal EOF
    ;

importacion
    : IMPORT rutaArchivo PUNTO_COMA?
    ;

rutaArchivo
    : IDENTIFICADOR (PUNTO IDENTIFICADOR)+
    ;

seccionVariables
    :  VARIABILES_MAKER declaracion*
    ;

seccionPrincipal
    : MAIOR_MAKER sentencia* FINIS PUNTO_COMA
    ;

// ======== DECLARACIONES ==========

declaracion
    : declaracionVariable
    | declaracionArreglo
    ;

declaracionVariable
    : ESTO IDENTIFICADOR DOS_PUNTOS tipoPrimitivo expresion PUNTO_COMA
    | ESTO IDENTIFICADOR DOS_PUNTOS NOVUS IDENTIFICADOR PAREN_IZQ argumentos? PAREN_DER (DOS_PUNTOS IDENTIFICADOR)? PUNTO_COMA
    | ESTO IDENTIFICADOR DOS_PUNTOS NULL DOS_PUNTOS IDENTIFICADOR PUNTO_COMA
    | ESTO IDENTIFICADOR DOS_PUNTOS IDENTIFICADOR literalLlaves PUNTO_COMA
    | ESTO IDENTIFICADOR DOS_PUNTOS IDENTIFICADOR PUNTO_COMA
    ;

declaracionArreglo
    : SERIES IDENTIFICADOR CORCHETE_IZQ NUMERO CORCHETE_DER DOS_PUNTOS tipo literalLlaves? PUNTO_COMA
    ;

literalLlaves
    : LLAVE_IZQ expresion (COMA expresion)* LLAVE_DER
    ;

tipo
    : tipoPrimitivo
    | IDENTIFICADOR
    ;

tipoPrimitivo
    : NUMERUS
    | DECIMALIS
    | TEXTUM
    | LITTERA
    | BOOL
    ;

argumentos
    : expresion (COMA expresion)*
    ;

// ====== SENTENCIAS ========================

sentencia
    : declaracion
    | asignacion
    | asignacionCompuesta
    | incremento
    | decremento
    | condicional
    | ciclo
    | perge
    | interrumpe
    | llamada
    | leer
    | imprimir
    ;

asignacion
    : accesoVariable ASIGNACION expresion PUNTO_COMA
    ;

asignacionCompuesta
    : accesoVariable (MAS_ASIGNA | MENOS_ASIGNA | POR_ASIGNA) expresion PUNTO_COMA
    ;

incremento
    : accesoVariable INCREMENTO PUNTO_COMA
    ;

decremento
    : accesoVariable DECREMENTO PUNTO_COMA
    ;

llamada
    : accesoVariable PUNTO_COMA
    ;

leer
    : LEER PUNTO_COMA
    | accesoVariable LEER PUNTO_COMA
    ;

imprimir
    : ESCRIBIR expresion (ESCRIBIR expresion)* PUNTO_COMA
    ;

perge
    : PERGE PUNTO_COMA
    ;

interrumpe
    : INTERRUMPE PUNTO_COMA
    ;

// ======== CONDICIONAL ========

condicional
    : SI PAREN_IZQ expresion PAREN_DER cuerpoBloque ( ALITER PAREN_IZQ expresion PAREN_DER cuerpoBloque)* (ALITER cuerpoBloque)?
    ;

cuerpoBloque
    : LLAVE_IZQ sentencia* LLAVE_DER
    ;

// ================ CICLOS ================

ciclo
    : dum
    | facere
    | per
    ;

dum
    : DUM PAREN_IZQ expresion PAREN_DER cuerpoBloque
    ;

facere
    : FACERE cuerpoBloque DUM PAREN_IZQ expresion PAREN_DER PUNTO_COMA
    ;

per
    : PER PAREN_IZQ inicializadorCiclo PUNTO_COMA expresion PUNTO_COMA pasoCiclo PAREN_DER cuerpoBloque
    ;

inicializadorCiclo
    : ESTO IDENTIFICADOR DOS_PUNTOS tipoPrimitivo expresion
    ;

pasoCiclo
    : IDENTIFICADOR (INCREMENTO | DECREMENTO)
    ;

// ========= EXPRESIONES =============

expresion
    : expresionOr (INTERROGACION expresion DOS_PUNTOS expresion)?
    ;

expresionOr
    : expresionAnd (OR expresionAnd)*
    ;

expresionAnd
    : expresionIgualdad (AND expresionIgualdad)*
    ;

expresionIgualdad
    : expresionRelacional ((IGUAL | DISTINTO) expresionRelacional)*
    ;

expresionRelacional
    : expresionAditiva ((MENOR | MAYOR | MENOR_IGUAL | MAYOR_IGUAL) expresionAditiva)*
    ;

expresionAditiva
    : expresionMultiplicativa((MAS | MENOS) expresionMultiplicativa)*
    ;

expresionMultiplicativa
    : expresionUnaria ((POR | DIV | MODULO) expresionUnaria)*
    ;

expresionUnaria
    : (NON | NEGACION) expresionUnaria
    | MENOS expresionUnaria
    | factor
    ;

accesoVariable
    : IDENTIFICADOR sufijoAcceso*
    ;

sufijoAcceso
    : PUNTO IDENTIFICADOR
    | CORCHETE_IZQ expresion CORCHETE_DER
    | PAREN_IZQ argumentos? PAREN_DER
    ;

factor
    : NUMERO
    | DECIMAL
    | CADENA
    | CARACTER
    | VERUM
    | FALSUS
    | NULL
    | NOVUS IDENTIFICADOR PAREN_IZQ argumentos? PAREN_DER
    | accesoVariable
    | literalLlaves
    | PAREN_IZQ expresion PAREN_DER
    ;


// ====================================
//              LEXER
// ====================================

VARIABILES_MAKER : 'VARIABILES>';
MAIOR_MAKER : 'MAIOR>';
FINIS : 'FINIS';

IMPORT : 'import';
ESTO : 'esto';
SERIES : 'series';
NOVUS : 'novus';
NULL : 'null';

SI : 'si';
ALITER : 'aliter';
DUM : 'dum';
FACERE : 'facere';
PER : 'per';
PERGE : 'perge';
INTERRUMPE : 'interrumpe';
NON : 'non';
VERUM : 'verum';
FALSUS : 'falsus';
NUMERUS : 'numerus';
DECIMALIS : 'decimalis';
TEXTUM : 'textum';
LITTERA : 'littera';
BOOL : 'bool';

OR : '||';
AND : '&&';
IGUAL : '==';
DISTINTO : '!=';
MENOR_IGUAL : '<=';
MAYOR_IGUAL : '>=';
INCREMENTO : '++';
DECREMENTO : '--';
MAS_ASIGNA : '+=';
MENOS_ASIGNA : '-=';
POR_ASIGNA : '*=';
LEER : '<<';
ESCRIBIR : '>>';
MENOR : '<';
MAYOR : '>';
ASIGNACION : '=';
MAS : '+';
MENOS : '-';
POR : '*';
DIV : '/';
MODULO : '%';
NEGACION : '!';
INTERROGACION : '?';

PAREN_IZQ : '(';
PAREN_DER : ')';
LLAVE_IZQ : '{';
LLAVE_DER : '}';
CORCHETE_IZQ : '[';
CORCHETE_DER : ']';
DOS_PUNTOS : ':';
PUNTO_COMA : ';';
PUNTO : '.';
COMA : ',';

// ================ MACROS =====================

NUMERO : [0-9]+;
DECIMAL : NUMERO '.' NUMERO;
CADENA          : '"' ( '\\' . | ~["\\] )* '"';
CARACTER        : '\'' ( '\\' . | ~['\\] ) '\'';
IDENTIFICADOR   : [a-zA-Z_][a-zA-Z0-9_]*;

COMENTARIO_LINEA  : '//' ~[\r\n]* -> channel(HIDDEN);
COMENTARIO_BLOQUE : '/*' .*? '*/' -> channel(HIDDEN);
WS                : [ \t\r\n]+ -> channel(HIDDEN);
```
