# Manual técnico - c3d_Resistance

## 1. Información general

`c3d_Resistance` es un compilador e IDE de escritorio para tres lenguajes de alto nivel: Y?, Zetariano y Pig Latin. El sistema integra los requerimientos de los proyectos 1 y 2 del curso Organización de Lenguajes y Compiladores 2.

El compilador valida el código fuente, construye una representación intermedia basada en cuartetas (C3D) y genera como salida código C y ensamblador RISC-V. El IDE permite editar, compilar y administrar los archivos del proyecto.

## 2. Objetivos

- Validar léxica, sintáctica y semánticamente los tres lenguajes.
- Generar cuartetas como representación intermedia.
- Producir código C funcional a partir de las cuartetas.
- Producir ensamblador RISC-V funcional a partir de las cuartetas.
- Aplicar conceptos de stack y heap.
- Ofrecer un IDE amigable con resaltado en tiempo real y gestión de archivos.

## 3. Requisitos y dependencias

| Elemento | Versión | Uso |
| --- | --- | --- |
| JDK | 21+ | Compilación y ejecución |
| Maven | 3.9+ | Construcción |
| ANTLR4 Runtime | 4.13.2 | Ejecución de lexers y parsers |
| ANTLR4 Maven Plugin | 4.13.2 | Generación de código a partir de gramáticas |
| FlatLaf | 3.5.4 | Apariencia moderna de Swing |
| JUnit Jupiter | 5.11.4 | Pruebas unitarias |

Dependencias del JDK usadas sin librerías externas:

- Swing (`JFrame`, `JTree`, `JTabbedPane`, `JTextPane`, `StyledDocument`).
- `ProcessBuilder` para invocar compiladores externos.
- `StringBuilder` para la emisión de C3D, C y RISC-V.

Herramientas externas opcionales para validar la salida:

- GCC para compilar el código C generado.
- Toolchain RISC-V y QEMU o Spike para ejecutar el ensamblador generado.

## 4. Arquitectura

### 4.1 Capas

| Capa | Responsabilidad |
| --- | --- |
| Presentación | Ventana principal, editor, árbol de archivos y consola de errores |
| Servicios | Orquestación de compilación y gestión de workspace |
| Compilador | Lexer, parser, análisis semántico y generación de cuartetas |
| Backends | Traducción de cuartetas a C y a RISC-V |
| Soporte | Tabla de símbolos, tipos, manejo de errores y utilidades |

### 4.2 Diagrama de clases

```mermaid
classDiagram
    class C3dResistanceApplication {
        +main(String[] args)
    }
    class MainFrame {
        +openFile(Path)
        +saveFile()
        +compile()
    }
    class EditorPanel {
        +setContent(String)
        +getContent()
        +highlight()
    }
    class FileTreePanel {
        +refresh()
        +openSelected()
    }
    class ConsolePanel {
        +showErrors(List)
        +showOutput(String)
    }
    class WorkspaceManager {
        +open(Path)
        +save(Path, String)
        +download(Path)
    }
    class CompilerService {
        +compile(String source, Language lang) CompilationResult
    }
    class LanguageProvider {
        <<interface>>
        +createLexer()
        +createParser()
        +createSemanticAnalyzer()
    }
    class SemanticAnalyzer {
        +analyze()
    }
    class SymbolTable {
        +declare(Symbol)
        +resolve(String)
        +enterScope()
        +exitScope()
    }
    class Symbol {
        +name
        +type
        +scope
        +memory
    }
    class Quadruple {
        +operator
        +arg1
        +arg2
        +result
    }
    class IntermediateCodeGenerator {
        +generate()
    }
    class CCodeGenerator {
        +generate(List~Quadruple~) String
    }
    class RiscVCodeGenerator {
        +generate(List~Quadruple~) String
    }
    class SyntaxHighlighter {
        +apply(StyledDocument, String)
    }
    class ErrorReporter {
        +add(LexicalError)
        +add(SyntaxError)
        +add(SemanticError)
    }

    MainFrame --> EditorPanel
    MainFrame --> FileTreePanel
    MainFrame --> ConsolePanel
    MainFrame --> CompilerService
    MainFrame --> WorkspaceManager
    EditorPanel --> SyntaxHighlighter
    CompilerService --> LanguageProvider
    CompilerService --> SemanticAnalyzer
    CompilerService --> IntermediateCodeGenerator
    CompilerService --> CCodeGenerator
    CompilerService --> RiscVCodeGenerator
    CompilerService --> ErrorReporter
    SemanticAnalyzer --> SymbolTable
    SymbolTable --> Symbol
    IntermediateCodeGenerator --> Quadruple
```

