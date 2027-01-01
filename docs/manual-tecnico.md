# Manual técnico — c3d_Resistance

## 1. Descripción

`c3d_Resistance` es un compilador con IDE de escritorio para tres lenguajes: **Y?** (`.y`), **Zetariano** (`.z`) y **Pig Latin** (`.pig`). Analiza el código fuente, genera código de tres direcciones en forma de cuartetas y, a partir de ellas, produce **C** y ensamblador **RISC-V**.

Documentos relacionados:

- [Manual de usuario](manual-usuario.md)
- [Diagrama de clases](diagrama-clases.md)
- [Gramáticas completas](gramaticas.md)

## 2. Tecnologías utilizadas

| Tecnología | Versión | Uso |
| --- | --- | --- |
| Java (JDK) | 21 o superior | Lenguaje de implementación |
| Maven (incluido como `mvnw`) | 3.9+ | Construcción y empaquetado |
| ANTLR4 | 4.13.2 | Análisis léxico y sintáctico |
| Swing | del JDK | Interfaz gráfica |
| FlatLaf | 3.5.4 | Temas claro y oscuro |
| RSyntaxTextArea | 3.3.4 | Componente de editor. El coloreado de Y?, Zetariano, Pig Latin, C y RISC-V lo hacen lexers propios (`ui.highlight`) |
| RARS | 1.6 (`libs/rars.jar`) | Ensamblar y ejecutar el código RISC-V |
| GCC (externo) | cualquiera con C11 | Compilar y ejecutar el código C generado |
| JUnit Jupiter | 5.11.4 | Pruebas |

## 3. Construcción y ejecución

Desde la carpeta `c3d_resistance`:

```powershell
.\mvnw.cmd clean test                            # pruebas
.\mvnw.cmd clean process-classes exec:java       # ejecutar desde el código
.\mvnw.cmd clean package                         # generar el JAR
java -jar target\c3d_resistance-0.0.1-SNAPSHOT.jar
```

El JAR incluye todas las dependencias, también RARS (`maven-antrun-plugin` descomprime `libs/rars.jar` y `maven-shade-plugin` empaqueta). GCC no se incluye.

Las pruebas que compilan C necesitan `gcc` en el `PATH`.

## 4. Arquitectura

### 4.1 Paquetes

Paquete base: `cunoc.compi2.c3d_resistance`.

| Paquete | Responsabilidad |
| --- | --- |
| `ui`, `ui.panels`, `ui.dialogs` | Ventana principal, paneles y diálogos |
| `ui.highlight`, `ui.theme`, `ui.util`, `ui.workspace` | Coloreado, temas, iconos, llamada a GCC y manejo de archivos |
| `compilador` | `ServicioCompilacion`: dirige todo el proceso |
| `ast`, `ast.builders` | Árbol de sintaxis y visitors que lo construyen |
| `semantico` | Tabla de símbolos, tabla de tipos y análisis de flujo |
| `errores` | Errores léxicos, sintácticos y semánticos |
| `c3d` | Cuartetas y sus normalizadores |
| `generador` | Backend de C |
| `riscv.generacion`, `riscv.ejecucion` | Backend RISC-V y ejecución con RARS |

Las gramáticas están en `src/main/antlr4/cunoc/compi2/lenguajes/{y,zetariano,piglatin}`. El diagrama de clases está en [diagrama-clases.md](diagrama-clases.md).

### 4.2 Flujo de compilación

```mermaid
flowchart TD
    F["Archivo .y / .z / .pig"] --> P["Lexer y parser ANTLR4"]
    P --> A["AstBuilder: construye el AST"]
    A --> I["Resuelve imports y paquetes"]
    I --> S["Nodo.analizar(): semántica"]
    S -->|hay errores| E["Panel Problemas"]
    S -->|sin errores| D["Nodo.generar(): cuartetas"]
    D --> N1["NormalizadorCadenas"]
    N1 --> N2["NormalizadorC3D"]
    N2 --> C["GeneradorC"]
    N2 --> R["GeneradorRiscV"]
    C --> G["gcc"]
    R --> RA["RARS"]
```

Pasos que ejecuta `ServicioCompilacion.compilar`:

