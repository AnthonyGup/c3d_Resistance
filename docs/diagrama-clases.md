# Diagrama de clases

Generado a partir del código fuente de `c3d_resistance/src/main/java`. Incluye las 141 clases, interfaces, enumeraciones y registros del proyecto, incluidos los anidados. Las clases que ANTLR4 genera desde las gramáticas no se dibujan.

**Notación:** `<|--` herencia, `<|..` implementación, `*--` clase anidada, `-->` asociación (atributo), `..>` dependencia (uso). `+` público, `-` privado, `#` protegido, `~` de paquete. Se omiten getters, setters, constructores y métodos privados.

## Vista general por capas

```mermaid
flowchart TD
    UI["IDE Swing (ui)"] --> SC["ServicioCompilacion (compilador)"]
    SC --> ANTLR["Lexers y parsers ANTLR4"]
    SC --> B["Constructores del AST (ast.builders)"]
    B --> AST["AST (ast)"]
    AST --> SEM["Análisis semántico (semantico)"]
    AST --> C3D["Cuartetas (c3d)"]
    SC --> ERR["Errores (errores)"]
    C3D --> GC["GeneradorC (generador)"]
    C3D --> GR["GeneradorRiscV (riscv.generacion)"]
    UI --> GCC["ServicioC: gcc"]
    UI --> RARS["EjecutorRars: RARS"]
```

## 1. Árbol de sintaxis (AST): base, declaraciones y programa

Paquetes: `ast`, `ast.declaracion`, `ast.programa` (11 tipos).

```mermaid
classDiagram
    direction LR
    class Atributo {
        -String visibilidad
        -Tipo tipo
        -String nombreTipo
        -int dimensiones
        -String nombre
        -Nodo inicializador
        +Atributo(String, Tipo, String, int, String, Nodo, int, int)
        +analizar(ContextoSemantico) TipoSemantico
        +generar(ContextoC3D) ResultadoC3D
    }
    class Clase {
        -boolean publica
        -String nombre
        -String superclase
        -List~Atributo~ atributos
        -List~ConstructorDecl~ constructores
        -List~Metodo~ metodos
        +Clase(boolean, String, String, List~Atributo~, List~ConstructorDecl~, List~Metodo~, int, int)
        +analizar(ContextoSemantico) TipoSemantico
        +generar(ContextoC3D) ResultadoC3D
    }
    class ConstructorDecl {
        -String visibilidad
        -String nombre
        -List~Parametro~ parametros
        -Bloque cuerpo
        +ConstructorDecl(String, String, List~Parametro~, Bloque, int, int)
        +analizar(ContextoSemantico) TipoSemantico
        +generar(ContextoC3D, List~Atributo~) ResultadoC3D
        ~generarConstructor(ContextoC3D, String, List~Parametro~, List~Nodo~, List~Atributo~)$
        +generar(ContextoC3D) ResultadoC3D
    }
    class Estructura {
        -String nombre
        -List~DeclaracionVariable~ campos
        +Estructura(int, int, String, List~DeclaracionVariable~)
        +analizar(ContextoSemantico) TipoSemantico
        +generar(ContextoC3D) ResultadoC3D
    }
    class Funcion {
        -String nombre
        -List~Parametro~ parametros
        -Tipo tipoRetorno
        -String nombreTipoRetorno
        -Bloque cuerpo
        +Funcion(int, int, String, List~Parametro~, Tipo, String, Bloque)
        +analizar(ContextoSemantico) TipoSemantico
        +generar(ContextoC3D) ResultadoC3D
    }
    class Metodo {
        -boolean override
        -String visibilidad
        -Tipo tipoRetorno
        -String nombreTipoRetorno
        -int dimensionesRetorno
        -String nombre
        -List~Parametro~ parametros
        -Bloque cuerpo
        +Metodo(boolean, String, Tipo, String, int, String, List~Parametro~, Bloque, int, int)
        +analizar(ContextoSemantico) TipoSemantico
        +generar(ContextoC3D) ResultadoC3D
    }
    class Parametro {
        -String nombre
        -Tipo tipo
        -String nombreTipo
        -boolean porReferencia
        -boolean esArreglo
        +Parametro(int, int, String, Tipo, String, boolean, boolean)
        +esPorReferencia() Boolean
        +esArreglo() boolean
        +tipos(List~Parametro~)$ List~TipoSemantico~
        +analizar(ContextoSemantico) TipoSemantico
    }
    class Nodo {
        -int linea
        -int columna
        #Nodo(int, int)
        +analizar(ContextoSemantico) TipoSemantico
        +generar(ContextoC3D) ResultadoC3D
    }
    class Bloque {
        -List~Nodo~ sentencias
        -AnalizadorFlujo.ResultadoFlujo flujoSalida
        +Bloque(List~Nodo~, int, int)
        +analizar(ContextoSemantico) TipoSemantico
        +generar(ContextoC3D) ResultadoC3D
    }
    class Programa {
        -List~Nodo~ sentencias
        +Programa(List~Nodo~, int, int)
        +analizar(ContextoSemantico) TipoSemantico
        +generar(ContextoC3D) ResultadoC3D
        +generarDeclaraciones(ContextoC3D)
        +generarSentencias(ContextoC3D)
    }
    class Tipo {
        <<enumeration>>
        NUMERUS
        DECIMALIS
        TEXTUM
        LITTERA
        BOOL
        NULO
        STRUCT
        ARRAY
        VOID
        +fromPigLatin(String)$ Tipo
        +fromY(String)$ Tipo
        +fromZetariano(String)$ Tipo
    }
    class AnalizadorFlujo
    class DeclaracionVariable
    Nodo <|-- Atributo
    Nodo <|-- Clase
    Clase --> Atributo
    Clase --> ConstructorDecl
    Clase --> Metodo
    Clase ..> Parametro
    Nodo <|-- ConstructorDecl
    ConstructorDecl --> Bloque
    ConstructorDecl --> Parametro
    ConstructorDecl ..> Atributo
    Nodo <|-- Estructura
    Estructura --> DeclaracionVariable
    Nodo <|-- Funcion
    Funcion --> Bloque
    Funcion --> Parametro
    Nodo <|-- Metodo
    Metodo --> Bloque
    Metodo --> Parametro
    Nodo <|-- Parametro
    Nodo <|-- Bloque
    Bloque --> AnalizadorFlujo
    Nodo <|-- Programa
```

## 2. AST: expresiones

Paquetes: `ast.expresion` (13 tipos).

```mermaid
classDiagram
    direction LR
    class Acceso {
        -String nombre
        -List~SufijoAcceso~ sufijos
        -Map~SufijoAcceso，FirmaFuncion~ firmasResueltas
        +Acceso(String, List~SufijoAcceso~, int, int)
        +esInvocacion() boolean
        +esLValue() boolean
        +generar(ContextoC3D) ResultadoC3D
        +resolverDestino(ContextoC3D) Destino
        +analizar(ContextoSemantico) TipoSemantico
    }
    class Destino {
        -Operando variable
        -Operando direccion
        -TipoSemantico tipo
        +leer(ContextoC3D) ResultadoC3D
        +escribir(ContextoC3D, Operando)
    }
    class ArregloLiteral {
        -List~Nodo~ valores
        +ArregloLiteral(List~Nodo~, int, int)
        +analizar(ContextoSemantico) TipoSemantico
        +generar(ContextoC3D) ResultadoC3D
        +generarPlano(ContextoC3D, int) ResultadoC3D
    }
    class Binaria {
        -Nodo izquierda
        -String operador
        -Nodo derecha
        +Binaria(Nodo, String, Nodo, int, int)
        +analizar(ContextoSemantico) TipoSemantico
        +generar(ContextoC3D) ResultadoC3D
    }
    class IncrementoPostfijo {
        -Acceso objetivo
        -boolean incremento
        +IncrementoPostfijo(Acceso, boolean, int, int)
        +analizar(ContextoSemantico) TipoSemantico
        +generar(ContextoC3D) ResultadoC3D
        +esIncremento() boolean
    }
    class Literal {
        -Tipo tipo
        -String valor
        +Literal(Tipo, String, int, int)
        +analizar(ContextoSemantico) TipoSemantico
        +generar(ContextoC3D) ResultadoC3D
    }
    class LiteralEstructura {
        -String nombreTipo
        -List~Nodo~ valores
        +LiteralEstructura(List~Nodo~, String, int, int)
        +analizar(ContextoSemantico) TipoSemantico
        +generar(ContextoC3D) ResultadoC3D
    }
    class NuevoArreglo {
        -Tipo tipoElemento
        -String nombreTipo
        -List~Nodo~ dimensiones
        -int tamanoElemento
        +NuevoArreglo(Tipo, String, List~Nodo~, int, int)
        +analizar(ContextoSemantico) TipoSemantico
        +generar(ContextoC3D) ResultadoC3D
    }
    class NuevoObjeto {
        -String nombreClase
        -List~Nodo~ argumentos
        -FirmaFuncion constructorElegido
        +NuevoObjeto(String, List~Nodo~, int, int)
        +analizar(ContextoSemantico) TipoSemantico
        +generar(ContextoC3D) ResultadoC3D
    }
    class SufijoAcceso {
        -TipoSufijo tipo
        -String nombreCampo
        -Nodo indice
        -List~Nodo~ argumentos
        +campo(String)$ SufijoAcceso
        +indice(Nodo)$ SufijoAcceso
        +llamada(List~Nodo~)$ SufijoAcceso
    }
    class TipoSufijo {
        <<enumeration>>
        CAMPO
        INDICE
        LLAMADA
    }
    class Ternario {
        -Nodo condicion
        -Nodo verdadero
        -Nodo falso
        +Ternario(Nodo, Nodo, Nodo, int, int)
        +analizar(ContextoSemantico) TipoSemantico
        +generar(ContextoC3D) ResultadoC3D
    }
    class Unaria {
        -String operador
        -Nodo expresion
        +Unaria(String, Nodo, int, int)
        +analizar(ContextoSemantico) TipoSemantico
        +generar(ContextoC3D) ResultadoC3D
    }
    class FirmaFuncion
    class Nodo
    Nodo <|-- Acceso
    Acceso --> FirmaFuncion
    Acceso --> SufijoAcceso
    Acceso ..> Literal
    Acceso *-- Destino
    Nodo <|-- ArregloLiteral
    Nodo <|-- Binaria
    Nodo <|-- IncrementoPostfijo
    IncrementoPostfijo --> Acceso
    Nodo <|-- Literal
    Nodo <|-- LiteralEstructura
    Nodo <|-- NuevoArreglo
    Nodo <|-- NuevoObjeto
    NuevoObjeto --> FirmaFuncion
    SufijoAcceso --> TipoSufijo
    SufijoAcceso *-- TipoSufijo
    Nodo <|-- Ternario
    Nodo <|-- Unaria
```

