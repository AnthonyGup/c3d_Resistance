package cunoc.compi2.c3d_resistance.compilador;

import cunoc.compi2.c3d_resistance.errores.ErrorCompilacion;
import java.util.List;

public class ResultadoCompilacion {

    private final List<ErrorCompilacion> errores;
    private final List<Object[]> simbolos;
    private final List<Object[]> tipos;

    public ResultadoCompilacion(List<ErrorCompilacion> errores, List<Object[]> simbolos, List<Object[]> tipos) {
        this.errores = List.copyOf(errores);
        this.simbolos = List.copyOf(simbolos);
        this.tipos = List.copyOf(tipos);
    }

    public List<ErrorCompilacion> getErrores() {
        return errores;
    }

    public List<Object[]> getSimbolos() {
        return simbolos;
    }

    public List<Object[]> getTipos() {
        return tipos;
    }

    public boolean hayErrores() {
        return !errores.isEmpty();
    }
}