### 4.3 Estructura de paquetes prevista

```text
cunoc.compi2.c3d_resistance
├── app
├── ui
├── compiler
│   ├── common
│   ├── y
│   ├── zetariano
│   └── piglatino
├── ir
├── backend
│   ├── c
│   └── riscv
├── workspace
└── highlighting
```

Las gramáticas se ubican en:

```text
src/main/antlr4/cunoc/compi2/lenguajes/
├── y/
├── zetariano/
└── piglatino/
```

## 5. Pipeline de compilación

### 5.1 Análisis léxico

Se implementa con un lexer generado por ANTLR4. Produce tokens con línea y columna. Los errores léxicos se registran sin detener el análisis y se reportan al IDE.

### 5.2 Análisis sintáctico

Se implementa con un parser generado por ANTLR4. Utiliza un listener o visitor para recorrer el árbol y construir la representación semántica. Los errores sintácticos se recuperan con las estrategias de ANTLR y se reportan con ubicación.

### 5.3 Análisis semántico

Verifica:

- Declaración y uso de variables.
- Ámbitos y visibilidad.
- Compatibilidad y promoción de tipos.
- Llamadas a funciones y métodos, cantidad y tipos de argumentos.
- Acceso a arreglos y estructuras.
- Retornos de funciones.
- Reglas específicas de POO en Zetariano: acceso, herencia, sobreescritura y `this`.

### 5.4 Representación intermedia

Se generan cuartetas con el formato `(operador, arg1, arg2, resultado)`. Los temporales se nombran `t0`, `t1`, ... y las etiquetas `L0`, `L1`, ...

### 5.5 Backends

- Backend C: traduce las cuartetas a código C compilable.
- Backend RISC-V: traduce las cuartetas a ensamblador RISC-V con convención de llamadas.

## 6. Integración ANTLR4

El plugin `antlr4-maven-plugin` procesa las gramáticas durante `generate-sources` y genera lexer, parser, listeners y visitors.

Configuración aplicada:

- `visitor=true`
- `listener=true`
- `treatWarningsAsErrors=true`

Flujo:

```text
.g4 -> generate-sources -> clases generadas -> compilación Java -> parser en ejecución
```

Cada lenguaje cuenta con su propia gramática y su propio paquete de análisis.

## 7. Especificación de lenguajes

### 7.1 Y?

Lenguaje sensible a mayúsculas, inspirado en Python. Solo permite definir estructuras y funciones; no admite variables globales.

Tipos primitivos: `entero`, `flotante`, `caracter`, `cadena`, `bool`.

Estructuras:

```text
estructura Persona:
    entero edad
    cadena nombre
    flotante promedio
    caracter letra
    entero miArray[10]
    MiEstructura miEstructura
```

Funciones:

```text
definir funcionSinRetorno(entero miEntero):
    miEntero = 90 * 10

definir funcionConRetorno(entero miEntero) -> entero:
    retornar 160
```

Paso de parámetros:

- Tipos primitivos por valor.
- Arreglos por referencia con sintaxis `[] entero miArray`.
- Estructuras por referencia con sintaxis `{} MiEstructura miEstructura`.
- Arreglos aplanados en bajo nivel.