## 3. AST: sentencias

Paquetes: `ast.sentencia` (20 tipos).

```mermaid
classDiagram
    direction LR
    class Asignacion {
        -Acceso objetivo
        -Nodo valor
        +Asignacion(Acceso, Nodo, int, int)
        +analizar(ContextoSemantico) TipoSemantico
        +generar(ContextoC3D) ResultadoC3D
    }
    class Caso {
        -Nodo valor
        -Bloque bloque
        +Caso(Nodo, Bloque, int, int)
        +analizar(ContextoSemantico) TipoSemantico
        +analizar(ContextoSemantico, TipoSemantico) TipoSemantico
        +esDefecto() boolean
    }
    class Continuar {
        +Continuar(int, int)
        +analizar(ContextoSemantico) TipoSemantico
        +generar(ContextoC3D) ResultadoC3D
    }
    class DeclaracionArreglo {
        -String nombre
        -int tamano
        -Tipo tipoElemento
        -String nombreTipo
        -List~Nodo~ inicializadores
        +DeclaracionArreglo(String, int, Tipo, String, List~Nodo~, int, int)
        +analizar(ContextoSemantico) TipoSemantico
        +generar(ContextoC3D) ResultadoC3D
    }
    class DeclaracionVariable {
        -String nombre
        -Tipo tipo
        -String nombreTipo
        -Nodo inicializador
        -List~Nodo~ dimensiones
        +DeclaracionVariable(String, Tipo, String, Nodo, int, int, List~Nodo~)
        +DeclaracionVariable(String, Tipo, String, Nodo, int, int)
        +obtenerTipo(ContextoSemantico) TipoSemantico
        +analizar(ContextoSemantico) TipoSemantico
        +generar(ContextoC3D) ResultadoC3D
        +reservarEstructura(ContextoC3D, String)$ Operando
    }
    class Decremento {
        -Acceso objetivo
        +Decremento(Acceso, int, int)
        +analizar(ContextoSemantico) TipoSemantico
        +generar(ContextoC3D) ResultadoC3D
    }
    class HacerMientras {
        -Bloque bloque
        -Nodo condicion
        +HacerMientras(Bloque, Nodo, int, int)
        +analizar(ContextoSemantico) TipoSemantico
        +generar(ContextoC3D) ResultadoC3D
    }
    class Importacion {
        -String ruta
        +Importacion(String, int, int)
        +analizar(ContextoSemantico) TipoSemantico
        +generar(ContextoC3D) ResultadoC3D
    }
    class Imprimir {
        -List~Nodo~ expresiones
        -boolean saltoLinea
        +Imprimir(List~Nodo~, int, int)
        +Imprimir(List~Nodo~, int, int, boolean)
        +analizar(ContextoSemantico) TipoSemantico
        +generar(ContextoC3D) ResultadoC3D
    }
    class Incremento {
        -Acceso objetivo
        +Incremento(Acceso, int, int)
        +analizar(ContextoSemantico) TipoSemantico
        +generar(ContextoC3D) ResultadoC3D
    }
    class Leer {
        -Acceso objetivo
        -TipoSemantico tipoEsperado
        +Leer(Acceso, int, int)
        +analizar(ContextoSemantico) TipoSemantico
        +generar(ContextoC3D) ResultadoC3D
        +esperar(TipoSemantico)
    }
    class Llamada {
        -Acceso acceso
        +Llamada(Acceso, int, int)
        +analizar(ContextoSemantico) TipoSemantico
        +generar(ContextoC3D) ResultadoC3D
    }
    class Mientras {
        -Nodo condicion
        -Bloque bloque
        +Mientras(Nodo, Bloque, int, int)
        +analizar(ContextoSemantico) TipoSemantico
        +generar(ContextoC3D) ResultadoC3D
    }
    class Paquete {
        -String ruta
        +Paquete(String, int, int)
        +analizar(ContextoSemantico) TipoSemantico
        +generar(ContextoC3D) ResultadoC3D
    }
    class Para {
        -Nodo inicializador
        -Nodo condicion
        -Nodo paso
        -Bloque bloque
        +Para(Nodo, Nodo, Nodo, Bloque, int, int)
        +analizar(ContextoSemantico) TipoSemantico
        +generar(ContextoC3D) ResultadoC3D
    }
    class RamaSi {
        -Nodo condicion
        -Bloque bloque
        +RamaSi(Nodo, Bloque, int, int)
        +esElse() boolean
        +analizar(ContextoSemantico) TipoSemantico
        +generar(ContextoC3D) ResultadoC3D
    }
    class Retorno {
        -Nodo expresion
        +Retorno(Nodo, int, int)
        +analizar(ContextoSemantico) TipoSemantico
        +generar(ContextoC3D) ResultadoC3D
    }
    class Romper {
        +Romper(int, int)
        +analizar(ContextoSemantico) TipoSemantico
        +generar(ContextoC3D) ResultadoC3D
    }
    class Seleccion {
        -Nodo expresion
        -List~Caso~ casos
        +Seleccion(int, int, Nodo, List~Caso~)
        +analizar(ContextoSemantico) TipoSemantico
        +generar(ContextoC3D) ResultadoC3D
    }
    class Si {
        -Nodo condicion
        -Bloque bloqueSi
        -List~RamaSi~ ramas
        +Si(Nodo, Bloque, List~RamaSi~, int, int)
        +analizar(ContextoSemantico) TipoSemantico
        +generar(ContextoC3D) ResultadoC3D
    }
    class Acceso
    class Bloque
    class Nodo
    Nodo <|-- Asignacion
    Asignacion --> Acceso
    Asignacion ..> Leer
    Nodo <|-- Caso
    Caso --> Bloque
    Nodo <|-- Continuar
    Nodo <|-- DeclaracionArreglo
    DeclaracionArreglo ..> DeclaracionVariable
    Nodo <|-- DeclaracionVariable
    DeclaracionVariable ..> Leer
    Nodo <|-- Decremento
    Decremento --> Acceso
    Nodo <|-- HacerMientras
    HacerMientras --> Bloque
    Nodo <|-- Importacion
    Nodo <|-- Imprimir
    Nodo <|-- Incremento
    Incremento --> Acceso
    Nodo <|-- Leer
    Leer --> Acceso
    Nodo <|-- Llamada
    Llamada --> Acceso
    Nodo <|-- Mientras
    Mientras --> Bloque
    Nodo <|-- Paquete
    Nodo <|-- Para
    Para --> Bloque
    Nodo <|-- RamaSi
    RamaSi --> Bloque
    Nodo <|-- Retorno
    Nodo <|-- Romper
    Nodo <|-- Seleccion
    Seleccion --> Caso
    Nodo <|-- Si
    Si --> Bloque
    Si --> RamaSi
```

## 4. Constructores del AST (visitors de ANTLR)

