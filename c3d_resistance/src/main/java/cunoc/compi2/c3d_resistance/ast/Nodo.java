package cunoc.compi2.c3d_resistance.ast;

import cunoc.compi2.c3d_resistance.c3d.ContextoC3D;
import cunoc.compi2.c3d_resistance.c3d.ResultadoC3D;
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

    public ResultadoC3D generar(ContextoC3D ctx) {
        return null;
    }

    public int getLinea() {
        return linea;
    }

    public int getColumna() {
        return columna;
    }
}