1. Analiza el archivo principal según su extensión. Si hay errores léxicos o sintácticos, no construye su AST.
2. Sigue los `import` de forma recursiva. Un `.z` solo puede importar otros `.z`.
3. Valida que los `package` coincidan con las carpetas.
4. Cada nodo del AST se analiza con `analizar(ContextoSemantico)`.
5. Solo si no hay errores, cada nodo emite cuartetas con `generar(ContextoC3D)`.
6. `NormalizadorCadenas` convierte operaciones de texto y booleanos en operaciones simples de heap.
7. `NormalizadorC3D` convierte llamadas, retornos, campos y arreglos en movimientos sobre `stack`, `heap` y `P`.
8. `GeneradorC` y `GeneradorRiscV` traducen la misma lista de cuartetas.

## 5. Análisis léxico y sintáctico

Los genera ANTLR4 durante la fase `generate-sources`, con `visitor=true`, `listener=true` y `treatWarningsAsErrors=true`. `ErrorSintaxisListener` recoge los errores con línea y columna en `GestorErrores`.

Y? usa indentación: `YLexer` produce los tokens `INDENT` y `DEDENT` (una tabulación cuenta como 4 espacios) e ignora los saltos de línea dentro de `()`, `[]` y `{}`.

## 6. Palabras reservadas y símbolos

La gramática completa de cada lenguaje está en [gramaticas.md](gramaticas.md). Los tres lenguajes distinguen mayúsculas, admiten comentarios `//` y `/* */`, y usan identificadores `[a-zA-Z_][a-zA-Z0-9_]*`.

### 6.1 Y?

| Categoría | Elementos |
| --- | --- |
| Secciones | `%estructuras`, `%funciones` |
| Tipos | `entero`, `flotante`, `caracter`, `cadena`, `bool` |
| Valores | `verdadero`, `falso` |
| Declaración | `estructura`, `definir`, `retornar` |
| Control | `si`, `entonces`, `sino`, `contrario`, `elegir`, `caso`, `siempre`, `romper`, `continuar`, `para`, `mientras`, `hacer` |
| Entrada y salida | `imprimir`, `leer` |
| Operadores | `+ - * / %` `== != < > <= >=` `&& \|\| !` `= ++ -- ->` |
| Símbolos | `( ) { } [ ] [] {} : ; . ,` |

`[]` antes de un parámetro indica arreglo y `{}` indica estructura; ambos se pasan por referencia.

### 6.2 Zetariano

| Categoría | Elementos |
| --- | --- |
| Tipos | `int`, `double`, `char`, `boolean`, `String`, `void` |
| Valores | `true`, `false`, `null` |
| Organización | `package`, `import`, `class`, `extends`, `new`, `this`, `super`, `@Override` |
| Acceso | `public`, `private`, `protected` |
| Control | `if`, `else`, `switch`, `case`, `default`, `break`, `continue`, `return`, `for`, `while`, `do` |
| Entrada y salida | `print`, `println`, `readln` |
| Operadores | `+ - * / %` `== != < > <= >=` `&& \|\| !` `= += -= *= ++ --` `?:` |
| Símbolos | `( ) { } [ ] : ; . ,` |

### 6.3 Pig Latin

| Categoría | Elementos |
| --- | --- |
| Secciones | `VARIABILES>`, `MAIOR>`, `FINIS` |
| Tipos | `numerus`, `decimalis`, `littera`, `textum`, `bool` |
| Valores | `verum`, `falsus`, `null` |
| Declaración | `import`, `esto`, `series`, `novus` |
| Control | `si`, `aliter`, `dum`, `facere`, `per`, `perge`, `interrumpe`, `non` |
| Entrada y salida | `<<` (leer), `>>` (imprimir) |
| Operadores | `+ - * / %` `== != < > <= >=` `&& \|\| ! non` `= += -= *= ++ --` `?:` |
| Símbolos | `( ) { } [ ] : ; . ,` |

## 7. Sistema de tipos

### 7.1 Equivalencia entre lenguajes