Paquetes: `ast.builders` (3 tipos).

```mermaid
classDiagram
    direction LR
    class PiglatinAstBuilder {
        +visitPrograma(PiglatinParser.ProgramaContext) Nodo
        +visitImportacion(PiglatinParser.ImportacionContext) Nodo
        +visitDeclaracion(PiglatinParser.DeclaracionContext) Nodo
        +visitDeclaracionVariable(PiglatinParser.DeclaracionVariableContext) Nodo
        +visitDeclaracionArreglo(PiglatinParser.DeclaracionArregloContext) Nodo
        +visitLiteralLlaves(PiglatinParser.LiteralLlavesContext) Nodo
        +visitSentencia(PiglatinParser.SentenciaContext) Nodo
        +visitAsignacion(PiglatinParser.AsignacionContext) Nodo
        +visitAsignacionCompuesta(PiglatinParser.AsignacionCompuestaContext) Nodo
        +visitIncremento(PiglatinParser.IncrementoContext) Nodo
        +visitDecremento(PiglatinParser.DecrementoContext) Nodo
        +visitLlamada(PiglatinParser.LlamadaContext) Nodo
        +visitLeer(PiglatinParser.LeerContext) Nodo
        +visitImprimir(PiglatinParser.ImprimirContext) Nodo
        +visitPerge(PiglatinParser.PergeContext) Nodo
        +visitInterrumpe(PiglatinParser.InterrumpeContext) Nodo
        +visitCondicional(PiglatinParser.CondicionalContext) Nodo
        +visitCuerpoBloque(PiglatinParser.CuerpoBloqueContext) Nodo
        +visitCiclo(PiglatinParser.CicloContext) Nodo
        +visitDum(PiglatinParser.DumContext) Nodo
        +visitFacere(PiglatinParser.FacereContext) Nodo
        +visitPer(PiglatinParser.PerContext) Nodo
        +visitInicializadorCiclo(PiglatinParser.InicializadorCicloContext) Nodo
        +visitPasoCiclo(PiglatinParser.PasoCicloContext) Nodo
        +visitExpresion(PiglatinParser.ExpresionContext) Nodo
        +visitExpresionOr(PiglatinParser.ExpresionOrContext) Nodo
        +visitExpresionAnd(PiglatinParser.ExpresionAndContext) Nodo
        +visitExpresionIgualdad(PiglatinParser.ExpresionIgualdadContext) Nodo
        +visitExpresionRelacional(PiglatinParser.ExpresionRelacionalContext) Nodo
        +visitExpresionAditiva(PiglatinParser.ExpresionAditivaContext) Nodo
        +visitExpresionMultiplicativa(PiglatinParser.ExpresionMultiplicativaContext) Nodo
        +visitExpresionUnaria(PiglatinParser.ExpresionUnariaContext) Nodo
        +visitAccesoVariable(PiglatinParser.AccesoVariableContext) Nodo
        +visitFactor(PiglatinParser.FactorContext) Nodo
    }
    class YAstBuilder {
        -ContextoSemantico contexto
        +YAstBuilder()
        +YAstBuilder(ContextoSemantico)
        +visitPrograma(YParser.ProgramaContext) Nodo
        +visitEstructura(YParser.EstructuraContext) Nodo
        +visitCampoEstructura(YParser.CampoEstructuraContext) DeclaracionVariable
        +visitFuncion(YParser.FuncionContext) Nodo
        +visitParametro(YParser.ParametroContext) Nodo
        +visitSentencia(YParser.SentenciaContext) Nodo
        +visitImprimirSentencia(YParser.ImprimirSentenciaContext) Nodo
        +visitLeerSentencia(YParser.LeerSentenciaContext) Nodo
        +visitDeclaracionVariable(YParser.DeclaracionVariableContext) Nodo
        +visitAsignacion(YParser.AsignacionContext) Nodo
        +visitIncremento(YParser.IncrementoContext) Nodo
        +visitDecremento(YParser.DecrementoContext) Nodo
        +visitRetornoSentencia(YParser.RetornoSentenciaContext) Nodo
        +visitCondicional(YParser.CondicionalContext) Nodo
        +visitSeleccion(YParser.SeleccionContext) Nodo
        +visitCasoBloque(YParser.CasoBloqueContext) Caso
        +visitParaCiclo(YParser.ParaCicloContext) Nodo
        +visitInicializadorPara(YParser.InicializadorParaContext) Nodo
        +visitPasoPara(YParser.PasoParaContext) Nodo
        +visitMientrasCiclo(YParser.MientrasCicloContext) Nodo
        +visitHacerMientrasCiclo(YParser.HacerMientrasCicloContext) Nodo
        +visitExpresion(YParser.ExpresionContext) Nodo
        +visitExpresionOr(YParser.ExpresionOrContext) Nodo
        +visitExpresionAnd(YParser.ExpresionAndContext) Nodo
        +visitExpresionIgualdad(YParser.ExpresionIgualdadContext) Nodo
        +visitExpresionRelacional(YParser.ExpresionRelacionalContext) Nodo
        +visitExpresionAditiva(YParser.ExpresionAditivaContext) Nodo
        +visitExpresionMultiplicativa(YParser.ExpresionMultiplicativaContext) Nodo
        +visitExpresionUnaria(YParser.ExpresionUnariaContext) Nodo
        +visitAccesoVariable(YParser.AccesoVariableContext) Nodo
        +visitFactor(YParser.FactorContext) Nodo
        +visitLiteral(YParser.LiteralContext) Nodo
    }
    class ZetarianoAstBuilder {
        -ContextoSemantico contexto
        +ZetarianoAstBuilder()
        +ZetarianoAstBuilder(ContextoSemantico)
        +visitPrograma(ZetarianoParser.ProgramaContext) Nodo
        +visitPaquete(ZetarianoParser.PaqueteContext) Nodo
        +visitImportacion(ZetarianoParser.ImportacionContext) Nodo
        +visitClase(ZetarianoParser.ClaseContext) Nodo
        +visitCampoAtributo(ZetarianoParser.CampoAtributoContext) Atributo
        +visitConstructor(ZetarianoParser.ConstructorContext) ConstructorDecl
        +visitMetodo(ZetarianoParser.MetodoContext) Metodo
        +visitParametro(ZetarianoParser.ParametroContext) Parametro
        +visitBloque(ZetarianoParser.BloqueContext) Nodo
        +visitSentencia(ZetarianoParser.SentenciaContext) Nodo
        +visitImprimirSentencia(ZetarianoParser.ImprimirSentenciaContext) Nodo
        +visitLeerSentencia(ZetarianoParser.LeerSentenciaContext) Nodo
        +visitDeclaracionVariable(ZetarianoParser.DeclaracionVariableContext) Nodo
        +visitAsignacion(ZetarianoParser.AsignacionContext) Nodo
        +visitAsignacionCompuesta(ZetarianoParser.AsignacionCompuestaContext) Nodo
        +visitIncremento(ZetarianoParser.IncrementoContext) Nodo
        +visitDecremento(ZetarianoParser.DecrementoContext) Nodo
        +visitLlamada(ZetarianoParser.LlamadaContext) Nodo
        +visitRetorno(ZetarianoParser.RetornoContext) Nodo
        +visitCondicional(ZetarianoParser.CondicionalContext) Nodo
        +visitSeleccion(ZetarianoParser.SeleccionContext) Nodo
        +visitCasoBloque(ZetarianoParser.CasoBloqueContext) Caso
        +visitFor(ZetarianoParser.ForContext) Nodo
        +visitForInit(ZetarianoParser.ForInitContext) Nodo
        +visitForUpdate(ZetarianoParser.ForUpdateContext) Nodo
        +visitWhile(ZetarianoParser.WhileContext) Nodo
        +visitDoWhile(ZetarianoParser.DoWhileContext) Nodo
        +visitExpresion(ZetarianoParser.ExpresionContext) Nodo
        +visitExpresionOr(ZetarianoParser.ExpresionOrContext) Nodo
        +visitExpresionAnd(ZetarianoParser.ExpresionAndContext) Nodo
        +visitExpresionIgualdad(ZetarianoParser.ExpresionIgualdadContext) Nodo
        +visitExpresionRelacional(ZetarianoParser.ExpresionRelacionalContext) Nodo
        +visitExpresionAditiva(ZetarianoParser.ExpresionAditivaContext) Nodo
        +visitExpresionMultiplicativa(ZetarianoParser.ExpresionMultiplicativaContext) Nodo
        +visitExpresionUnaria(ZetarianoParser.ExpresionUnariaContext) Nodo
        +visitAccesoVariable(ZetarianoParser.AccesoVariableContext) Nodo
        +visitFactor(ZetarianoParser.FactorContext) Nodo
        +visitLiteralArreglo(ZetarianoParser.LiteralArregloContext) Nodo
    }
```

