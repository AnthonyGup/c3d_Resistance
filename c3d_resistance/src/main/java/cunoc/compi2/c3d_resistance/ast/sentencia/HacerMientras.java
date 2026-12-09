package cunoc.compi2.c3d_resistance.ast.sentencia;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.programa.Bloque;

public class HacerMientras extends Nodo {

    private final Bloque bloque;
    private final Nodo condicion;

    public HacerMientras(Bloque bloque, Nodo condicion, int linea, int columna) {
        super(linea, columna);
        this.bloque = bloque;
        this.condicion = condicion;
    }

    public Bloque getBloque() {
        return bloque;
    }

    public Nodo getCondicion() {
        return condicion;
    }
}
