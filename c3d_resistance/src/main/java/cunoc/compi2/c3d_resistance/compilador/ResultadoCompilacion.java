package cunoc.compi2.c3d_resistance.compilador;

import cunoc.compi2.c3d_resistance.c3d.Cuadrupla;
import cunoc.compi2.c3d_resistance.errores.ErrorCompilacion;
import java.util.List;

public class ResultadoCompilacion {

    private final List<ErrorCompilacion> errores;
    private final List<Object[]> simbolos;
    private final List<Object[]> tipos;
    private final List<Cuadrupla> cuadruplas;
    private final String codigoC;

    public ResultadoCompilacion(List<ErrorCompilacion> errores, List<Object[]> simbolos, List<Object[]> tipos, List<Cuadrupla> cuadruplas, String codigoC) {
        this.errores = List.copyOf(errores);
        this.simbolos = List.copyOf(simbolos);
        this.tipos = List.copyOf(tipos);
        this.cuadruplas = List.copyOf(cuadruplas);
        this.codigoC = codigoC == null ? "" : codigoC;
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

    public List<Cuadrupla> getCuadruplas() {
        return cuadruplas;
    }

    public String getCodigoC() {
        return codigoC;
    }

    public boolean hayErrores() {
        return !errores.isEmpty();
    }
}