## 5. Análisis semántico

Paquetes: `semantico`, `semantico.helpers`, `semantico.pila` (20 tipos).

```mermaid
classDiagram
    direction LR
    class Ambito {
        -String nombre
        -Map~String，Simbolo~ simbolos
        +Ambito(String)
        +declarar(Simbolo) boolean
        +obtener(String) Simbolo
    }
    class AnalizadorFlujo {
        -ResultadoFlujo NORMAL$
        -ResultadoFlujo RETORNO$
        -ResultadoFlujo BREAK$
        -ResultadoFlujo CONTINUE$
        +evaluar(Nodo)$ ResultadoFlujo
        +evaluarLista(List~Nodo~)$ ResultadoFlujo
        +analizarBloque(Bloque, ContextoSemantico)$ ResultadoFlujo
    }
    class TipoFlujo {
        <<enumeration>>
        NORMAL
        RETORNO
        BREAK
        CONTINUE
    }
    class ResultadoFlujo {
        <<record>>
        +Set~TipoFlujo~ salidas
        +siempreRetorna() boolean
        +puedeContinuarNormal() boolean
    }
    class CategoriaSimbolo {
        <<enumeration>>
        VARIABLE
        PARAMETRO
        FUNCION
        ESTRUCTURA
        CLASE
        ATRIBUTO
        CONSTRUCTOR
        METODO
    }
    class ContextoSemantico {
        -List~ErrorSemantico~ errores
        -List~ErrorSemantico~ advertencias
        -TablaSimbolos tablaSimbolos
        -TablaTipos tablaTipos
        -int profundidadCiclo
        -int profundidadSeleccion
        -int profundidadFuncion
        -TipoSemantico tipoRetornoActual
        -String claseActual
        -String archivoActual
        -boolean enConstructor
        -boolean superConstructorLlamado
        +ContextoSemantico()
        +reportar(String, int, int)
        +advertir(String, int, int)
        +paqueteDe(String)$ String
        +hayErrores() boolean
        +entrarCiclo()
        +salirCiclo()
        +estaEnCiclo() boolean
        +entrarSeleccion()
        +salirSeleccion()
        +estaEnSeleccion() boolean
        +entrarFuncion(TipoSemantico)
        +salirFuncion()
        +entrarConstructor()
        +salirConstructor()
        +estaEnConstructor() boolean
        +yaLlamoSuperConstructor() boolean
        +marcarSuperConstructor()
        +esNombreReservado(String) boolean
        +estaEnFuncion() boolean
    }
    class ErrorSemantico {
        -String mensaje
        -int linea
        -int columna
        -String archivo
        +ErrorSemantico(String, int, int)
        +ErrorSemantico(String, int, int, String)
        +toString() String
    }
    class FirmaFuncion {
        -String nombre
        -TipoSemantico retorno
        -List~TipoSemantico~ parametros
        -List~Boolean~ porReferencia
        -CategoriaSimbolo categoria
        -String propietario
        -String nombreInterno
        +FirmaFuncion(String, TipoSemantico, List~TipoSemantico~, List~Boolean~, CategoriaSimbolo, String)
        +FirmaFuncion(String, TipoSemantico, List~TipoSemantico~, List~Boolean~, CategoriaSimbolo, String, String)
        +conNombreInterno(String) FirmaFuncion
        +esConstructor() boolean
        +mismaFirma(FirmaFuncion) boolean
        +coincidenciaExacta(List~TipoSemantico~) boolean
        +compatible(List~TipoSemantico~) boolean
        +compatible(List~TipoSemantico~, TablaTipos) boolean
    }
    class CompatibilidadTipos {
        +esNumerico(TipoSemantico)$ boolean
        +esBooleano(TipoSemantico)$ boolean
        +esAsignable(TipoSemantico, TipoSemantico)$ boolean
        +esAsignable(TipoSemantico, TipoSemantico, TablaTipos)$ boolean
        +equivalentes(TipoSemantico, TipoSemantico)$ boolean
    }
    class InfoClase {
        -String nombre
        -String superclase
        -LinkedHashMap~String，TipoSemantico~ atributos
        -LinkedHashMap~String，List~FirmaFuncion~~ metodos
        -List~FirmaFuncion~ constructores
        -Map~String，String~ visibilidades
        -String paquete
        +InfoClase(String, String)
        +agregarAtributo(String, TipoSemantico) boolean
        +agregarMetodo(FirmaFuncion) FirmaFuncion
        +agregarConstructor(FirmaFuncion) FirmaFuncion
        +buscarAtributo(String) TipoSemantico
        +existeAtributo(String) boolean
        +buscarMetodos(String) List~FirmaFuncion~
        +buscarConstructores() List~FirmaFuncion~
    }
    class InfoEstructura {
        -String nombre
        -LinkedHashMap~String，TipoSemantico~ campos
        +InfoEstructura(String)
        +agregarCampo(String, TipoSemantico) boolean
        +buscarCampo(String) TipoSemantico
        +existeCampo(String) boolean
    }
    class NodoPila {
        -T valor
        -NodoPila~T~ siguiente
        +NodoPila(T, NodoPila~T~)
    }
    class Pila {
        -NodoPila~T~ cima
        -int tamano
        +apilar(T)
        +desapilar() T
        +cima() T
        +estaVacia() boolean
        +iterator() Iterator~T~
        +apl()
    }
    class Pila_semantico {
        -NodoPila~T~ cima
        -int tamano
        +apilar(T)
        +desapilar() T
        +cima() T
        +estaVacia() boolean
        +iterator() Iterator~T~
    }
    class NodoPila_semantico {
        -T valor
        -NodoPila~T~ siguiente
    }
    class RegistroSimbolo {
        -Simbolo simbolo
        -String ambito
        +RegistroSimbolo(Simbolo, String)
    }
    class Simbolo {
        -String nombre
        -Tipo tipo
        -String nombreTipo
        -CategoriaSimbolo categoria
        -int dimensiones
        -int tamanoArreglo
        -int linea
        -int columna
        +Simbolo(String, Tipo, String, CategoriaSimbolo, int, int, int, int)
    }
    class TablaSimbolos {
        -Pila~Ambito~ ambitos
        -List~RegistroSimbolo~ registros
        +TablaSimbolos()
        +abrirAmbito()
        +abrirAmbito(String)
        +cerrarAmbito()
        +declarar(Simbolo) boolean
        +resolver(String) Simbolo
        +resolverActual(String) Simbolo
    }
    class TablaTipos {
        -Map~String，List~FirmaFuncion~~ funciones
        -Map~String，InfoEstructura~ estructuras
        -Map~String，InfoClase~ clases
        +TablaTipos()
        +registrarFuncion(FirmaFuncion) FirmaFuncion
        +registrarEstructura(InfoEstructura) boolean
        +registrarClase(InfoClase) boolean
        +buscarFunciones(String) List~FirmaFuncion~
        +buscarMetodos(String, String) List~FirmaFuncion~
        +buscarConstructores(String) List~FirmaFuncion~
        +buscarCampo(TipoSemantico, String) TipoSemantico
        +idClase(String) int
        +tamanoObjeto(String) int
        +offsetAtributo(String, String) int
        +implementaciones(String, FirmaFuncion) Map~String，List~Integer~~
        +esAccesible(String, String, String, String) boolean
        +buscarEstructura(String) InfoEstructura
        +buscarClase(String) InfoClase
        +existeTipo(String) boolean
        +buscarTipo(String) TipoSemantico
        +esSubtipo(String, String) boolean
    }
    class TipoSemantico {
        -Tipo tipo
        -String nombreTipo
        -int dimensiones
        +TipoSemantico(Tipo, String, int)
        +de(Tipo)$ TipoSemantico
        +struct(String)$ TipoSemantico
        +arreglo(Tipo, String, int)$ TipoSemantico
        +esArreglo() boolean
    }
    Ambito --> Simbolo
    AnalizadorFlujo --> ResultadoFlujo
    AnalizadorFlujo *-- TipoFlujo
    ResultadoFlujo *-- ResultadoFlujo
    ResultadoFlujo --> TipoFlujo
    ContextoSemantico --> ErrorSemantico
    ContextoSemantico --> TablaSimbolos
    ContextoSemantico --> TablaTipos
    FirmaFuncion --> CategoriaSimbolo
    FirmaFuncion ..> CompatibilidadTipos
    FirmaFuncion ..> TablaTipos
    CompatibilidadTipos ..> TablaTipos
    InfoClase --> FirmaFuncion
    Pila --> NodoPila
    Pila_semantico --> NodoPila_semantico
    Pila_semantico *-- NodoPila_semantico
    RegistroSimbolo --> Simbolo
    Simbolo --> CategoriaSimbolo
    TablaSimbolos --> Ambito
    TablaSimbolos --> Pila_semantico
    TablaSimbolos --> RegistroSimbolo
    TablaSimbolos ..> Simbolo
    TablaTipos --> FirmaFuncion
    TablaTipos --> InfoClase
    TablaTipos --> InfoEstructura
```

