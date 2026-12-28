package cunoc.compi2.c3d_resistance;

import org.junit.jupiter.api.Test;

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
    void compilaProyectoOrbitalSinErrores() throws Exception {
        Path proyecto = Path.of("C:\\Users\\Anthony\\Downloads\\Telegram Desktop\\proyecto_orbital_sin_errores");
        Path mision = proyecto.resolve("mision.pig");
        ResultadoCompilacion resultado = new ServicioCompilacion()
                .compilar(mision, Files.readString(mision));

        assertFalse(resultado.hayErrores(), () -> resultado.getErrores().toString());

        Path generado = proyecto.resolve("Generado");
        Files.createDirectories(generado);
        Files.writeString(generado.resolve("mision_generated.c"), resultado.getCodigoC());
    }

}
