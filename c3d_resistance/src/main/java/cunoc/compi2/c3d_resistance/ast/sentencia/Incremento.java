package cunoc.compi2.c3d_resistance.ast.sentencia;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.ast.expresion.Acceso;
import cunoc.compi2.c3d_resistance.c3d.ContextoC3D;
import cunoc.compi2.c3d_resistance.c3d.Operando;
import cunoc.compi2.c3d_resistance.c3d.ResultadoC3D;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;
import cunoc.compi2.c3d_resistance.semantico.helpers.CompatibilidadTipos;

public class Incremento extends Nodo {

    private final Acceso objetivo;

    public Incremento(Acceso objetivo, int linea, int columna) {
        super(linea, columna);
        this.objetivo = objetivo;
    }

    public Acceso getObjetivo() {
        return objetivo;
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        TipoSemantico tipoObjetivo = objetivo.analizar(ctx);
        if (!objetivo.esLValue()) {
            ctx.reportar("El operador '++' requiere una variable asignable", getLinea(), getColumna());
            return TipoSemantico.de(Tipo.VOID);
        }
        if (tipoObjetivo == null) {
            return TipoSemantico.de(Tipo.VOID);
        }
        if (!CompatibilidadTipos.esNumerico(tipoObjetivo)) {
            ctx.reportar("El operador '++' requiere un operando numerico", getLinea(), getColumna());
        }
        return TipoSemantico.de(Tipo.VOID);
    }

    @Override
    public ResultadoC3D generar(ContextoC3D ctx) {
            Acceso.Destino destino = objetivo.resolverDestino(ctx);
            if (destino == null) {
            return null;
        }
            Operando actual = destino.leer(ctx).getLugar();
            Operando nuevo = ctx.nuevoTemporal();
            ctx.emitir("+", actual, ctx.literal("1"), nuevo);
            destino.escribir(ctx, nuevo);
        return null;
    }
}
