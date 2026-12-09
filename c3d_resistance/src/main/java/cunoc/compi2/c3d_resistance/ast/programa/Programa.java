package cunoc.compi2.c3d_resistance.ast.programa;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import java.util.List;

public class Programa extends Nodo {

    private final List<Nodo> sentencias;

    public Programa(List<Nodo> sentencias, int linea, int columna) {
        super(linea, columna);
        this.sentencias = List.copyOf(sentencias);
    }

    public List<Nodo> getSentencias() {
        return sentencias;
    }
}
