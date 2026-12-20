package cunoc.compi2.c3d_resistance.semantico;

public class ErrorSemantico {

    private final String mensaje;
    private final int linea;
    private final int columna;
    private final String archivo;

    public ErrorSemantico(String mensaje, int linea, int columna) {
        this(mensaje, linea, columna, "-");
    }

    public ErrorSemantico(String mensaje, int linea, int columna, String archivo) {
        this.mensaje = mensaje;
        this.linea = linea;
        this.columna = columna;
        this.archivo = archivo;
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

    public String getArchivo() {
        return archivo;
    }

    @Override
    public String toString() {
        return archivo + ":" + linea + ":" + columna + " " + mensaje;
    }
}
