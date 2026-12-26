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