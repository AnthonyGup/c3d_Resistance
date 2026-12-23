package cunoc.compi2.c3d_resistance.ast.expresion;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.c3d.ContextoC3D;
import cunoc.compi2.c3d_resistance.c3d.Operando;
import cunoc.compi2.c3d_resistance.c3d.ResultadoC3D;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;
import cunoc.compi2.c3d_resistance.semantico.helpers.CompatibilidadTipos;

public class Ternario extends Nodo {

    private final Nodo condicion;
    private final Nodo verdadero;
    private final Nodo falso;

    public Ternario(Nodo condicion, Nodo verdadero, Nodo falso, int linea, int columna) {
        super(linea, columna);
        this.condicion = condicion;
        this.verdadero = verdadero;
        this.falso = falso;
    }

    public Nodo getCondicion() {
        return condicion;
    }

    public Nodo getVerdadero() {
        return verdadero;
    }

    public Nodo getFalso() {
        return falso;
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        TipoSemantico tipoCondicion = condicion.analizar(ctx);
        TipoSemantico tipoVerdadero = verdadero.analizar(ctx);
        TipoSemantico tipoFalso = falso.analizar(ctx);
        if (tipoCondicion == null) {
            return null;
        }
        if (!CompatibilidadTipos.esBooleano(tipoCondicion)) {
            ctx.reportar("La condicion del operador ternario debe ser booleana", getLinea(), getColumna());
            return null;
        }
        if (tipoVerdadero == null || tipoFalso == null) {
            return null;
        }
        if (CompatibilidadTipos.esAsignable(tipoVerdadero, tipoFalso, ctx.getTablaTipos())) {
            return tipoVerdadero;
        }
        if(CompatibilidadTipos.esAsignable(tipoFalso, tipoVerdadero, ctx.getTablaTipos())) {
            return tipoFalso;
        }
        ctx.reportar("Las ramas del operador ternario deben tener tipos compatibles", getLinea(), getColumna());
        return null;
    }

    @Override
    public ResultadoC3D generar(ContextoC3D ctx) {
        ResultadoC3D condicionResultado = condicion.generar(ctx);
        if (condicionResultado == null || condicionResultado.getLugar() == null) {
            return null;
        }
        String etiquetaFalso = ctx.nuevaEtiqueta();
        String etiquetaFin = ctx.nuevaEtiqueta();
        Operando temporal = ctx.nuevoTemporal();
        ctx.emitir("if_false", condicionResultado.getLugar(), null, ctx.etiqueta(etiquetaFalso));
        ResultadoC3D valorVerdadero = verdadero.generar(ctx);
        if (valorVerdadero == null || valorVerdadero.getLugar() == null) {
            return null;
        }
        ctx.emitir("=", valorVerdadero.getLugar(), null, temporal);
        ctx.emitir("goto", null, null, ctx.etiqueta(etiquetaFin));
        ctx.emitir("label", null, null, ctx.etiqueta(etiquetaFalso));
        ResultadoC3D valorFalso = falso.generar(ctx);
        if (valorFalso == null || valorFalso.getLugar() == null) {
            return null;
        }
        ctx.emitir("=", valorFalso.getLugar(), null, temporal);
        ctx.emitir("label", null, null, ctx.etiqueta(etiquetaFin));
        TipoSemantico tipo = valorVerdadero.getTipo() != null ? valorVerdadero.getTipo() : valorFalso.getTipo();
        return new ResultadoC3D(temporal, tipo);
    }
}