| Concepto | Y? | Zetariano | Pig Latin |
| --- | --- | --- | --- |
| Entero | `entero` | `int` | `numerus` |
| Decimal | `flotante` | `double` | `decimalis` |
| Carácter | `caracter` | `char` | `littera` |
| Texto | `cadena` | `String` | `textum` |
| Booleano | `bool` | `boolean` | `bool` |
| Arreglo | `entero a[3]` | `int[] a` | `series a[3] : numerus` |
| Objeto o estructura | `Persona p` | `Persona p` | `esto p : Persona` |

Internamente y en el C generado todos los valores son `double`: los booleanos valen 0 o 1, los caracteres su código y los textos, arreglos y objetos una posición del heap.

### 7.2 Operadores aritméticos

Las reglas son las mismas en los tres lenguajes. "Error" significa error semántico.

Resultado de `a + b`:

| a \ b | entero | decimal | carácter | texto | booleano |
| --- | --- | --- | --- | --- | --- |
| **entero** | entero | decimal | Error | texto | Error |
| **decimal** | decimal | decimal | Error | texto | Error |
| **carácter** | Error | Error | Error | texto | Error |
| **texto** | texto | texto | texto | texto | texto |
| **booleano** | Error | Error | Error | texto | Error |

Resultado de `a - b`, `a * b`, `a / b` y `a % b`:

| a \ b | entero | decimal | cualquier otro |
| --- | --- | --- | --- |
| **entero** | entero | decimal | Error |
| **decimal** | decimal | decimal | Error |
| **cualquier otro** | Error | Error | Error |

- La división entre enteros trunca (`1 / 2` es `0`).
- `%` trabaja con la parte entera de sus operandos.

Conversión a texto al concatenar:

| Valor | Texto que se agrega | Ejemplo |
| --- | --- | --- |
| entero | sus dígitos | `"n=" + 5` → `n=5` |
| decimal | con 6 decimales | `"n=" + 2.5` → `n=2.500000` |
| booleano | `true` o `false` | `"ok=" + verum` → `ok=true` |
| carácter | el carácter | `"x=" + 'a'` → `x=a` |

### 7.3 Comparación y lógica

| Operador | Operandos permitidos | Resultado |
| --- | --- | --- |
| `<` `>` `<=` `>=` | entero o decimal | booleano |
| `==` `!=` | mismo tipo; entero con decimal; texto u objeto con `null` | booleano |
| `&&` `\|\|` | booleano con booleano (cortocircuito) | booleano |
| `!` `non` | booleano | booleano |
| `-` (unario) | entero o decimal | el mismo tipo |

Los textos se comparan por contenido, no por referencia.

### 7.4 Asignación

| Destino \ valor | entero | decimal | carácter | texto | booleano | `null` |
| --- | --- | --- | --- | --- | --- | --- |
| **entero** | Sí | Sí (1) | No | No | No | No |
| **decimal** | Sí | Sí | No | No | No | No |
| **carácter** | No | No | Sí | No | No | No |
| **texto** | No | No | No | Sí | No | Sí |
| **booleano** | No | No | No | No | Sí | No |
| **arreglo** | No | No | No | No | No | Sí |
| **objeto o estructura** | No | No | No | No | No | Sí |

- Los arreglos deben coincidir en tipo y número de dimensiones.
- A una variable de una clase se le puede asignar un objeto de una subclase.
- (1) Ver limitaciones conocidas.

## 8. Código intermedio

Cada cuarteta es `(operador, operando1, operando2, resultado)`. Los operandos son literales, variables, temporales o etiquetas. Los temporales y variables locales son posiciones de la pila (`stack[(int)P + n]`) y las etiquetas se nombran `L1`, `L2`, …

| Grupo | Operadores |
| --- | --- |
| Aritméticos | `+` `-` `*` `/` `mod` `uminus` `a_int` |
| Relacionales y lógicos | `==` `!=` `<` `<=` `>` `>=` `!` |
| Asignación | `=` |
| Saltos | `label` `goto` `if_true` `if_false` `if==` `if!=` `if<` `if>=` `ret_if` |
| Funciones | `param` `call` `ret` |
| Arreglos y objetos | `=[]` `[]=` `campo` |
| Memoria | `=s` `s=` `=h` `h=` |
| Salida | `print_d` `print_f` `print_c` `print_bool` `print_str` |
| Entrada | `read_int` `read_float` `read_char` `read_str` `read_raw` |
| Texto | `concat` `streq` `strne` `to_str` `float_to_str` `bool_to_str` `char_to_str` |

