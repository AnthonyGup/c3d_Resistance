package cunoc.compi2.c3d_resistance.ast.sentencia;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;
import java.util.List;

public class Imprimir extends Nodo {

    private final List<Nodo> expresiones;

    public Imprimir(List<Nodo> expresiones, int linea, int columna) {
        super(linea, columna);
        this.expresiones = List.copyOf(expresiones);
    }

    public List<Nodo> getExpresiones() {
        return expresiones;
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        for (Nodo expresion : expresiones) {
            expresion.analizar(ctx);
        }
        return TipoSemantico.de(Tipo.VOID);
    }
}
