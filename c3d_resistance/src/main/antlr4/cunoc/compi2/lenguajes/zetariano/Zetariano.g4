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