Control:

- `si (condicion) entonces ... sino (condicion) entonces ... contrario ...`
- `elegir (opcion) { caso 1: ... romper caso 2: ... romper siempre: ... romper }`
- `para(entero i = 0; i < 10; i++):`
- `mientras(condicion) hacer`
- `hacer: ... mientras(condicion)`
- `continuar` y `romper`

Funciones especiales: `imprimir`, `leer`.

### 7.2 Zetariano

Lenguaje orientado a objetos inspirado en Java. El archivo debe llamarse igual que la clase principal y tener extensión `.z`.

Tipos: `int`, `double`, `char`, `boolean`, `String`, arreglos y objetos.

Clases y objetos:

```java
public class Persona {
    String nombre;
    int edad;

    public Persona(String nombreParametro, int edadParametro) {
        nombre = nombreParametro;
        edad = edadParametro;
    }

    public Persona() {
        nombre = "Sin nombre";
        edad = 0;
    }

    public void saludar() {
        println("Hola");
    }
}
```

Los objetos viven en el heap. El proyecto 1 no contempla encapsulamiento, herencia ni polimorfismo.

Proyecto 2:

- Encapsulamiento con `public`, `private`, `protected` y default.
- Herencia con `extends`.
- Polimorfismo con `@Override` obligatorio.
- Uso de `this`.

Control:

- `if`, `else if`, `else`.
- `switch`, `case`, `default`, `break`.
- `for`, `while`, `do-while`, `continue`, `break`, `return`.

Funciones especiales: `print`, `println`, `readln`.

### 7.3 Pig Latin

Lenguaje sensible a mayúsculas con secciones delimitadas por `##`.

Secciones:

- Importaciones: `import carpeta.Objeto1.z`, `import carpeta.Funciones.y`.
- Variables globales: variables, arreglos y estructuras globales.
- Función principal obligatoria.

Tipos: `numerus`, `decimalis`, `littera`, `textum`, `verum`, `falsus`.

Declaraciones:

```text
esto edad : numerus 20;
esto cifrado : falsus;
esto nombre : textum "Estudiante X";
series mis_enteros[2] : numerus {1, 1};
```

Objetos:

```text
esto miObjeto : novus Persona(12, "Profesor") : Persona;
esto otroObjeto : null : Persona;
```

Control:

- `si (condicion) { } aliter { } finis;`
- `dum (condicion) { } finis;`
- `facere { } dum (condicion);`
- `per (esto i : numerus 0; i < 10; i++) { }`
- `perge` y `interrumpe`.

Entrada y salida:

- `<<` lee texto.
- `>>` imprime una o varias expresiones.

Las estructuras y funciones externas deben provenir de archivos `.y` o `.z`.

## 8. Palabras reservadas y símbolos

### 8.1 Y?

| Categoría | Elementos |
| --- | --- |
| Tipos | `entero`, `flotante`, `caracter`, `cadena`, `bool` |
| Valores | `verdadero`, `falso` |
| Declaración | `estructura`, `definir`, `retornar` |
| Control | `si`, `entonces`, `sino`, `contrario`, `elegir`, `caso`, `siempre`, `romper`, `continuar`, `para`, `mientras`, `hacer` |
| Especiales | `imprimir`, `leer` |
| Secciones | `%estructuras`, `%funciones` |
| Símbolos | `+ - * / == != < > && \|\| ! ++ -- = [ ] { } : , ( )` |

### 8.2 Zetariano

| Categoría | Elementos |
| --- | --- |
| Tipos | `int`, `double`, `char`, `boolean`, `String`, `void` |
| POO | `class`, `extends`, `new`, `this`, `null`, `@Override` |
| Acceso | `public`, `private`, `protected` |
| Control | `if`, `else`, `switch`, `case`, `default`, `break`, `continue`, `return`, `for`, `while`, `do` |
| Valores | `true`, `false` |
| Especiales | `print`, `println`, `readln` |
| Símbolos | `+ - * / % == != < > <= >= && \|\| ! = ++ -- { } [ ] ( ) ; , . ? :` |

