package cunoc.compi2.c3d_resistance.ast.sentencia;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.expresion.Acceso;

public class Asignacion extends Nodo {

    private final Acceso objetivo;
    private final Nodo valor;

    public Asignacion(Acceso objetivo, Nodo valor, int linea, int columna) {
        super(linea, columna);
        this.objetivo = objetivo;
        this.valor = valor;
    }

    public Acceso getObjetivo() {
        return objetivo;
    }

    public Nodo getValor() {
        return valor;
    }
}
