package cunoc.compi2.c3d_resistance.ast.sentencia;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.programa.Bloque;
import java.util.List;

public class Si extends Nodo {

    private final Nodo condicion;
    private final Bloque bloqueSi;
    private final List<RamaSi> ramas;

    public Si(Nodo condicion, Bloque bloqueSi, List<RamaSi> ramas, int linea, int columna) {
        super(linea, columna);
        this.condicion = condicion;
        this.bloqueSi = bloqueSi;
        this.ramas = List.copyOf(ramas);
    }

    public Nodo getCondicion() {
        return condicion;
    }

    public Bloque getBloqueSi() {
        return bloqueSi;
    }

    public List<RamaSi> getRamas() {
        return ramas;
    }
}
