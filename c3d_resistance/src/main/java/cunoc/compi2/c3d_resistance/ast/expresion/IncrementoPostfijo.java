package cunoc.compi2.c3d_resistance.ast.expresion;

import cunoc.compi2.c3d_resistance.ast.Nodo;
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

    public Acceso getObjetivo() {
        return objetivo;
    }

    public boolean esIncremento() {
        return incremento;
    }
}
