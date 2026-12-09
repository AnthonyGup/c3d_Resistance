package cunoc.compi2.c3d_resistance.ast.declaracion;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;

public class Parametro extends Nodo {

    private final String nombre;
    private final Tipo tipo;
    private final String nombreTipo;
    private final boolean porReferencia;
    private final boolean esArreglo;

    public Parametro(int linea, int columna, String nombre, Tipo tipo, String nombreTipo, boolean porReferencia, boolean esArreglo) {
        super(linea, columna);
        this.nombre = nombre;
        this.tipo = tipo;
        this.nombreTipo = nombreTipo;
        this.porReferencia = porReferencia;
        this.esArreglo = esArreglo;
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
    public Boolean esPorReferencia() {
        return porReferencia;
    }
    public boolean esArreglo() {
        return esArreglo;
    }
}
