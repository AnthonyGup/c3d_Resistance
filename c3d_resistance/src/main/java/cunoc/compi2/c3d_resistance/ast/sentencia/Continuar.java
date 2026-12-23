package cunoc.compi2.c3d_resistance.ast.sentencia;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.c3d.ContextoC3D;
import cunoc.compi2.c3d_resistance.c3d.ResultadoC3D;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;

public class Continuar extends Nodo {

    public Continuar(int linea, int columna) {
        super(linea, columna);
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        if (!ctx.estaEnCiclo()) {
            ctx.reportar("La sentencia 'continuar' solo puede usarse dentro de un ciclo", getLinea(), getColumna());
        }
        return TipoSemantico.de(Tipo.VOID);
    }

    @Override
    public ResultadoC3D generar(ContextoC3D ctx) {
        String etiquetaInicio = ctx.getEtiquetaInicioCiclo();
        if (etiquetaInicio == null) {
            return null;
        }
        ctx.emitir("goto", null, null, ctx.etiqueta(etiquetaInicio));
        return null;
    }
}
