package cunoc.compi2.c3d_resistance.ast.expresion;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import java.util.List;

public class NuevoArreglo extends Nodo {

    private final Tipo tipoElemento;
    private final String nombreTipo;
    private final List<Nodo> dimensiones;

    public NuevoArreglo(Tipo tipoElemento, String nombreTipo, List<Nodo> dimensiones, int linea, int columna) {
        super(linea, columna);
        this.tipoElemento = tipoElemento;
        this.nombreTipo = nombreTipo;
        this.dimensiones = List.copyOf(dimensiones);
    }

    public Tipo getTipoElemento() {
        return tipoElemento;
    }

    public String getNombreTipo() {
        return nombreTipo;
    }

    public List<Nodo> getDimensiones() {
        return dimensiones;
    }
}
