package cunoc.compi2.c3d_resistance.ast.expresion;

import cunoc.compi2.c3d_resistance.ast.Nodo;

public class Binaria extends Nodo {

    private final Nodo izquierda;
    private final String operador;
    private final Nodo derecha;

    public Binaria(Nodo izquierda, String operador, Nodo derecha, int linea, int columna) {
        super(linea, columna);
        this.izquierda = izquierda;
        this.operador = operador;
        this.derecha = derecha;
    }

    public Nodo getIzquierda() {
        return izquierda;
    }

    public String getOperador() {
        return operador;
    }

    public Nodo getDerecha() {
        return derecha;
    }
}
