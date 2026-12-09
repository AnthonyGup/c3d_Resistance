package cunoc.compi2.c3d_resistance.ast.expresion;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import java.util.List;

public class ArregloLiteral extends Nodo {

    private final List<Nodo> valores;

    public ArregloLiteral(List<Nodo> valores, int linea, int columna) {
        super(linea, columna);
        this.valores = List.copyOf(valores);
    }

    public List<Nodo> getValores() {
        return valores;
    }
}
