package cunoc.compi2.c3d_resistance.ast.sentencia;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.programa.Bloque;

public class Caso extends Nodo {

    private final Nodo valor;
    private final Bloque bloque;

    public Caso(Nodo valor, Bloque bloque, int linea, int columna) {
        super(linea, columna);
        this.valor = valor;
        this.bloque = bloque;
    }

    public Nodo getValor() {
        return valor;
    }

    public Bloque getBloque() {
        return bloque;
    }

    public boolean esDefecto() {
        return valor == null;
    }

}
