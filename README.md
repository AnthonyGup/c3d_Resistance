# c3d_Resistance

Compilador e IDE de escritorio para tres lenguajes de alto nivel: **Y?**, **Zetariano** y **Pig Latin**. Integra los requerimientos de los proyectos 1 y 2 de Organización de Lenguajes y Compiladores 2.

El sistema valida léxica, sintáctica y semánticamente cada lenguaje, genera representación intermedia en cuartetas (C3D), traduce el código intermedio a **C** y a **RISC-V**, y ofrece un entorno gráfico para editar, compilar y gestionar archivos.

## Alcance

- Análisis léxico y sintáctico con ANTLR4.
- Análisis semántico con tabla de símbolos y verificación de tipos.
- Generación de cuartetas y código de tres direcciones ejecutable.
- Manejo de stack y heap.
- Traducción a C (Proyecto 1) y a RISC-V Assembler (Proyecto 2).
- IDE Swing con editor, resaltado en tiempo real y árbol de trabajo.
- Documentación técnica y de usuario.

## Tecnologías

| Componente | Versión |
| --- | --- |
| Java | 21 |
| Maven | 3.9+ |
| ANTLR4 | 4.13.2 |
| FlatLaf | 3.5.4 |
| JUnit Jupiter | 5.11.4 |

## Requisitos

- JDK 21 o superior instalado y en `JAVA_HOME`.
- Maven 3.9 o superior, o usar el wrapper incluido `mvnw`.

## Compilación y ejecución

El proyecto Maven se encuentra en la carpeta `c3d_resistance`.

```bash
cd c3d_resistance
./mvnw clean generate-sources
./mvnw test
./mvnw compile
./mvnw exec:java
```

En Windows:

```powershell
cd c3d_resistance
.\mvnw.cmd clean generate-sources
.\mvnw.cmd test
.\mvnw.cmd compile
.\mvnw.cmd exec:java
```

Para compilar el código C se necesita `gcc`. Para ejecutar desde el código use `.\mvnw.cmd clean process-classes exec:java`.

Empaquetar y ejecutar:

```bash
./mvnw clean package
java -jar target/c3d_resistance-0.0.1-SNAPSHOT.jar
```

## Estructura del repositorio

```text
c3d_Resistance/
├── README.md
├── docs/
│   ├── manual-tecnico.md
│   ├── manual-usuario.md
│   ├── diagrama-clases.md
│   ├── gramaticas.md
│   ├── ejemplo/
│   └── img/
└── c3d_resistance/
    ├── pom.xml
    ├── libs/
    └── src/
        ├── main/
        │   ├── antlr4/cunoc/compi2/lenguajes/
        │   │   ├── y/
        │   │   ├── zetariano/
        │   │   └── piglatin/
        │   └── java/cunoc/compi2/c3d_resistance/
        └── test/java/cunoc/compi2/c3d_resistance/
```

## Lenguajes

| Lenguaje | Extensión | Base | Características principales |
| --- | --- | --- | --- |
| Y? | `.y` | Python | Estructuras, funciones, tipado explícito, sensibilidad a mayúsculas, indentación significativa |
| Zetariano | `.z` | Java | Clases, objetos, constructores, sobrecarga, encapsulamiento, herencia y polimorfismo (Proyecto 2) |
| Pig Latin | `.pig` | Propio | Secciones, variables globales, arreglos, estructuras importadas y objetos |

### Y?

- Solo define estructuras y funciones; no admite variables globales.
- Tipos: `entero`, `flotante`, `caracter`, `cadena`, `bool`.
- Estructuras con arreglos de tamaño constante y anidamiento.
- Arreglos y estructuras se pasan por referencia; los primitivos por valor.
- Control: `si` / `entonces` / `sino` / `contrario`, `elegir` / `caso` / `siempre`, `para`, `mientras`, `hacer`.
- Funciones especiales: `imprimir`, `leer`.
- Operadores: `+`, `-`, `*`, `/`, `==`, `!=`, `<`, `>`, `&&`, `||`, `!`, `++`, `--`.

### Zetariano

- Archivo nombrado igual que la clase principal.
- Clases, atributos, constructores y métodos con sobrecarga.
- Objetos almacenados en heap.
- Tipos: `int`, `double`, `char`, `boolean`, `String` y arreglos.
- Control: `if`, `else if`, `else`, `switch` / `case` / `default`, `for`, `while`, `do-while`, `break`, `continue`, `return`.
- Funciones especiales: `print`, `println`, `readln`.
- Proyecto 2: `public`, `private`, `protected`, default, `extends`, `@Override`, `this`, polimorfismo y herencia.

### Pig Latin

- Sensible a mayúsculas y con secciones `##`.
- Secciones: importaciones, variables globales y función principal obligatoria.
- Importación obligatoria de estructuras y funciones externas desde archivos `.y` y `.z`.
- Tipos: `numerus`, `decimalis`, `littera`, `textum`, `verum`, `falsus`.
- Declaraciones con `esto`, arreglos con `series` y objetos con `novus`.
- Control: `si`, `aliter`, `finis`, `dum`, `facere`, `per`, `perge`, `interrumpe`.
- Entrada y salida: `<<` y `>>`.

## Flujo del compilador

```text
Código fuente
    -> Análisis léxico (ANTLR4)
    -> Análisis sintáctico (ANTLR4)
    -> Análisis semántico (tabla de símbolos y tipos)
    -> Cuartetas / C3D
    -> Backend C
    -> Backend RISC-V
```

## Características del IDE

- Editor de código con resaltado en tiempo real sin librerías de coloreado.
- Gestión de archivos y carpetas: abrir, guardar y descargar.
- Consola de errores léxicos, sintácticos y semánticos.
- Generación y visualización de cuartetas, C y RISC-V.

## Entregables

- Código en GitHub.
- Manual técnico.
- Manual de usuario.
- Especificaciones de palabras reservadas, símbolos y gramática.
- Diagrama de clases.
- Tabla de compatibilidad de tipos para los tres lenguajes.

## Documentación

- [Manual técnico](docs/manual-tecnico.md)
- [Manual de usuario](docs/manual-usuario.md)
- [Diagrama de clases](docs/diagrama-clases.md)
- [Gramáticas](docs/gramaticas.md)
