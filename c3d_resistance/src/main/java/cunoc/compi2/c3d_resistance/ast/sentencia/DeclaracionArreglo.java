package cunoc.compi2.c3d_resistance.ast.sentencia;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import java.util.List;

public class DeclaracionArreglo extends Nodo {

    private final String nombre;
    private final int tamano;
    private final Tipo tipoElemento;
    private final String nombreTipo;
    private final List<Nodo> inicializadores;

    public DeclaracionArreglo(String nombre, int tamano, Tipo tipoElemento, String nombreTipo, List<Nodo> inicializadores, int linea, int columna) {
        super(linea, columna);
        this.nombre = nombre;
        this.tamano = tamano;
        this.tipoElemento = tipoElemento;
        this.nombreTipo = nombreTipo;
        this.inicializadores = List.copyOf(inicializadores);
    }

    public String getNombre() {
        return nombre;
    }

    public int getTamano() {
        return tamano;
    }

    public Tipo getTipoElemento() {
        return tipoElemento;
    }

    public String getNombreTipo() {
        return nombreTipo;
    }

    public List<Nodo> getInicializadores() {
        return inicializadores;
    }
}
