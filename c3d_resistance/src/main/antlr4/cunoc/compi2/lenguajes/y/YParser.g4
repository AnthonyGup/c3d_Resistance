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


