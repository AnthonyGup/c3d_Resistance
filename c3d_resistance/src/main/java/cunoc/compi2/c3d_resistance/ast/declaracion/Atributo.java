package cunoc.compi2.c3d_resistance.ast.declaracion;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;

public class Atributo extends Nodo {

    private final String visibilidad;
    private final Tipo tipo;
    private final String nombreTipo;
    private final int dimensiones;
    private final String nombre;
    private final Nodo inicializador;

    public Atributo(String visibilidad, Tipo tipo, String nombreTipo, int dimensiones, String nombre, Nodo inicializador, int linea, int columna) {
        super(linea, columna);
        this.visibilidad = visibilidad;
        this.tipo = tipo;
        this.nombreTipo = nombreTipo;
        this.dimensiones = dimensiones;
        this.nombre = nombre;
        this.inicializador = inicializador;
    }

    public String getVisibilidad() {
        return visibilidad;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public String getNombreTipo() {
        return nombreTipo;
    }

    public int getDimensiones() {
        return dimensiones;
    }

    public String getNombre() {
        return nombre;
    }

    public Nodo getInicializador() {
        return inicializador;
    }
}