## 6. Servicio de compilación y errores

Paquetes: `compilador`, `errores`, `(raiz)` (8 tipos).

```mermaid
classDiagram
    direction LR
    class C3dResistanceApplication {
        +main(String[])$
    }
    class ResultadoCompilacion {
        -List~ErrorCompilacion~ errores
        -List~ErrorCompilacion~ advertencias
        -List~Object[]~ simbolos
        -List~Object[]~ tipos
        -List~Cuadrupla~ cuadruplas
        -List~Cuadrupla~ cuadruplasCrudas
        -String codigoC
        -String codigoRiscV
        -int strideMaximo
        +ResultadoCompilacion(List~ErrorCompilacion~, List~Object[]~, List~Object[]~, List~Cuadrupla~, String)
        +ResultadoCompilacion(List~ErrorCompilacion~, List~Object[]~, List~Object[]~, List~Cuadrupla~, String, int)
        +ResultadoCompilacion(List~ErrorCompilacion~, List~Object[]~, List~Object[]~, List~Cuadrupla~, List~Cuadrupla~, String, int)
        +ResultadoCompilacion(List~ErrorCompilacion~, List~ErrorCompilacion~, List~Object[]~, List~Object[]~, List~Cuadrupla~, List~Cuadrupla~, String, int)
        +ResultadoCompilacion(List~ErrorCompilacion~, List~ErrorCompilacion~, List~Object[]~, List~Object[]~, List~Cuadrupla~, List~Cuadrupla~, String, String, int)
        +hayErrores() boolean
    }
    class ServicioCompilacion {
        -Path baseCompilacion
        +compilar(Path, String) ResultadoCompilacion
    }
    class ProgramaImportado {
        <<record>>
        +Programa programa
        +Path archivo
    }
    class ErrorCompilacion {
        -TipoError tipo
        -String mensaje
        -int linea
        -int columna
        -String archivo
        +ErrorCompilacion(TipoError, String, int, int)
        +ErrorCompilacion(TipoError, String, int, int, String)
        +toString() String
    }
    class ErrorSintaxisListener {
        -GestorErrores gestorErrores
        +ErrorSintaxisListener(GestorErrores)
        +syntaxError(Recognizer~Object，Object~, Object, int, int, String, RecognitionException)
    }
    class GestorErrores {
        -List~ErrorCompilacion~ errores
        +GestorErrores()
        +agregar(ErrorCompilacion)
        +hayErrores() boolean
        +limpiar()
    }
    class TipoError {
        <<enumeration>>
        LEXICO
        SINTACTICO
        SEMANTICO
        ADVERTENCIA
    }
    class Programa
    ResultadoCompilacion --> ErrorCompilacion
    ServicioCompilacion ..> ErrorCompilacion
    ServicioCompilacion ..> ErrorSintaxisListener
    ServicioCompilacion ..> GestorErrores
    ServicioCompilacion ..> ResultadoCompilacion
    ServicioCompilacion ..> TipoError
    ServicioCompilacion *-- ProgramaImportado
    ProgramaImportado --> Programa
    ErrorCompilacion --> TipoError
    ErrorSintaxisListener --> GestorErrores
    ErrorSintaxisListener ..> ErrorCompilacion
    ErrorSintaxisListener ..> TipoError
    GestorErrores --> ErrorCompilacion
```

## 7. Código intermedio (C3D) y generador de C

Paquetes: `c3d`, `generador` (8 tipos).

```mermaid
classDiagram
    direction LR
    class ContextoC3D {
        -List~Cuadrupla~ cuadruplas
        -Pila~String~ etiquetasSalidaCiclo
        -Pila~String~ etiquetasInicioCiclo
        -Pila~String~ etiquetasSalidaBreak
        -Pila~Map~String，Integer~~ variablesGuardadas
        -Pila~Map~String，TipoSemantico~~ tiposGuardados
        -Pila~Integer~ offsetsGuardados
        -Map~String，Integer~ offsetsVariables
        -Map~String，TipoSemantico~ tiposVariables
        -Set~String~ funcionesGlobales
        -TablaTipos tablaTipos
        -List~String~ cadenas
        -Map~String，List~Nodo~~ camposEstructuras
        -int contadorEtiquetas
        -int siguienteOffset
        -int strideMaximo
        -int posicionCadena
        -String ambitoActual
        -String claseActual
        -String superclaseActual
        +ContextoC3D()
        +ContextoC3D(TablaTipos)
        +registrarCadena(String) Operando
        +etiquetaFuncion(String, int) String
        +etiquetaMetodo(String, String, int) String
        +registrarEstructura(String, List~Nodo~)
        +etiquetaConstructor(String, int) String
        +nuevoTemporal() Operando
        +nuevaEtiqueta() String
        +emitir(String, Operando, Operando, Operando)
        +variable(String) Operando
        +literal(String) Operando
        +etiqueta(String) Operando
        +heap() Operando
        +declararVariable(String) Operando
        +declararVariable(String, TipoSemantico) Operando
        +direccionVariable(String) Operando
        +tieneVariable(String) boolean
        +tipoVariable(String) TipoSemantico
        +entrarAmbito(String)
        +salirAmbito(String)
        +entrarClase(String)
        +entrarClase(String, String)
        +salirClase()
        +registrarFuncionGlobal(String)
        +esFuncionGlobal(String) boolean
        +entrarCiclo(String, String)
        +salirCiclo()
        +entrarBreak(String)
        +salirBreak()
        +entrarFuncion()
        +salirFuncion()
    }
    class Cuadrupla {
        -String operacion
        -Operando arg1
        -Operando arg2
        -Operando resultado
        +Cuadrupla(String, Operando, Operando, Operando)
    }
    class NormalizadorC3D {
        -Pattern ACCESO_MARCO$
        -TablaTipos tablaTipos
        -int strideMaximo
        -List~Cuadrupla~ salida
        -Map~String，Integer~ offsetsCampos
        -Map~Integer，Integer~ idsLlamada
        -List~String~ etiquetasRetorno
        -Operando P
        -Operando H
        -Operando R
        -Operando A0
        -List~Operando~ parametrosPendientes
        -int contadorTemporal
        +NormalizadorC3D()
        +NormalizadorC3D(TablaTipos, int)
        +normalizar(List~Cuadrupla~) List~Cuadrupla~
    }
    class NormalizadorCadenas {
        -List~Cuadrupla~ salida
        -Operando H
        -int contadorTemporal
        -int contadorEtiqueta
        +NormalizadorCadenas()
        +normalizar(List~Cuadrupla~) List~Cuadrupla~
    }
    class Operando {
        -TipoOperando tipo
        -String valor
        +Operando(TipoOperando, String)
        +toString() String
    }
    class ResultadoC3D {
        -Operando lugar
        -TipoSemantico tipo
        +ResultadoC3D(Operando, TipoSemantico)
    }
    class TipoOperando {
        <<enumeration>>
        TEMPORAL
        VARIABLE
        LITERAL
        ETIQUETA
    }
    class GeneradorC {
        -Set~String~ BINARIOS$
        +generar(List~Cuadrupla~) String
    }
    class Pila
    class TablaTipos
    ContextoC3D --> Pila
    ContextoC3D --> TablaTipos
    ContextoC3D ..> TipoOperando
    NormalizadorC3D --> TablaTipos
    NormalizadorC3D ..> TipoOperando
    NormalizadorCadenas ..> TipoOperando
    Operando --> TipoOperando
    GeneradorC ..> TipoOperando
```

## 8. Backend RISC-V

Paquetes: `riscv.generacion`, `riscv.generacion.instrucciones`, `riscv.generacion.operandos`, `riscv.generacion.runtime`, `riscv.ejecucion` (23 tipos).

