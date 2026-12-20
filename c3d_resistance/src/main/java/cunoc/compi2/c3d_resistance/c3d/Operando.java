package cunoc.compi2.c3d_resistance.c3d;

public class Operando {

    private final TipoOperando tipo;
    private final String valor;

    public Operando(TipoOperando tipo, String valor) {
        this.tipo = tipo;
        this.valor = valor;
    }

    public TipoOperando getTipo() {
        return tipo;
    }

    public String getValor() {
        return valor;
    }

    @Override
    public String toString() {
        return valor;
    }
}
