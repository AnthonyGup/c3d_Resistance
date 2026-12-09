package cunoc.compi2.c3d_resistance.ast.sentencia;

import cunoc.compi2.c3d_resistance.ast.Nodo;

import java.util.List;

public class Seleccion extends Nodo {

    private final Nodo expresion;
    private final List<Caso> casos;

    public Seleccion(int linea, int columna, Nodo expresion, List<Caso> casos) {
        super(linea, columna);
        this.expresion = expresion;
        this.casos = casos;
    }

    public Nodo getExpresion() {
        return expresion;
    }

    public List<Caso> getCasos() {
        return casos;
    }
}
