package cunoc.compi2.c3d_resistance.ast.nodos;

import cunoc.compi2.c3d_resistance.ast.Tipo;

public abstract class Nodo {

    protected final int linea;
    protected final int columna;

    protected Nodo(int linea, int columna) {
        this.linea = linea;
        this.columna = columna;
    }

    public abstract Tipo analizar(Contexto ctx);
    public abstract Resultado analizar(GeneradorC3D gen);

}
