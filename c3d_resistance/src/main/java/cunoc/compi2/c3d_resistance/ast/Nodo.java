package cunoc.compi2.c3d_resistance.ast;

import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;

public abstract class Nodo {

    private final int linea;
    private final int columna;

    protected Nodo(int linea, int columna) {
        this.linea = linea;
        this.columna = columna;
    }

    public abstract TipoSemantico analizar(ContextoSemantico ctx);

    public int getLinea() {
        return linea;
    }

    public int getColumna() {
        return columna;
    }
}
