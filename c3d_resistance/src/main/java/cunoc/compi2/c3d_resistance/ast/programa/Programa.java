package cunoc.compi2.c3d_resistance.ast.programa;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;

import java.util.List;

public class Programa extends Nodo {

    private final List<Nodo> sentencias;

    public Programa(List<Nodo> sentencias, int linea, int columna) {
        super(linea, columna);
        this.sentencias = List.copyOf(sentencias);
    }

    public List<Nodo> getSentencias() {
        return sentencias;
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        for (Nodo nodo : sentencias) {
            nodo.analizar(ctx);
        }
        return TipoSemantico.de(Tipo.VOID);
    }
}
