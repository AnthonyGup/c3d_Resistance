package cunoc.compi2.c3d_resistance.errores;

public class ErrorCompilacion {

    private final TipoError tipo;
    private final String mensaje;
    private final int linea;
    private final int columna;
    private final String archivo;

    public ErrorCompilacion(TipoError tipo, String mensaje, int linea, int columna) {
        this(tipo, mensaje, linea, columna, "-");
    }

    public ErrorCompilacion(TipoError tipo, String mensaje, int linea, int columna, String archivo) {
        this.tipo = tipo;
        this.mensaje = mensaje;
        this.linea = linea;
        this.columna = columna;
        this.archivo = archivo;
    }

    public TipoError getTipo() {
        return tipo;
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
        return tipo + " " + archivo + " (" + linea + ":" + columna + ") " + mensaje;
    }
}
