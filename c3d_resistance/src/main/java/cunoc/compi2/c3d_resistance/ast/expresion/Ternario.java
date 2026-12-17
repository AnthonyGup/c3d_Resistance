package cunoc.compi2.c3d_resistance.ast.expresion;

import cunoc.compi2.c3d_resistance.ast.Nodo;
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
}