### 8.3 Pig Latin

| Categoría | Elementos |
| --- | --- |
| Tipos | `numerus`, `decimalis`, `littera`, `textum`, `verum`, `falsus` |
| Declaración | `esto`, `series`, `novus` |
| Control | `si`, `aliter`, `finis`, `dum`, `facere`, `per`, `perge`, `interrumpe` |
| Valores | `null` |
| Secciones | `##`, `IMPORTACIONES>`, `VARIABILES>`, `MAIOR>` |
| Símbolos | `<< >> = + - * / == != < > <= >= && \|\| ! { } [ ] ( ) ; , : .` |

## 9. Tabla de compatibilidad de tipos

### 9.1 Equivalencia entre lenguajes

| Concepto | Y? | Zetariano | Pig Latin | C |
| --- | --- | --- | --- | --- |
| Entero | `entero` | `int` | `numerus` | `int` |
| Decimal | `flotante` | `double` | `decimalis` | `double` |
| Carácter | `caracter` | `char` | `littera` | `char` |
| Cadena | `cadena` | `String` | `textum` | `char*` |
| Booleano | `bool` | `boolean` | `verum` / `falsus` | `int` |
| Arreglo | `tipo nombre[n]` | `tipo[] nombre` | `series nombre[n] : tipo` | `tipo nombre[n]` |
| Objeto | No aplica | `Clase objeto` | `esto obj : Clase` | `struct Clase*` |

### 9.2 Reglas de promoción

| Operación | Y? | Zetariano | Pig Latin |
| --- | --- | --- | --- |
| Entero + Entero | Entero | Entero | Entero |
| Entero + Decimal | Decimal | Decimal | Decimal |
| Entero / Entero | Entero | Entero | Entero |
| Decimal + Decimal | Decimal | Decimal | Decimal |
| Carácter + Entero | Entero | Entero | Entero |
| Cadena + Cadena | Cadena | Cadena | Cadena |
| Cadena + Entero/Decimal/Booleano | Cadena | Cadena | Cadena |
| Booleano + Booleano (lógico) | Booleano | Booleano | Booleano |
| Relacionales numéricos | Booleano | Booleano | Booleano |
| Igualdad entre cadenas | Booleano | Booleano | Booleano |

### 9.3 Reglas de asignación

- Se permite asignar un tipo de menor o igual precisión al destino.
- No se permite asignar decimal a entero sin conversión explícita.
- No se permite asignar cadena a tipos numéricos.
- Los booleanos solo participan en operaciones lógicas y relacionales.
- La concatenación de cadenas convierte el operando no cadena a su representación textual.

## 10. Representación intermedia

### 10.1 Estructura de una cuarteta

| Campo | Descripción |
| --- | --- |
| `operador` | Operación a ejecutar |
| `arg1` | Primer operando |
| `arg2` | Segundo operando |
| `resultado` | Temporal, variable o etiqueta destino |

Ejemplo:

```text
(+, a, b, t0)
(=, t0, -, x)
(if_false, x, -, L1)
(goto, -, -, L0)
(label, -, -, L1)
(print, x, -, -)
```

### 10.2 Operaciones previstas

| Grupo | Operadores |
| --- | --- |
| Aritméticas | `+`, `-`, `*`, `/`, `%` |
| Relacionales | `==`, `!=`, `<`, `>`, `<=`, `>=` |
| Lógicas | `&&`, `\|\|`, `!` |
| Asignación | `=` |
| Saltos | `goto`, `if_false`, `if_true`, `label` |
| Funciones | `param`, `call`, `return` |
| Arreglos | `array_get`, `array_set` |
| Estructuras | `field_get`, `field_set` |
| Objetos | `new`, `method_call`, `this` |
| Memoria | `alloc`, `free` |
| Entrada y salida | `print`, `read` |

