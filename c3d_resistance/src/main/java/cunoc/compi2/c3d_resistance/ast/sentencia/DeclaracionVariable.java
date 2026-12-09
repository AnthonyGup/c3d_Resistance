package cunoc.compi2.c3d_resistance.ast.sentencia;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.ast.expresion.Acceso;

import java.util.List;

public class DeclaracionVariable extends Nodo {

    private final String nombre;
    private final Tipo tipo;
    private final String nombreTipo;
    private final Nodo inicializador;
    private final List<Nodo> dimensiones;

    public DeclaracionVariable(String nombre, Tipo tipo, String nombreTipo, Nodo inicializador, int linea, int columna, List<Nodo> dim) {
        super(linea, columna);
        this.nombre = nombre;
        this.tipo = tipo;
        this.nombreTipo = nombreTipo;
        this.inicializador = inicializador;
        this.dimensiones = List.copyOf(dim);
    }

    public DeclaracionVariable(String nombre, Tipo tipo, String nombreTipo, Nodo inicializador, int linea, int columna) {
        super(linea, columna);
        this.nombre = nombre;
        this.tipo = tipo;
        this.nombreTipo = nombreTipo;
        this.inicializador = inicializador;
        dimensiones = List.of();
    }

    public String getNombre() {
        return nombre;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public String getNombreTipo() {
        return nombreTipo;
    }

    public Nodo getInicializador() {
        return inicializador;
    }

    public List<Nodo> getDimensiones() {
        return dimensiones;
    }
}
