package cunoc.compi2.c3d_resistance.ast.expresion;

import cunoc.compi2.c3d_resistance.ast.Nodo;

public class IncrementoPostfijo extends Nodo {

    private final Acceso objetivo;
    private final boolean incremento;

    public IncrementoPostfijo(Acceso objetivo, boolean incremento, int linea, int columna) {
        super(linea, columna);
        this.objetivo = objetivo;
        this.incremento = incremento;
    }

    public Acceso getObjetivo() {
        return objetivo;
    }

    public boolean esIncremento() {
        return incremento;
    }
}
