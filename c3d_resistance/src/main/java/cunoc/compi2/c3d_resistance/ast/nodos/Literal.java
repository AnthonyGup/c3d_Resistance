package cunoc.compi2.c3d_resistance.ast.nodos;

import cunoc.compi2.c3d_resistance.ast.Tipo;

public class Literal extends Nodo {

    private final Tipo tipo;
    private final String valor;

    public Literal(Tipo tipo, String valor, int linea, int columna) {
        super(linea, columna);
        this.tipo = tipo;
        this.valor = valor;
    }

    public Tipo getTipo() {
        return tipo;
    }
    public String getValor() {
        return valor;
    }

    @Override
    public Tipo analizar(Contexto ctx) {
        return null;
    }

    @Override
    public Resultado analizar(GeneradorC3D gen) {
        return null;
    }
}
