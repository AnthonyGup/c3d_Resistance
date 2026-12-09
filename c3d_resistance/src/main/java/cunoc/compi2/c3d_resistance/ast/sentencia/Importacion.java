package cunoc.compi2.c3d_resistance.ast.sentencia;

import cunoc.compi2.c3d_resistance.ast.Nodo;

public class Importacion extends Nodo {

    private final String ruta;

    public Importacion(String ruta, int linea, int columna) {
        super(linea, columna);
        this.ruta = ruta;
    }

    public String getRuta() {
        return ruta;
    }
}
