package cunoc.compi2.c3d_resistance.ast.sentencia;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.ast.programa.Bloque;
import cunoc.compi2.c3d_resistance.c3d.ContextoC3D;
import cunoc.compi2.c3d_resistance.c3d.ResultadoC3D;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;
import cunoc.compi2.c3d_resistance.semantico.helpers.CompatibilidadTipos;

public class HacerMientras extends Nodo {

    private final Bloque bloque;
    private final Nodo condicion;

    public HacerMientras(Bloque bloque, Nodo condicion, int linea, int columna) {
        super(linea, columna);
        this.bloque = bloque;
        this.condicion = condicion;
    }

    public Bloque getBloque() {
        return bloque;
    }

    public Nodo getCondicion() {
        return condicion;
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        ctx.entrarCiclo();
        bloque.analizar(ctx);
        TipoSemantico tipoCondicion = condicion.analizar(ctx);
        ctx.salirCiclo();
        if (tipoCondicion != null && !CompatibilidadTipos.esBooleano(tipoCondicion)) {
            ctx.reportar("La condicion debe ser booleana", getLinea(), getColumna());
        }
        return TipoSemantico.de(Tipo.VOID);
    }

    @Override
    public ResultadoC3D generar(ContextoC3D ctx) {
        String etiquetaInicio = ctx.nuevaEtiqueta();
        String etiquetaFin = ctx.nuevaEtiqueta();
        ctx.emitir("label", null, null, ctx.etiqueta(etiquetaInicio));
        ctx.entrarCiclo(etiquetaInicio, etiquetaFin);
        bloque.generar(ctx);
        ctx.salirCiclo();
        ResultadoC3D condicionResultado = condicion.generar(ctx);
        if (condicionResultado == null || condicionResultado.getLugar() == null) {
            return null;
        }
        ctx.emitir("if_true", condicionResultado.getLugar(), null, ctx.etiqueta(etiquetaInicio));
        ctx.emitir("label", null, null, ctx.etiqueta(etiquetaFin));
        return null;
    }
}
