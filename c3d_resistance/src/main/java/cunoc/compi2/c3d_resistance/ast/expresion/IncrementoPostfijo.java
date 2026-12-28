package cunoc.compi2.c3d_resistance.ast.expresion;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.c3d.ContextoC3D;
import cunoc.compi2.c3d_resistance.c3d.Operando;
import cunoc.compi2.c3d_resistance.c3d.ResultadoC3D;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;
import cunoc.compi2.c3d_resistance.semantico.helpers.CompatibilidadTipos;

public class IncrementoPostfijo extends Nodo {

    private final Acceso objetivo;
    private final boolean incremento;

    public IncrementoPostfijo(Acceso objetivo, boolean incremento, int linea, int columna) {
        super(linea, columna);
        this.objetivo = objetivo;
        this.incremento = incremento;
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        TipoSemantico tipoObjetivo = objetivo.analizar(ctx);
        String operador = incremento ? "++" : "--";
        if (!objetivo.esLValue()) {
            ctx.reportar("El operador '" + operador + "' requiere una variable asignable", getLinea(), getColumna());
            return null;
        }
        if (tipoObjetivo == null) {
            return null;
        }
        if (!CompatibilidadTipos.esNumerico(tipoObjetivo)) {
            ctx.reportar("El operador '" + operador + "' requiere un operando numerico", getLinea(), getColumna());
            return null;
        }
        return tipoObjetivo;
    }

    @Override
    public ResultadoC3D generar(ContextoC3D ctx) {
            Acceso.Destino destino = objetivo.resolverDestino(ctx);
            if (destino == null) {
            return null;
        }
            ResultadoC3D actual = destino.leer(ctx);
        Operando original = ctx.nuevoTemporal();
            ctx.emitir("=", actual.getLugar(), null, original);
        Operando actualizado = ctx.nuevoTemporal();
            ctx.emitir(incremento ? "+" : "-", original, ctx.literal("1"), actualizado);
            destino.escribir(ctx, actualizado);
        return new ResultadoC3D(original, destino.getTipo());
    }

    public Acceso getObjetivo() {
        return objetivo;
    }

    public boolean esIncremento() {
        return incremento;
    }
}