```mermaid
classDiagram
    direction LR
    class EjecutorRars {
        -PreparadorAsmRiscV preparadorAsm
        -PreparadorEntradaRiscV preparadorEntrada
        -int maxPasos
        +EjecutorRars()
        +EjecutorRars(PreparadorAsmRiscV, PreparadorEntradaRiscV, int)
        +comandoInteractivo(Path)$ List~String~
        +ejecutar(String, String) ResultadoEjecucionRiscV
        +ejecutar(String, String, int) ResultadoEjecucionRiscV
    }
    class EstadoEjecucionRiscV {
        <<enumeration>>
        OK
        ERROR_ENSAMBLADO
        ERROR_EJECUCION
        LIMITE_PASOS
    }
    class PreparadorAsmRiscV {
        +preparar(String) String
    }
    class PreparadorEntradaRiscV {
        +preparar(String) String
    }
    class PreparadorTextoRiscV {
        +preparar(String) String
    }
    class ResultadoEjecucionRiscV {
        -EstadoEjecucionRiscV estado
        -String salida
        -String mensaje
        -int codigoSalida
        +ResultadoEjecucionRiscV(EstadoEjecucionRiscV, String, String, int)
    }
    class EmisorRiscV {
        -List~String~ datos
        -List~String~ texto
        +EmisorRiscV()
        +dato(String)
        +ins(String)
        +etiqueta(String)
        +crudo(String)
        +construir() String
    }
    class GeneradorRiscV {
        -EmisorRiscV emisor
        -RegistroRiscV registros
        -NombreOperandoRiscV nombres
        -PlanificadorSlotsRiscV slots
        -TablaLiteralesRiscV literales
        -EtiquetasRiscV etiquetas
        -AccesoOperandoRiscV acceso
        -List~TraduccionRiscV~ traducciones
        -RuntimeEntradaRiscV runtimeEntrada
        -RuntimeSalidaRiscV runtimeSalida
        +GeneradorRiscV()
        +generar(List~Cuadrupla~) String
    }
    class TraduccionAritmeticaRiscV {
        -RegistroRiscV registros
        +TraduccionAritmeticaRiscV(AccesoOperandoRiscV, EtiquetasRiscV, RegistroRiscV)
        +soporta(String) boolean
        +traducir(Cuadrupla, EmisorRiscV)
    }
    class TraduccionControlRiscV {
        -RegistroRiscV registros
        -int contadorSaltos
        +TraduccionControlRiscV(AccesoOperandoRiscV, EtiquetasRiscV, RegistroRiscV)
        +soporta(String) boolean
        +traducir(Cuadrupla, EmisorRiscV)
    }
    class TraduccionESRiscV {
        -RegistroRiscV registros
        +TraduccionESRiscV(AccesoOperandoRiscV, EtiquetasRiscV, RegistroRiscV)
        +soporta(String) boolean
        +traducir(Cuadrupla, EmisorRiscV)
    }
    class TraduccionMemoriaRiscV {
        -RegistroRiscV registros
        +TraduccionMemoriaRiscV(AccesoOperandoRiscV, EtiquetasRiscV, RegistroRiscV)
        +soporta(String) boolean
        +traducir(Cuadrupla, EmisorRiscV)
    }
    class TraduccionRiscV {
        #AccesoOperandoRiscV acceso
        #EtiquetasRiscV etiquetas
        #TraduccionRiscV(AccesoOperandoRiscV, EtiquetasRiscV)
        +soporta(String) boolean
        +traducir(Cuadrupla, EmisorRiscV)
    }
    class AccesoOperandoRiscV {
        -PlanificadorSlotsRiscV slots
        -NombreOperandoRiscV nombres
        -RegistroRiscV registros
        -TablaLiteralesRiscV literales
        +AccesoOperandoRiscV(PlanificadorSlotsRiscV, NombreOperandoRiscV, RegistroRiscV, TablaLiteralesRiscV)
        +cargar(Operando, String, EmisorRiscV)
        +guardar(Operando, String, EmisorRiscV)
        +cargarSlot(String, String, EmisorRiscV)
        +guardarSlot(String, String, EmisorRiscV)
        +cargarLiteral(String, String, EmisorRiscV)
    }
    class EtiquetasRiscV {
        -Set~String~ binarios
        -NombreOperandoRiscV nombres
        -Set~String~ definidas
        +EtiquetasRiscV(NombreOperandoRiscV)
        +recolectar(List~Cuadrupla~)
        +destino(Operando) String
        +objetivoPendiente(Cuadrupla) String
        +esBinario(String) boolean
    }
    class NombreOperandoRiscV {
        +nombre(Operando) String
        +normalizar(String) String
    }
    class PlanificadorSlotsRiscV {
        -RecolectorTemporalesRiscV recolector
        -NombreOperandoRiscV nombres
        -SimboloRiscV nombreSimbolo
        -Map~String，String~ slots
        +PlanificadorSlotsRiscV(RecolectorTemporalesRiscV, NombreOperandoRiscV)
        +planificar(List~Cuadrupla~)
        +asegurar(String) String
        +slot(String) String
        +entradas() Iterable~Map.Entry~String，String~~
    }
    class RecolectorTemporalesRiscV {
        +recolectar(List~Cuadrupla~) List~String~
    }
    class TablaLiteralesRiscV {
        -Map~String，String~ etiquetas
        -int dblCounter
        +TablaLiteralesRiscV()
        +recolectar(List~Cuadrupla~)
        +etiqueta(String) String
        +emitir(EmisorRiscV)
    }
    class RegistroRiscV {
        +stack() String
        +heap() String
        +p() String
        +h() String
        +r() String
        +a0Ret() String
        +enteroTemp() String
        +enteroTemp2() String
        +enteroTemp3() String
        +direccionTemp() String
        +direccionTemp2() String
        +dobleTemp() String
        +dobleTemp2() String
        +dobleCmp() String
    }
    class RuntimeEntradaRiscV {
        -RegistroRiscV registros
        +RuntimeEntradaRiscV(RegistroRiscV)
        +emitirDatos(EmisorRiscV)
        +emitir(EmisorRiscV)
    }
    class RuntimeSalidaRiscV {
        +emitir(EmisorRiscV)
    }
    class SimboloRiscV {
        -Pattern TEMP$
        -Pattern SC$
        -Set~String~ REGISTRO_RISCV$
        +nombreSimbolo(String) String
    }
    EjecutorRars --> PreparadorAsmRiscV
    EjecutorRars --> PreparadorEntradaRiscV
    EjecutorRars ..> EstadoEjecucionRiscV
    EjecutorRars ..> ResultadoEjecucionRiscV
    PreparadorTextoRiscV <|-- PreparadorAsmRiscV
    PreparadorTextoRiscV <|-- PreparadorEntradaRiscV
    ResultadoEjecucionRiscV --> EstadoEjecucionRiscV
    GeneradorRiscV --> AccesoOperandoRiscV
    GeneradorRiscV --> EmisorRiscV
    GeneradorRiscV --> EtiquetasRiscV
    GeneradorRiscV --> NombreOperandoRiscV
    GeneradorRiscV --> PlanificadorSlotsRiscV
    GeneradorRiscV --> RegistroRiscV
    GeneradorRiscV --> RuntimeEntradaRiscV
    GeneradorRiscV --> RuntimeSalidaRiscV
    GeneradorRiscV --> TablaLiteralesRiscV
    GeneradorRiscV --> TraduccionRiscV
    GeneradorRiscV ..> RecolectorTemporalesRiscV
    GeneradorRiscV ..> TraduccionAritmeticaRiscV
    GeneradorRiscV ..> TraduccionControlRiscV
    GeneradorRiscV ..> TraduccionESRiscV
    GeneradorRiscV ..> TraduccionMemoriaRiscV
    TraduccionRiscV <|-- TraduccionAritmeticaRiscV
    TraduccionAritmeticaRiscV --> RegistroRiscV
    TraduccionAritmeticaRiscV ..> AccesoOperandoRiscV
    TraduccionAritmeticaRiscV ..> EmisorRiscV
    TraduccionAritmeticaRiscV ..> EtiquetasRiscV
    TraduccionRiscV <|-- TraduccionControlRiscV
    TraduccionControlRiscV --> RegistroRiscV
    TraduccionControlRiscV ..> AccesoOperandoRiscV
    TraduccionControlRiscV ..> EmisorRiscV
    TraduccionControlRiscV ..> EtiquetasRiscV
    TraduccionRiscV <|-- TraduccionESRiscV
    TraduccionESRiscV --> RegistroRiscV
    TraduccionESRiscV ..> AccesoOperandoRiscV
    TraduccionESRiscV ..> EmisorRiscV
    TraduccionESRiscV ..> EtiquetasRiscV
    TraduccionRiscV <|-- TraduccionMemoriaRiscV
    TraduccionMemoriaRiscV --> RegistroRiscV
    TraduccionMemoriaRiscV ..> AccesoOperandoRiscV
    TraduccionMemoriaRiscV ..> EmisorRiscV
    TraduccionMemoriaRiscV ..> EtiquetasRiscV
    TraduccionRiscV --> AccesoOperandoRiscV
    TraduccionRiscV --> EtiquetasRiscV
    TraduccionRiscV ..> EmisorRiscV
    AccesoOperandoRiscV --> NombreOperandoRiscV
    AccesoOperandoRiscV --> PlanificadorSlotsRiscV
    AccesoOperandoRiscV --> RegistroRiscV
    AccesoOperandoRiscV --> TablaLiteralesRiscV
    AccesoOperandoRiscV ..> EmisorRiscV
    EtiquetasRiscV --> NombreOperandoRiscV
    PlanificadorSlotsRiscV --> NombreOperandoRiscV
    PlanificadorSlotsRiscV --> RecolectorTemporalesRiscV
    PlanificadorSlotsRiscV --> SimboloRiscV
    TablaLiteralesRiscV ..> EmisorRiscV
    RuntimeEntradaRiscV --> RegistroRiscV
    RuntimeEntradaRiscV ..> EmisorRiscV
    RuntimeSalidaRiscV ..> EmisorRiscV
```

