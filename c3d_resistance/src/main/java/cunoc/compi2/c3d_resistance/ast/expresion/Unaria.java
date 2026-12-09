package cunoc.compi2.c3d_resistance.ast.expresion;

import cunoc.compi2.c3d_resistance.ast.Nodo;

public class Unaria extends Nodo {

    private final String operador;
    private final Nodo expresion;

    public Unaria(String operador, Nodo expresion, int linea, int columna) {
        super(linea, columna);
        this.operador = operador;
        this.expresion = expresion;
    }

    public String getOperador() {
        return operador;
    }

    public Nodo getExpresion() {
        return expresion;
    }
}
