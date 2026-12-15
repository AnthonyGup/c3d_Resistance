package cunoc.compi2.c3d_resistance.semantico;

import cunoc.compi2.c3d_resistance.ast.Tipo;

public class TipoSemantico {
    private final Tipo tipo;
    private final String nombreTipo;
    private final int dimensiones;

    public TipoSemantico(Tipo tipo, String nombreTipo, int dimensiones) {
        this.tipo = tipo;
        this.nombreTipo = nombreTipo;
        this.dimensiones = dimensiones;
    }

    public static TipoSemantico de(Tipo tipo) {
        return new TipoSemantico(tipo, null, 0);
    }

    public static TipoSemantico struct(String nombreTipo) {
        return new TipoSemantico(Tipo.STRUCT, nombreTipo, 0);
    }

    public static TipoSemantico arreglo(Tipo tipoElemento, String nombreTipo, int dimensiones) {
        return new TipoSemantico(tipoElemento, nombreTipo, dimensiones);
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

    public boolean esArreglo() {
        return dimensiones > 0;
    }
}
