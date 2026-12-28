package cunoc.compi2.c3d_resistance;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.abort;
import java.io.IOException;

import cunoc.compi2.c3d_resistance.compilador.ResultadoCompilacion;
import cunoc.compi2.c3d_resistance.compilador.ServicioCompilacion;
import cunoc.compi2.c3d_resistance.ui.highlight.PigLatinTokenMaker;
import java.util.ArrayList;
import java.util.List;
import javax.swing.text.Segment;
import org.fife.ui.rsyntaxtextarea.Token;
import org.fife.ui.rsyntaxtextarea.TokenTypes;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class C3dResistanceApplicationTests {

    @Test
    void mainClassIsLoadable() {
        assertDoesNotThrow(() -> Class.forName("cunoc.compi2.c3d_resistance.C3dResistanceApplication"));
    }

    @Test
    void elCodigoCMantieneArreglosPlanosYCamposDeObjetos(@TempDir Path carpeta) throws Exception {
        Files.writeString(carpeta.resolve("Caja.z"), """
                public class Caja {
                    int[][] m;
                    public Caja() {
                        m = new int[2][3];
                        m[0][1] = 7;
                        m[1][2] = 8;
                    }
                    public int total() {
                        return m[0][1] + m[1][2];
                    }
                }
                """);
        String codigo = """
                import Caja.z

                VARIABILES>
                series datos[2] : numerus {4, 5};
                esto caja : novus Caja();

                MAIOR>
                >> caja.total();
                >> datos[1];
                FINIS;
                """;
        Path principal = Files.writeString(carpeta.resolve("main.pig"), codigo);
        ResultadoCompilacion resultado = new ServicioCompilacion().compilar(principal, codigo);
        assertFalse(resultado.hayErrores(), () -> resultado.getErrores().toString());

        Path fuente = Files.writeString(carpeta.resolve("main.c"), resultado.getCodigoC());
        Path binario = carpeta.resolve("main.exe");
        assertEquals("15\n5\n", ejecutar("gcc", fuente.toString(), "-o", binario.toString())
                + ejecutar(binario.toString()));
    }

    @Test
    void elCodigoCAplicaHerenciaYPolimorfismo(@TempDir Path carpeta) throws Exception {
        Files.writeString(carpeta.resolve("Animal.z"), """
                public class Animal {
                    String nombre;
                    int patas = 4;
                    public Animal() { nombre = "generico"; }
                    public Animal(String n) { nombre = n; }
                    public String sonido() { return "..."; }
                    public void presentar() { println(nombre + " dice " + sonido()); }
                    public int sumar(int a) { return a + 1; }
                    public String sumar(String a) { return a + "!"; }
                }
                """);
        Files.writeString(carpeta.resolve("Perro.z"), """
                import Animal;
                public class Perro extends Animal {
                    int premios;
                    public Perro(String n) { super(n); premios = 7; }
                    @Override
                    public String sonido() { return "guau"; }
                    public int premiosPorPata() { return premios / patas * 2; }
                }
                """);
        Files.writeString(carpeta.resolve("Gato.z"), """
                import Animal;
                public class Gato extends Animal {
                    @Override
                    public String sonido() { return "miau"; }
                    @Override
                    public void presentar() { super.presentar(); println("ronronea"); }
                }
                """);
        Files.writeString(carpeta.resolve("Refugio.z"), """
                import Animal;
                public class Refugio {
                    public void revisar(Animal a) { a.presentar(); }
                }
                """);
        String codigo = """
                import Perro.z
                import Gato.z
                import Refugio.z

                VARIABILES>
                esto rex : novus Perro("Rex") : Animal;
                esto max : novus Perro("Max") : Perro;
                esto michi : novus Gato() : Animal;
                series zoo[2] : Animal;
                esto refugio : novus Refugio();

                MAIOR>
                zoo[0] = rex;
                zoo[1] = michi;
                per (esto i : numerus 0; i < 2; i++) {
                    zoo[i].presentar();
                }
                refugio.revisar(max);
                >> max.premiosPorPata() + max.patas;
                >> rex.sumar(1);
                >> rex.sumar("hola");
                FINIS;
                """;

        assertEquals("""
                Rex dice guau
                generico dice miau
                ronronea
                Max dice guau
                6
                2
                hola!
                """, compilarYEjecutar(carpeta, codigo));

        Path gato = carpeta.resolve("Gato.z");
        Files.writeString(gato, Files.readString(gato).replaceFirst("@Override", ""));
        assertTrue(new ServicioCompilacion().compilar(carpeta.resolve("main.pig"), codigo).hayErrores());
    }

    @Test
    void herenciaDeTresNivelesConArreglosYRetornosDelTipoPadre(@TempDir Path carpeta) throws Exception {
        Files.writeString(carpeta.resolve("Figura.z"), """
                public class Figura {
                    String nombre;
                    int lados;
                    public Figura(String n, int l) { nombre = n; lados = l; }
                    public int area() { return 0; }
                    public String tipo() { return "figura"; }
                    public void describir() { println(nombre + " " + tipo() + " area " + area()); }
                    public int getLados() { return lados; }
                }
                """);
        Files.writeString(carpeta.resolve("Rectangulo.z"), """
                import Figura;
                public class Rectangulo extends Figura {
                    int ancho;
                    int alto;
                    public Rectangulo(int a, int b) { super("R", 4); ancho = a; alto = b; }
                    @Override
                    public int area() { return ancho * alto; }
                    @Override
                    public String tipo() { return "rectangulo"; }
                }
                """);
        Files.writeString(carpeta.resolve("Cuadrado.z"), """
                import Rectangulo;
                public class Cuadrado extends Rectangulo {
                    public Cuadrado(int l) { super(l, l); nombre = "C"; }
                    @Override
                    public String tipo() { return "cuadrado de " + super.tipo(); }
                }
                """);
        Files.writeString(carpeta.resolve("Fabrica.z"), """
                import Cuadrado;
                public class Fabrica {
                    Figura ultima;
                    Figura[] lista;
                    public Figura crear(int k) {
                        if (k == 0) { return new Cuadrado(3); }
                        ultima = new Rectangulo(2, 5);
                        return ultima;
                    }
                    public int total(Figura[] figuras, int n) {
                        int suma = 0;
                        for (int i = 0; i < n; i++) { suma += figuras[i].area(); }
                        return suma;
                    }
                    public void llenar() {
                        lista = new Figura[2];
                        lista[0] = new Cuadrado(2);
                        lista[1] = ultima;
                        for (int i = 0; i < 2; i++) { lista[i].describir(); }
                    }
                }
                """);
        String codigo = """
                import Cuadrado.z
                import Fabrica.z

                VARIABILES>
                esto f : novus Fabrica();
                esto c : novus Cuadrado(4) : Figura;
                esto nada : null : Figura;
                series figs[2] : Figura;

                MAIOR>
                c.describir();
                figs[0] = f.crear(0);
                figs[1] = f.crear(1);
                figs[0].describir();
                figs[1].describir();
                >> f.total(figs, 2);
                f.llenar();
                >> c.getLados();
                si (nada == null) {
                    >> "sin figura";
                }
                nada = c;
                nada.describir();
                FINIS;
                """;

        assertEquals("""
                C cuadrado de rectangulo area 16
                C cuadrado de rectangulo area 9
                R rectangulo area 10
                19
                C cuadrado de rectangulo area 4
                R rectangulo area 10
                4
                sin figura
                C cuadrado de rectangulo area 16
                """, compilarYEjecutar(carpeta, codigo));
    }

    @Test
    void herenciaEntrePaquetesSinImportarClasesDeLaMismaCarpeta(@TempDir Path carpeta) throws Exception {
        Path animales = Files.createDirectories(carpeta.resolve("animales"));
        Path zoo = Files.createDirectories(carpeta.resolve("zoo"));
        Files.writeString(animales.resolve("Animal.z"), """
                package animales;
                public class Animal {
                    public String voz() { return "?"; }
                    public void hablar() { println(voz()); }
                }
                """);
        Files.writeString(animales.resolve("Perro.z"), """
                package animales;
                public class Perro extends Animal {
                    @Override
                    public String voz() { return "guau"; }
                }
                """);
        Files.writeString(zoo.resolve("Zoo.z"), """
                package zoo;
                import animales.*;
                public class Zoo {
                    public void oir(Animal a) { a.hablar(); }
                }
                """);
        String codigo = """
                import animales.Perro.z
                import zoo.Zoo.z

                VARIABILES>
                esto z : novus Zoo();
                esto p : novus Perro() : Animal;

                MAIOR>
                z.oir(p);
                FINIS;
                """;

        assertEquals("guau\n", compilarYEjecutar(carpeta, codigo));
    }

    @Test
    void elLexerMantieneComentariosDeVariasLineasYDistingueClasesDeLlamadas() {
        PigLatinTokenMaker lexer = new PigLatinTokenMaker();
        assertEquals(TokenTypes.COMMENT_MULTILINE, lexer.getLastTokenTypeOnLine(linea("/* inicio"), TokenTypes.NULL));
        assertEquals(TokenTypes.COMMENT_MULTILINE,
                lexer.getLastTokenTypeOnLine(linea(""), TokenTypes.COMMENT_MULTILINE));
        assertEquals(TokenTypes.NULL,
                lexer.getLastTokenTypeOnLine(linea("fin */"), TokenTypes.COMMENT_MULTILINE));

        List<String> tokens = new ArrayList<>();
        for (Token t = lexer.getTokenList(linea("novus Perro(saludar())"), TokenTypes.NULL, 0);
                t != null && t.isPaintable(); t = t.getNextToken()) {
            if (t.getType() == TokenTypes.VARIABLE || t.getType() == TokenTypes.FUNCTION) {
                tokens.add(t.getLexeme() + ":" + (t.getType() == TokenTypes.VARIABLE ? "clase" : "llamada"));
            }
        }
        assertEquals(List.of("Perro:clase", "saludar:llamada"), tokens);
    }

    private Segment linea(String texto) {
        return new Segment(texto.toCharArray(), 0, texto.length());
    }

    private String compilarYEjecutar(Path carpeta, String codigo) throws Exception {
        Path principal = Files.writeString(carpeta.resolve("main.pig"), codigo);
        ResultadoCompilacion resultado = new ServicioCompilacion().compilar(principal, codigo);
        assertFalse(resultado.hayErrores(), () -> resultado.getErrores().stream()
                .map(e -> e.getArchivo() + ":" + e.getLinea() + " " + e.getMensaje()).toList().toString());

        Path fuente = Files.writeString(carpeta.resolve("main.c"), resultado.getCodigoC());
        Path binario = carpeta.resolve("main.exe");
        return ejecutar("gcc", fuente.toString(), "-o", binario.toString()) + ejecutar(binario.toString());
    }

    private String ejecutar(String... comando) throws Exception {
        Process proceso;
        try {
            proceso = new ProcessBuilder(comando).redirectErrorStream(true).start();
        } catch (IOException e) {
            return abort("No se encontro " + comando[0]);
        }
        String salida = new String(proceso.getInputStream().readAllBytes()).replace("\r", "");
        assertEquals(0, proceso.waitFor(), salida);
        return salida;
    }

}
