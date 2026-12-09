package cunoc.compi2.c3d_resistance.ast.sentencia;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.programa.Bloque;

public class Para extends Nodo {

    private final Nodo inicializador;
    private final Nodo condicion;
    private final Nodo paso;
    private final Bloque bloque;

    public Para(Nodo inicializador, Nodo condicion, Nodo paso, Bloque bloque, int linea, int columna) {
        super(linea, columna);
        this.inicializador = inicializador;
        this.condicion = condicion;
        this.paso = paso;
        this.bloque = bloque;
    }

    public Nodo getInicializador() {
        return inicializador;
    }

    public Nodo getCondicion() {
        return condicion;
    }

    public Nodo getPaso() {
        return paso;
    }

    public Bloque getBloque() {
        return bloque;
    }
}
