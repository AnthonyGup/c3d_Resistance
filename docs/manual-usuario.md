# Manual de usuario — c3d_Resistance

c3d_Resistance es un editor donde puedes escribir programas en **Y?**, **Zetariano** y **Pig Latin**, compilarlos y ejecutarlos como **C** o **RISC-V**.

## Contenido

1. [Qué necesitas](#1-qué-necesitas)
2. [Abrir el programa](#2-abrir-el-programa)
3. [La pantalla](#3-la-pantalla)
4. [Carpetas y archivos](#4-carpetas-y-archivos)
5. [Compilar](#5-compilar)
6. [Corregir errores](#6-corregir-errores)
7. [Ejecutar un programa](#7-ejecutar-un-programa)
8. [Ver lo que generó el compilador](#8-ver-lo-que-generó-el-compilador)
9. [Apariencia](#9-apariencia)
10. [Atajos de teclado](#10-atajos-de-teclado)
11. [Guía rápida de los lenguajes](#11-guía-rápida-de-los-lenguajes)
12. [Problemas frecuentes](#12-problemas-frecuentes)

## 1. Qué necesitas

| Programa | Para qué | Obligatorio |
| --- | --- | --- |
| Java 21 o superior | Abrir c3d_Resistance | Sí |
| GCC (por ejemplo MinGW o MSYS2) | Ejecutar el código C | Solo para C |

RARS, que ejecuta el código RISC-V, ya viene incluido.

## 2. Abrir el programa

Haz doble clic en `c3d_resistance-0.0.1-SNAPSHOT.jar`. También puedes abrirlo desde una terminal:

```powershell
java -jar c3d_resistance-0.0.1-SNAPSHOT.jar
```

Si no tienes el `.jar`, créalo desde la carpeta `c3d_resistance` del proyecto con `.\mvnw.cmd clean package`. Queda en la carpeta `target`.

## 3. La pantalla

![Pantalla de inicio](img/01-inicio.png)

| Zona | Qué hay |
| --- | --- |
| Arriba | Menús y botones: **Nuevo**, **Abrir**, **Guardar**, **Compilar**, tema, **Preferencias** y **Acerca de** |
| Izquierda | **Explorador** con las carpetas y archivos |
| Centro | Editor, con una pestaña por archivo |
| Abajo | Pestañas **Problemas**, **Consola**, **Símbolos**, **Tipos**, **Cuádruplas**, **Código C** y **RISC-V** |
| Barra final | Mensajes, lenguaje, línea y columna |

Puedes arrastrar los bordes para agrandar cada zona.

## 4. Carpetas y archivos

- **Abrir una carpeta:** botón **Abrir** o `Ctrl+Shift+O`.
- **Abrir un archivo:** doble clic en el explorador, o `Ctrl+O`.
- **Crear un archivo:** botón **Nuevo**. Escribe el nombre y elige la extensión.

![Nuevo archivo](img/10-nuevo-archivo.png)

| Extensión | Lenguaje |
| --- | --- |
| `.y` | Y? |
| `.z` | Zetariano (el archivo debe llamarse igual que la clase) |
| `.pig` | Pig Latin |

Con **clic derecho** sobre el explorador puedes **Abrir**, crear un **Nuevo archivo** o **Nueva carpeta**, **Renombrar**, **Eliminar**, **Descargar** (las carpetas se guardan como `.zip`), **Copiar ruta** y **Actualizar**. Eliminar no se puede deshacer.

Guarda con `Ctrl+S`. Si cierras una pestaña con cambios, el programa te pregunta si quieres guardarlos.

## 5. Compilar

1. Abre el archivo que quieres compilar. Para un programa completo, abre el `.pig`.
2. Pulsa **Compilar** o `F5`.

El compilador lee también los archivos que el programa importa.

![Programa compilado](img/02-compilado.png)

Para probar, abre la carpeta [ejemplo](ejemplo) y compila `principal.pig`.

## 6. Corregir errores

Si algo está mal, se abre la pestaña **Problemas** con el tipo de error (léxico, sintáctico o semántico), el archivo, la descripción, la línea y la columna.

![Errores](img/04-problemas.png)

- **Doble clic** en un error del archivo abierto lleva el cursor a esa línea.
- Puedes buscar un texto o filtrar por tipo.
- Una **advertencia**, por ejemplo código que nunca se ejecuta, no impide compilar.

Mientras haya errores no se genera código.

## 7. Ejecutar un programa

Después de compilar sin errores:

- **Como C:** abre la pestaña **Código C** y pulsa **Ejecutar**.
- **Como RISC-V:** abre la pestaña **RISC-V** y pulsa **Ejecutar**.

El programa corre en la pestaña **Consola**. Cuando pida un dato, escríbelo en la casilla **Entrada** de abajo y pulsa `Enter`. Lo que escribes aparece en azul.

![Ejecución en la consola](img/03-consola.png)

- **Detener** corta un programa que no termina.
- El icono de la papelera (o `Ctrl+L`) limpia la consola.
- El botón **Compilar** de la pestaña Código C solo revisa que GCC pueda compilar el C, sin ejecutarlo.

## 8. Ver lo que generó el compilador

| Pestaña | Contenido |
| --- | --- |
| **Símbolos** | Variables, parámetros y funciones, con su tipo, ámbito y línea |
| **Tipos** | Clases, estructuras, constructores, métodos y funciones |
| **Cuádruplas** | El código intermedio, una instrucción por fila |
| **Código C** | El programa traducido a C |
| **RISC-V** | El programa traducido a ensamblador RISC-V |

En **Código C** y **RISC-V**, **Copiar** lo lleva al portapapeles y **Guardar** lo escribe en un archivo.

![Símbolos](img/05-simbolos.png)

![Tipos](img/06-tipos.png)

![Cuádruplas](img/07-cuadruplas.png)

![Código C](img/08-codigo-c.png)

![RISC-V](img/09-riscv.png)

## 9. Apariencia

- **Tema oscuro / Tema claro:** botón de arriba o `Ctrl+T`.
- **Preferencias:** cambia el tema, la fuente y el tamaño de letra.

![Preferencias](img/11-preferencias.png)

## 10. Atajos de teclado

| Atajo | Acción |
| --- | --- |
| `Ctrl+N` / `Ctrl+Shift+N` | Nuevo archivo / nueva carpeta |
| `Ctrl+O` / `Ctrl+Shift+O` | Abrir archivo / abrir carpeta |
| `Ctrl+S` / `Ctrl+Shift+S` | Guardar / guardar como |
| `Ctrl+W` | Cerrar pestaña |
| `Ctrl+Z` / `Ctrl+Y` | Deshacer / rehacer |
| `Ctrl+F` | Buscar |
| `F5` | Compilar |
| `Ctrl+1` … `Ctrl+7` | Cambiar de pestaña inferior |
| `Ctrl+L` | Limpiar consola |
| `Ctrl+T` | Cambiar tema |
| `Ctrl+Q` | Salir |

## 11. Guía rápida de los lenguajes

Los tres distinguen mayúsculas de minúsculas y aceptan comentarios `//` y `/* */`.

### 11.1 Y?

Solo tiene estructuras y funciones. Los bloques se marcan con sangría, como en Python. La sección `%estructuras` es opcional.

<!-- archivo: Guia.y -->
```text
%estructuras
estructura Alumno:
    entero edad
    cadena nombre
    entero notas[3]

%funciones
definir sumar([] entero notas, entero n) -> entero:
    entero total = 0
    para(entero i = 0; i < n; i++):
        total = total + notas[i]
    retornar total

definir clasificar(entero nota):
    si (nota > 60) entonces
        imprimir("Aprobado")
    sino (nota > 40) entonces
        imprimir("Recuperacion")
    contrario
        imprimir("Reprobado")
    entero contador = 0
    mientras(contador < 2) hacer
        contador++
    hacer:
        contador--
    mientras(contador > 0)
    elegir (nota):
        caso 100:
            imprimir("Perfecto")
            romper
        siempre:
            imprimir("Seguir estudiando")
            romper
```

### 11.2 Zetariano

Una clase por archivo, parecido a Java. Guarda este ejemplo como `Contador.z`.

<!-- archivo: Contador.z -->
```java
public class Contador {
    private int valor;

    public Contador() {
        valor = 0;
    }

    public void contar(int veces) {
        for (int i = 0; i < veces; i++) {
            if (i % 2 == 0) {
                valor += 2;
            } else {
                valor++;
            }
        }
        while (valor > 10) {
            valor--;
        }
        switch (valor) {
            case 10:
                println("Lleno");
                break;
            default:
                println("Valor: " + valor);
                break;
        }
    }
}
```

También admite herencia con `extends`, `@Override`, `super(...)`, sobrecarga y `readln()`.

### 11.3 Pig Latin

Es el programa principal. Tiene tres partes: los `import`, las variables (`VARIABILES>`) y las instrucciones (`MAIOR>` hasta `FINIS;`).

<!-- archivo: guia.pig -->
```text
VARIABILES>
series notas[3] : numerus {80, 55, 30};
esto total : numerus 0;
esto activo : bool verum;

MAIOR>
per (esto i : numerus 0; i < 3; i++) {
    total += notas[i];
}

si (total > 150 && activo) {
    >> "Total alto: " + total;
} aliter {
    >> "Total bajo: " + total;
} 

dum (total > 160) {
    total--;
}

facere {
    total++;
} dum (total < 165);

>> total;
FINIS;
```

| Quiero | Se escribe |
| --- | --- |
| Imprimir | `>> "Hola " + nombre;` |
| Leer en una variable | `nombre <<;` |
| Crear un objeto | `esto c : novus Contador() : Contador;` |
| Importar una clase | `import carpeta.Contador.z;` |
| Importar funciones de Y? | `import carpeta.Funciones.y;` |
| Salir de un ciclo / saltar a la siguiente vuelta | `interrumpe;` / `perge;` |

## 12. Problemas frecuentes

| Qué pasa | Qué hacer |
| --- | --- |
| El `.jar` no abre | Comprueba con `java -version` que tienes Java 21 o superior y ábrelo desde una terminal para ver el error |
| "Compilación de C fallida" o no encuentra `gcc` | Instala MinGW o MSYS2 y agrega su carpeta `bin` al `PATH` |
| El programa parece detenido | Está esperando un dato: escríbelo en **Entrada** y pulsa `Enter` |
| El programa no termina | Pulsa **Detener** |
| "No se encontro el archivo importado" | Revisa que la ruta del `import` coincida con las carpetas, a partir de la carpeta del archivo principal |
