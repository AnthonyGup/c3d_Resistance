package cunoc.compi2.c3d_resistance.ast;

public abstract class Nodo {

    private final int linea;
    private final int columna;

    protected Nodo(int linea, int columna) {
        this.linea = linea;
        this.columna = columna;
    }

    public int getLinea() {
        return linea;
    }

    public int getColumna() {
        return columna;
    }
}