## 9. IDE: ventana, paneles y diálogos

Paquetes: `ui`, `ui.panels`, `ui.dialogs` (21 tipos).

```mermaid
classDiagram
    direction LR
    class AboutDialog {
        +AboutDialog(Component)
    }
    class NewFileDialog {
        +showDialog(Component, String)$ String
    }
    class PreferencesDialog {
        -JRadioButton lightTheme
        -JRadioButton darkTheme
        -JComboBox~String~ fontFamily
        -JSpinner fontSize
        -boolean accepted
        -boolean dark
        +PreferencesDialog(Component, boolean, String, int)
    }
    class MainFrame {
        -ThemeManager themeManager
        -ProjectExplorerPanel explorer
        -EditorTabsPanel editorTabs
        -OutputPanel outputPanel
        -StatusBar statusBar
        -ServicioCompilacion servicioCompilacion
        -Font editorFont
        -JButton themeButton
        -Path workspaceRoot
        +MainFrame()
    }
    class CodeViewerPanel {
        -RSyntaxTextArea textArea
        -RTextScrollPane scrollPane
        -String defaultFileName
        -String primaryLabel
        -JPanel actions
        -JButton secondaryButton
        -Runnable onPrimaryAction
        -Consumer~String~ onStatus
        +CodeViewerPanel(String, String, String, String, boolean)
        +applyTheme(boolean)
        +applyFont(Font)
    }
    class EditorPanel {
        -Color MUTED$
        -RSyntaxTextArea textArea
        -RTextScrollPane scrollPane
        -JLabel nameLabel
        -JLabel directoryLabel
        -JLabel languageLabel
        -Path file
        -boolean dark
        -boolean dirty
        -boolean loading
        -Runnable onDirtyChanged
        -BiConsumer~Integer，Integer~ onCaretChanged
        +EditorPanel(Path, String, boolean, BiConsumer~Integer，Integer~)
        +defaultEditorFont()$ Font
        +reportCaret()
        +markSaved()
        +applyTheme(boolean)
        +applyFont(Font)
        +goTo(int, int)
    }
    class EditorTabsPanel {
        -Color ACCENT$
        -JTabbedPane tabs
        -Map~Path，EditorPanel~ editors
        -Map~EditorPanel，TabHeader~ headers
        -WelcomePanel welcome
        -BiConsumer~Integer，Integer~ caretConsumer
        -boolean dark
        -Font editorFont
        -Consumer~EditorPanel~ onActiveEditorChanged
        +EditorTabsPanel(boolean, BiConsumer~Integer，Integer~, Runnable, Runnable, Runnable)
        +openFile(Path) boolean
        +saveCurrent() boolean
        +saveCurrentAs() boolean
        +closeCurrent() boolean
        +closeFile(Path) boolean
        +renameOpenFile(Path, Path)
        +canCloseAll() boolean
        +hasOpenEditors() boolean
        +applyTheme(boolean)
        +applyFont(Font)
    }
    class TabHeader {
        -JPanel panel
        -JLabel nameLabel
        -JLabel dirtyLabel
        -JButton closeButton
    }
    class LogPanel {
        -DateTimeFormatter TIME$
        -Color SUCCESS$
        -Color WARNING$
        -Color ERROR$
        -Color MUTED$
        -Color ENTRADA$
        -int MAXIMO$
        -JTextPane textPane
        -StyledDocument document
        -JTextField entrada
        -JButton detener
        -volatile Process proceso
        +LogPanel()
        +ejecutar(List~String~)
        +detener()
        +info(String)
        +success(String)
        +warning(String)
        +error(String)
        +clear()
        +applyTheme(boolean)
        +applyFont(Font)
    }
    class OutputPanel {
        -JTabbedPane tabs
        -ProblemsPanel problems
        -LogPanel log
        -SymbolsPanel symbols
        -TiposPanel tipos
        -QuadruplesPanel quadruples
        -CodeViewerPanel cViewer
        -CodeViewerPanel riscvViewer
        +OutputPanel(boolean, BiConsumer~Integer，Integer~)
        +selectTab(int)
        +applyTheme(boolean)
        +applyFont(Font)
    }
    class ProblemsPanel {
        -Color MUTED$
        -Color LEXICAL$
        -Color SYNTACTIC$
        -Color SEMANTIC$
        -Color WARNING$
        -DefaultTableModel model
        -JTable table
        -TableRowSorter~DefaultTableModel~ sorter
        -JTextField searchField
        -JComboBox~String~ typeFilter
        -JLabel countLabel
        -BiConsumer~Integer，Integer~ onNavigate
        +ProblemsPanel(BiConsumer~Integer，Integer~)
        +addDemoProblems()
        +clear()
    }
    class Problem {
        <<record>>
        +String type
        +String file
        +String description
        +int line
        +int column
    }
    class TypeRenderer
    class ProjectExplorerPanel {
        -Object PLACEHOLDER$
        -JTree tree
        -DefaultMutableTreeNode rootNode
        -Path rootPath
        -Consumer~Path~ onOpenFile
        -Consumer~Path~ onNewFile
        -Consumer~Path~ onNewFolder
        -Consumer~Path~ onRename
        -Consumer~Path~ onDelete
        -Consumer~Path~ onDownload
        -Consumer~String~ onStatus
        -Runnable onRefresh
        +ProjectExplorerPanel()
        +clear()
        +refreshDirectory(Path)
    }
    class ExplorerRenderer
    class QuadruplesPanel {
        +QuadruplesPanel()
        +addDemoQuadruples()
    }
    class StatusBar {
        -JLabel messageLabel
        -JLabel languageLabel
        -JLabel caretLabel
        -JLabel encodingLabel
        -JLabel themeLabel
        +StatusBar()
    }
    class SymbolsPanel {
        +SymbolsPanel()
        +addDemoSymbols()
    }
    class TablePanel {
        -Color MUTED$
        -DefaultTableModel model
        -JTable table
        -TableRowSorter~DefaultTableModel~ sorter
        -JTextField searchField
        -JLabel countLabel
        +TablePanel(String[], boolean)
        +addRow(Object[])
        +clear()
    }
    class TiposPanel {
        +TiposPanel()
    }
    class WelcomePanel {
        -Color ACCENT$
        +WelcomePanel(Runnable, Runnable, Runnable)
        #paintComponent(Graphics)
    }
    class ServicioCompilacion
    class ThemeManager
    MainFrame --> EditorTabsPanel
    MainFrame --> OutputPanel
    MainFrame --> ProjectExplorerPanel
    MainFrame --> ServicioCompilacion
    MainFrame --> StatusBar
    MainFrame --> ThemeManager
    MainFrame ..> AboutDialog
    MainFrame ..> EditorPanel
    MainFrame ..> NewFileDialog
    MainFrame ..> PreferencesDialog
    MainFrame ..> ProblemsPanel
    CodeViewerPanel ..> EditorPanel
    EditorTabsPanel --> EditorPanel
    EditorTabsPanel --> TabHeader
    EditorTabsPanel --> WelcomePanel
    EditorTabsPanel *-- TabHeader
    TabHeader ..> EditorPanel
    OutputPanel --> CodeViewerPanel
    OutputPanel --> LogPanel
    OutputPanel --> ProblemsPanel
    OutputPanel --> QuadruplesPanel
    OutputPanel --> SymbolsPanel
    OutputPanel --> TiposPanel
    ProblemsPanel ..> TypeRenderer
    ProblemsPanel *-- Problem
    TypeRenderer *-- TypeRenderer
    ProjectExplorerPanel *-- ExplorerRenderer
    TablePanel <|-- QuadruplesPanel
    TablePanel <|-- SymbolsPanel
    TablePanel <|-- TiposPanel
```

## 10. IDE: resaltado, tema y utilidades

Paquetes: `ui.highlight`, `ui.theme`, `ui.util`, `ui.workspace` (14 tipos).

