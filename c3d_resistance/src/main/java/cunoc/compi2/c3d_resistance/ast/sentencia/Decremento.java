package cunoc.compi2.c3d_resistance.ast.sentencia;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.expresion.Acceso;

public class Decremento extends Nodo {

    private final Acceso objetivo;

    public Decremento(Acceso objetivo, int linea, int columna) {
        super(linea, columna);
        this.objetivo = objetivo;
    }

    public Acceso getObjetivo() {
        return objetivo;
    }
}
