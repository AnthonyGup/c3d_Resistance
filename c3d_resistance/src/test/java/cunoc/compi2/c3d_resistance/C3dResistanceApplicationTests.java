package cunoc.compi2.c3d_resistance;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.abort;
import java.io.IOException;

import cunoc.compi2.c3d_resistance.compilador.ResultadoCompilacion;
import cunoc.compi2.c3d_resistance.compilador.ServicioCompilacion;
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
