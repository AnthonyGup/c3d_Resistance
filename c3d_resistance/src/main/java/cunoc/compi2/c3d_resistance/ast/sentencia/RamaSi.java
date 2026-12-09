package cunoc.compi2.c3d_resistance.ast.sentencia;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.programa.Bloque;

public class RamaSi extends Nodo {

    private final Nodo condicion;
    private final Bloque bloque;

    public RamaSi(Nodo condicion, Bloque bloque, int linea, int columna) {
        super(linea, columna);
        this.condicion = condicion;
        this.bloque = bloque;
    }

    public Nodo getCondicion() {
        return condicion;
    }

    public Bloque getBloque() {
        return bloque;
    }

    public boolean esElse() {
        return condicion == null;
    }
}
