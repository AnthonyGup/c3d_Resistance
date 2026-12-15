package cunoc.compi2.c3d_resistance.semantico;

public class ErrorSemantico {

    private final String mensaje;
    private final int linea;
    private final int columna;

    public ErrorSemantico(String mensaje, int linea, int columna) {
        this.mensaje = mensaje;
        this.linea = linea;
        this.columna = columna;
    }

    public String getMensaje() {
        return mensaje;
    }

    public int getLinea() {
        return linea;
    }

    public int getColumna() {
        return columna;
    }

    @Override
    public String toString() {
        return linea + ":" + columna + " " + mensaje;
    }
}
