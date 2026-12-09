package cunoc.compi2.c3d_resistance.ast.sentencia;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import java.util.List;

public class Imprimir extends Nodo {

    private final List<Nodo> expresiones;

    public Imprimir(List<Nodo> expresiones, int linea, int columna) {
        super(linea, columna);
        this.expresiones = List.copyOf(expresiones);
    }

    public List<Nodo> getExpresiones() {
        return expresiones;
    }
}
