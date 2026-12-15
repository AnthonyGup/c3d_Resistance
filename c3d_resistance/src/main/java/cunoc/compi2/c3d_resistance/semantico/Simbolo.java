package cunoc.compi2.c3d_resistance.semantico;

import cunoc.compi2.c3d_resistance.ast.Tipo;

public class Simbolo {

    private final String nombre;
    private final Tipo tipo;
    private final String nombreTipo;
    private final CategoriaSimbolo categoria;
    private final int dimensiones;
    private final int linea;
    private final int columna;

    public Simbolo(String nombre, Tipo tipo, String nombreTipo, CategoriaSimbolo categoria, int dimensiones, int linea, int columna) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.nombreTipo = nombreTipo;
        this.categoria = categoria;
        this.dimensiones = dimensiones;
        this.linea = linea;
        this.columna = columna;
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

    public CategoriaSimbolo getCategoria() {
        return categoria;
    }

    public int getDimensiones() {
        return dimensiones;
    }

    public int getLinea() {
        return linea;
    }

    public int getColumna() {
        return columna;
    }
}