## 11. C3D, stack y heap

- Los tipos primitivos y variables locales se almacenan en el stack.
- Los objetos y arreglos se almacenan en el heap.
- Los arreglos 1D son celdas contiguas; los N-D también, precedidos por `[dimensiones][strides]` (la variable apunta al primer dato).
- Las variables de tipo objeto o arreglo guardan una referencia en el stack.
- Las llamadas a función usan un marco de pila con parámetros, variables locales y dirección de retorno.
- La convención de llamadas se define en el backend RISC-V y se refleja en el código C.

## 12. Backend C

El generador recibe la lista de cuartetas y produce un archivo `.c` compilable.

Responsabilidades:

- Declarar variables y temporales.
- Traducir operaciones aritméticas y lógicas.
- Traducir etiquetas y saltos.
- Implementar impresión y lectura.
- Representar estructuras, arreglos y objetos.
- Gestionar memoria del heap con `malloc` y `free`.

## 13. Backend RISC-V

El generador traduce las cuartetas a ensamblador RISC-V de 64 bits.

Responsabilidades:

- Asignar registros y usar el stack para variables.
- Implementar la convención de llamadas.
- Traducir saltos y comparaciones.
- Gestionar acceso a memoria y heap.
- Emitir llamadas al sistema para entrada y salida.

## 14. IDE Swing

Componentes principales:

- Ventana principal con menú, barra de herramientas y paneles.
- Editor con pestañas por archivo.
- Árbol de carpetas y archivos del workspace.
- Consola de errores y salida.
- Panel de cuartetas y código generado.

Apariencia: FlatLaf con tema claro por defecto.

## 15. Resaltado de sintaxis

El resaltado se implementa con `JTextPane` y `StyledDocument`. Se definen estilos por categoría:

- Palabras reservadas.
- Tipos.
- Literales numéricos y de cadena.
- Comentarios.
- Operadores y símbolos.

El análisis se ejecuta en tiempo real sobre el texto del editor, sin librerías externas de coloreado.

## 16. Gestión del árbol de trabajo

`WorkspaceManager` centraliza las operaciones:

- Abrir carpeta raíz.
- Abrir y guardar archivos.
- Crear archivos y carpetas.
- Descargar archivos y carpetas.
- Refrescar el árbol tras cambios.

## 17. Manejo de errores

Se definen tres categorías:

| Categoría | Origen | Datos |
| --- | --- | --- |
| Léxico | Caracteres no reconocidos | Línea, columna, lexema |
| Sintáctico | Tokens inesperados | Línea, columna, token |
| Semántico | Reglas de tipos y ámbitos | Línea, columna, descripción |

Los errores se acumulan y se muestran en la consola del IDE sin detener el proceso completo cuando sea posible.

## 18. Pruebas

Estrategia:

- Pruebas unitarias de lexer y parser por lenguaje.
- Pruebas de análisis semántico con casos válidos e inválidos.
- Pruebas de generación de cuartetas.
- Pruebas de generación de C y RISC-V con archivos de referencia.
- Pruebas de integración del flujo completo.

Ejecución:

```bash
./mvnw test
```

## 19. Construcción

```bash
./mvnw clean generate-sources
./mvnw test
./mvnw compile
./mvnw package
./mvnw exec:java
```

Artefacto: `target/c3d_resistance-0.0.1-SNAPSHOT.jar`.

## 20. Convenciones de desarrollo

- Código fuente en UTF-8.
- Paquete base `cunoc.compi2.c3d_resistance`.
- Una gramática por lenguaje.
- Nombres de clases en PascalCase, métodos y variables en camelCase.
- Sin comentarios en el código salvo solicitud expresa.
- Sin commits automáticos.
