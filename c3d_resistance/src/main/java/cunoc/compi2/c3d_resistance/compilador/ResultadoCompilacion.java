package cunoc.compi2.c3d_resistance.compilador;

import cunoc.compi2.c3d_resistance.c3d.Cuadrupla;
import cunoc.compi2.c3d_resistance.errores.ErrorCompilacion;
import java.util.List;

public class ResultadoCompilacion {

    private final List<ErrorCompilacion> errores;
    private final List<ErrorCompilacion> advertencias;
    private final List<Object[]> simbolos;
    private final List<Object[]> tipos;
    private final List<Cuadrupla> cuadruplas;
    private final List<Cuadrupla> cuadruplasCrudas;
    private final String codigoC;
    private final String codigoRiscV;
    private final int strideMaximo;

    public ResultadoCompilacion(List<ErrorCompilacion> errores, List<Object[]> simbolos, List<Object[]> tipos, List<Cuadrupla> cuadruplas, String codigoC) {
        this(errores, List.of(), simbolos, tipos, cuadruplas, cuadruplas, codigoC, "", 64);
    }

    public ResultadoCompilacion(List<ErrorCompilacion> errores, List<Object[]> simbolos, List<Object[]> tipos, List<Cuadrupla> cuadruplas, String codigoC, int strideMaximo) {
        this(errores, List.of(), simbolos, tipos, cuadruplas, cuadruplas, codigoC, "", strideMaximo);
    }

    public ResultadoCompilacion(List<ErrorCompilacion> errores, List<Object[]> simbolos, List<Object[]> tipos, List<Cuadrupla> cuadruplas, List<Cuadrupla> cuadruplasCrudas, String codigoC, int strideMaximo) {
        this(errores, List.of(), simbolos, tipos, cuadruplas, cuadruplasCrudas, codigoC, "", strideMaximo);
    }

    public ResultadoCompilacion(List<ErrorCompilacion> errores, List<ErrorCompilacion> advertencias, List<Object[]> simbolos, List<Object[]> tipos, List<Cuadrupla> cuadruplas, List<Cuadrupla> cuadruplasCrudas, String codigoC, int strideMaximo) {
        this(errores, advertencias, simbolos, tipos, cuadruplas, cuadruplasCrudas, codigoC, "", strideMaximo);
    }

    public ResultadoCompilacion(List<ErrorCompilacion> errores, List<ErrorCompilacion> advertencias, List<Object[]> simbolos, List<Object[]> tipos, List<Cuadrupla> cuadruplas, List<Cuadrupla> cuadruplasCrudas, String codigoC, String codigoRiscV, int strideMaximo) {
        this.errores = List.copyOf(errores);
        this.advertencias = List.copyOf(advertencias);
        this.simbolos = List.copyOf(simbolos);
        this.tipos = List.copyOf(tipos);
        this.cuadruplas = List.copyOf(cuadruplas);
        this.cuadruplasCrudas = List.copyOf(cuadruplasCrudas);
        this.codigoC = codigoC == null ? "" : codigoC;
        this.codigoRiscV = codigoRiscV == null ? "" : codigoRiscV;
        this.strideMaximo = Math.max(2, strideMaximo);
    }

    public List<ErrorCompilacion> getErrores() {
        return errores;
    }

    public List<ErrorCompilacion> getAdvertencias() {
        return advertencias;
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

    public List<Cuadrupla> getCuadruplasCrudas() {
        return cuadruplasCrudas;
    }

    public String getCodigoC() {
        return codigoC;
    }

    public String getCodigoRiscV() {
        return codigoRiscV;
    }

    public int getStrideMaximo() {
        return strideMaximo;
    }

    public boolean hayErrores() {
        return !errores.isEmpty();
    }
}
