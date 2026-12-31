package cunoc.compi2.c3d_resistance.ast.programa;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.c3d.ContextoC3D;
import cunoc.compi2.c3d_resistance.c3d.ResultadoC3D;
import cunoc.compi2.c3d_resistance.semantico.AnalizadorFlujo;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;

import java.util.List;

public class Bloque extends Nodo {

    private final List<Nodo> sentencias;
    private AnalizadorFlujo.ResultadoFlujo flujoSalida = AnalizadorFlujo.evaluarLista(List.of());

    public Bloque(List<Nodo> sentencias, int linea, int columna) {
        super(linea, columna);
        this.sentencias = List.copyOf(sentencias);
    }

    public List<Nodo> getSentencias() {
        return sentencias;
    }

    public AnalizadorFlujo.ResultadoFlujo getFlujoSalida() {
        return flujoSalida;
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        flujoSalida = AnalizadorFlujo.analizarBloque(this, ctx);
        ctx.getTablaSimbolos().abrirAmbito("bloque");
        for (Nodo nodo : sentencias) {
            nodo.analizar(ctx);
        }
        ctx.getTablaSimbolos().cerrarAmbito();
        return TipoSemantico.de(Tipo.VOID);
    }

    @Override
    public ResultadoC3D generar(ContextoC3D ctx) {
        for (Nodo nodo : sentencias) {
            nodo.generar(ctx);
        }
        return null;
    }
}
