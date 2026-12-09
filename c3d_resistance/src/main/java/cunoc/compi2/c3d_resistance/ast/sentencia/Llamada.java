package cunoc.compi2.c3d_resistance.ast.sentencia;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.expresion.Acceso;

public class Llamada extends Nodo {

    private final Acceso acceso;

    public Llamada(Acceso acceso, int linea, int columna) {
        super(linea, columna);
        this.acceso = acceso;
    }

    public Acceso getAcceso() {
        return acceso;
    }
}
