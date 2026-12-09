package cunoc.compi2.c3d_resistance.ast.sentencia;

import cunoc.compi2.c3d_resistance.ast.Nodo;

public class Retorno extends Nodo {

    private final Nodo expresion;

    protected Retorno(Nodo expresion, int linea, int columna) {
        super(linea, columna);
        this.expresion = expresion;
    }

    public Nodo getExpresion() {
        return expresion;
    }
}