Las cuartetas de texto, `print_str`, `print_bool` y `read_str` desaparecen al pasar por `NormalizadorCadenas`.

## 9. Memoria en ejecución

| Elemento | Función |
| --- | --- |
| `stack` | Variables locales, temporales y parámetros |
| `heap` | Textos (terminados en 0), arreglos, estructuras y objetos |
| `P` | Inicio del marco de la función actual |
| `H` | Primera posición libre del heap |
| `R` | Identificador del punto de retorno de la llamada actual |
| `A0` | Valor que devuelve una función |

- **Llamadas:** todas las funciones usan marcos del mismo tamaño. Al llamar se copian los argumentos al marco nuevo, se guardan `P` y el destino del resultado, se avanza `P` y se salta con `goto`. Al retornar, `ret_if` compara `R` para volver al lugar correcto.
- **Objetos:** la primera celda guarda el identificador de la clase; luego van los atributos, primero los del padre. El identificador permite el polimorfismo.
- **Arreglos:** son celdas contiguas. Los de varias dimensiones se aplanan y guardan `[dimensiones][strides]` antes del primer dato.

## 10. Backend de C

`GeneradorC` produce un único `main` con `stack` y `heap` de un millón de `double`, una instrucción por cuarteta y saltos con `goto`. `ServicioC` lo compila con `gcc -std=c11 -O0 ... -lm`.

## 11. Backend RISC-V

`GeneradorRiscV` produce ensamblador para el subconjunto RISC-V que ejecuta RARS:

- Reserva `stack` y `heap` con la llamada al sistema 9 (`sbrk`).
- Usa registros fijos para `stack`, `heap`, `P`, `H`, `R` (`s0`–`s4`) y `A0` (`fs0`).
- Delega cada cuarteta en una clase: `TraduccionControlRiscV`, `TraduccionMemoriaRiscV`, `TraduccionESRiscV` o `TraduccionAritmeticaRiscV`.
- Agrega rutinas propias de entrada y salida (`RuntimeEntradaRiscV`, `RuntimeSalidaRiscV`).

`EjecutorRars` ejecuta el `.s` en un proceso aparte (`rars.Launch`) para que la consola del IDE pueda enviarle datos.

## 12. Análisis semántico

Comprueba, entre otras reglas:

- Variables, funciones, clases y tipos declarados y no repetidos.
- Compatibilidad de tipos en operaciones, asignaciones, argumentos y retornos.
- Sobrecarga de métodos y constructores por cantidad y tipo de parámetros.
- Herencia sin ciclos, `@Override` obligatorio al sobrescribir y `super(...)` como primera sentencia.
- Visibilidad `public`, `private` y `protected`.
- `break` y `continue` dentro de un ciclo o `switch`.

`AnalizadorFlujo` detecta código inalcanzable y lo reporta como advertencia, que no detiene la compilación.

## 13. IDE

- `MainFrame` une el explorador, las pestañas del editor, los paneles inferiores y la barra de estado.
- `OutputPanel` contiene Problemas, Consola, Símbolos, Tipos, Cuádruplas, Código C y RISC-V.
- `LogPanel` es la consola: ejecuta el programa como proceso hijo, muestra su salida y le envía lo que se escribe.
- `WorkspaceManager` abre, guarda, crea, renombra, elimina y descarga archivos y carpetas (las carpetas como `.zip`).

## 14. Pruebas

Las pruebas están en `C3dResistanceApplicationTests` y cubren, entre otros casos, arreglos, campos de objetos, herencia, polimorfismo y la ejecución con entrada en C y RARS.

## 15. Limitaciones conocidas

- Al asignar un decimal a un entero se imprime la parte entera, pero el valor conserva sus decimales: con `numerus x 3.7;`, `x * 2` muestra `7` y `x == 3` es falso.
- Un miembro sin modificador de acceso se trata como `public`.
- Los números se guardan como `double` y el código C usa tamaños fijos de `stack` y `heap`.
