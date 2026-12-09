package cunoc.compi2.c3d_resistance.ast.expresion;

import cunoc.compi2.c3d_resistance.ast.Nodo;

public class Ternario extends Nodo {

    private final Nodo condicion;
    private final Nodo verdadero;
    private final Nodo falso;

    public Ternario(Nodo condicion, Nodo verdadero, Nodo falso, int linea, int columna) {
        super(linea, columna);
        this.condicion = condicion;
        this.verdadero = verdadero;
        this.falso = falso;
    }

    public Nodo getCondicion() {
        return condicion;
    }

    public Nodo getVerdadero() {
        return verdadero;
    }

    public Nodo getFalso() {
        return falso;
    }
}