```mermaid
classDiagram
    direction LR
    class AbstractLanguageTokenMaker {
        -int offsetShift
        #supportsTypeNames() boolean
        #classify(String) int
        #supportsBlockComments() boolean
        #supportsAnnotations() boolean
        #supportsSectionMarkers() boolean
        #supportsHashComments() boolean
    }
    class CTokenMaker {
        -Set~String~ KEYWORDS$
        -Set~String~ DATA_TYPES$
        -Set~String~ LITERALS$
        -Set~String~ FUNCTIONS$
        #supportsTypeNames() boolean
    }
    class LanguageTokenMakerFactory {
        +String STYLE_Y$
        +String STYLE_ZETARIANO$
        +String STYLE_PIG_LATIN$
        +String STYLE_C$
        +String STYLE_RISCV$
        -Set~String~ KEYS$
        +install()$
        +keySet() Set~String~
        +styleFor(Path)$ String
        +displayName(Path)$ String
        +extension(Path)$ String
    }
    class PigLatinTokenMaker {
        -Set~String~ KEYWORDS$
        -Set~String~ DATA_TYPES$
        -Set~String~ LITERALS$
        -Set~String~ FUNCTIONS$
        #supportsSectionMarkers() boolean
    }
    class RiscVTokenMaker {
        -Set~String~ KEYWORDS$
        -Set~String~ DATA_TYPES$
        -Set~String~ LITERALS$
        -Set~String~ FUNCTIONS$
        #supportsTypeNames() boolean
        #supportsHashComments() boolean
    }
    class YLanguageTokenMaker {
        -Set~String~ KEYWORDS$
        -Set~String~ DATA_TYPES$
        -Set~String~ LITERALS$
        -Set~String~ FUNCTIONS$
        #supportsSectionMarkers() boolean
    }
    class ZetarianoTokenMaker {
        -Set~String~ KEYWORDS$
        -Set~String~ DATA_TYPES$
        -Set~String~ LITERALS$
        -Set~String~ FUNCTIONS$
        #supportsAnnotations() boolean
    }
    class ThemeManager {
        -String LIGHT_EDITOR_THEME$
        -String DARK_EDITOR_THEME$
        -boolean dark
        +ThemeManager(boolean)
        +toggle(Window)
        +install(boolean)$
        +styleEditor(RSyntaxTextArea, boolean)$
        +lineHighlight(boolean)$ Color
    }
    class Icons {
        -Color FOLDER$
        -Color FOLDER_DARK$
        -Color DOCUMENT$
        -Color ACCENT$
        -Color DANGER$
        -Color SUCCESS$
        -Color WARNING$
        -Color MUTED$
        +app(int)$ Icon
        +file(String)$ Icon
        +file(String, int)$ Icon
        +folder()$ Icon
        +folder(int)$ Icon
        +newFile()$ Icon
        +newFolder()$ Icon
        +save()$ Icon
        +compile()$ Icon
        +run()$ Icon
        +sun()$ Icon
        +moon()$ Icon
        +gear()$ Icon
        +refresh()$ Icon
        +close()$ Icon
        +search()$ Icon
        +trash()$ Icon
        +copy()$ Icon
        +download()$ Icon
        +info()$ Icon
        +warning()$ Icon
        +error()$ Icon
        +success()$ Icon
        +chevronDown()$ Icon
        +chevronRight()$ Icon
        +code()$ Icon
        +table()$ Icon
        +terminal()$ Icon
        +list()$ Icon
    }
    class Kind {
        <<enumeration>>
        APP
        FILE
        FOLDER
        NEW_FILE
        NEW_FOLDER
        SAVE
        COMPILE
        RUN
        SUN
        MOON
        GEAR
        REFRESH
        CLOSE
        SEARCH
        TRASH
        COPY
        DOWNLOAD
        INFO
        WARNING
        ERROR
        SUCCESS
        CHEVRON_DOWN
        CHEVRON_RIGHT
        CODE
        TABLE
        TERMINAL
        LIST
    }
    class ShapeIcon {
        -Kind kind
        -int size
        -Color color
        +paintIcon(Component, Graphics, int, int)
    }
    class ServicioC {
        -Path DIRECTORIO$
        -Path FUENTE$
        -Path EJECUTABLE$
        +compilar(String)$ Resultado
    }
    class Resultado {
        <<record>>
        +boolean exito
        +String mensaje
        +String salida
        +Path ejecutable
    }
    class WorkspaceManager {
        -String INVALID_NAME$
        +chooseFolder(Component)$ Path
        +chooseFile(Component)$ Path
        +chooseSaveFile(Component, String)$ Path
        +read(Path)$ String
        +write(Path, String)$
        +createFile(Path, String, String)$ Path
        +createDirectory(Path, String)$ Path
        +rename(Path, String)$ Path
        +delete(Path)$
        +download(Path, Component)$ boolean
        +copyText(String)$
        +sanitizeName(String)$ String
    }
    AbstractLanguageTokenMaker <|-- CTokenMaker
    LanguageTokenMakerFactory ..> CTokenMaker
    LanguageTokenMakerFactory ..> PigLatinTokenMaker
    LanguageTokenMakerFactory ..> RiscVTokenMaker
    LanguageTokenMakerFactory ..> YLanguageTokenMaker
    LanguageTokenMakerFactory ..> ZetarianoTokenMaker
    AbstractLanguageTokenMaker <|-- PigLatinTokenMaker
    AbstractLanguageTokenMaker <|-- RiscVTokenMaker
    AbstractLanguageTokenMaker <|-- YLanguageTokenMaker
    AbstractLanguageTokenMaker <|-- ZetarianoTokenMaker
    Icons ..> ShapeIcon
    Icons *-- Kind
    ShapeIcon *-- ShapeIcon
    ShapeIcon --> Kind
    ServicioC *-- Resultado
```

## Índice de clases por paquete

| Paquete | Clases |
| --- | --- |
| `(raiz)` | C3dResistanceApplication |
| `ast` | Nodo, Tipo |
| `ast.builders` | PiglatinAstBuilder, YAstBuilder, ZetarianoAstBuilder |
| `ast.declaracion` | Atributo, Clase, ConstructorDecl, Estructura, Funcion, Metodo, Parametro |
| `ast.expresion` | Acceso, ArregloLiteral, Binaria, Destino, IncrementoPostfijo, Literal, LiteralEstructura, NuevoArreglo, NuevoObjeto, SufijoAcceso, Ternario, TipoSufijo, Unaria |
| `ast.programa` | Bloque, Programa |
| `ast.sentencia` | Asignacion, Caso, Continuar, DeclaracionArreglo, DeclaracionVariable, Decremento, HacerMientras, Importacion, Imprimir, Incremento, Leer, Llamada, Mientras, Paquete, Para, RamaSi, Retorno, Romper, Seleccion, Si |
| `c3d` | ContextoC3D, Cuadrupla, NormalizadorC3D, NormalizadorCadenas, Operando, ResultadoC3D, TipoOperando |
| `compilador` | ProgramaImportado, ResultadoCompilacion, ServicioCompilacion |
| `errores` | ErrorCompilacion, ErrorSintaxisListener, GestorErrores, TipoError |
| `generador` | GeneradorC |
| `riscv.ejecucion` | EjecutorRars, EstadoEjecucionRiscV, PreparadorAsmRiscV, PreparadorEntradaRiscV, PreparadorTextoRiscV, ResultadoEjecucionRiscV |
| `riscv.generacion` | EmisorRiscV, GeneradorRiscV, RegistroRiscV, SimboloRiscV |
| `riscv.generacion.instrucciones` | TraduccionAritmeticaRiscV, TraduccionControlRiscV, TraduccionESRiscV, TraduccionMemoriaRiscV, TraduccionRiscV |
| `riscv.generacion.operandos` | AccesoOperandoRiscV, EtiquetasRiscV, NombreOperandoRiscV, PlanificadorSlotsRiscV, RecolectorTemporalesRiscV, TablaLiteralesRiscV |
| `riscv.generacion.runtime` | RuntimeEntradaRiscV, RuntimeSalidaRiscV |
| `semantico` | Ambito, AnalizadorFlujo, CategoriaSimbolo, ContextoSemantico, ErrorSemantico, FirmaFuncion, InfoClase, InfoEstructura, NodoPila_semantico, Pila_semantico, RegistroSimbolo, ResultadoFlujo, Simbolo, TablaSimbolos, TablaTipos, TipoFlujo, TipoSemantico |
| `semantico.helpers` | CompatibilidadTipos |
| `semantico.pila` | NodoPila, Pila |
| `ui` | MainFrame |
| `ui.dialogs` | AboutDialog, NewFileDialog, PreferencesDialog |
| `ui.highlight` | AbstractLanguageTokenMaker, CTokenMaker, LanguageTokenMakerFactory, PigLatinTokenMaker, RiscVTokenMaker, YLanguageTokenMaker, ZetarianoTokenMaker |
| `ui.panels` | CodeViewerPanel, EditorPanel, EditorTabsPanel, ExplorerRenderer, LogPanel, OutputPanel, Problem, ProblemsPanel, ProjectExplorerPanel, QuadruplesPanel, StatusBar, SymbolsPanel, TabHeader, TablePanel, TiposPanel, TypeRenderer, WelcomePanel |
| `ui.theme` | ThemeManager |
| `ui.util` | Icons, Kind, Resultado, ServicioC, ShapeIcon |
| `ui.workspace` | WorkspaceManager |
