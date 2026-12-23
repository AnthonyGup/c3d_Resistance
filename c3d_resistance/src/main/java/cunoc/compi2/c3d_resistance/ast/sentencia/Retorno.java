package cunoc.compi2.c3d_resistance.ast.sentencia;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.c3d.ContextoC3D;
import cunoc.compi2.c3d_resistance.c3d.ResultadoC3D;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;
import cunoc.compi2.c3d_resistance.semantico.helpers.CompatibilidadTipos;

public class Retorno extends Nodo {

    private final Nodo expresion;

    public Retorno(Nodo expresion, int linea, int columna) {
        super(linea, columna);
        this.expresion = expresion;
    }

    public Nodo getExpresion() {
        return expresion;
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        if (!ctx.estaEnFuncion()) {
            if (expresion != null) {
                expresion.analizar(ctx);
            }
            ctx.reportar("La sentencia 'retornar' solo puede usarse dentro de una funcion o metodo", getLinea(), getColumna());
            return TipoSemantico.de(Tipo.VOID);
        }
        ctx.registrarRetorno();
        TipoSemantico tipoRetorno = ctx.getTipoRetornoActual();
        if (expresion == null) {
            if (tipoRetorno != null && tipoRetorno.getTipo() != Tipo.VOID) {
                ctx.reportar("La funcion debe retornar un valor", getLinea(), getColumna());
            }
            return TipoSemantico.de(Tipo.VOID);
        }
        TipoSemantico tipoExpresion = expresion.analizar(ctx);
        if (tipoRetorno == null) {
            return TipoSemantico.de(Tipo.VOID);
        }
        if (tipoRetorno.getTipo() == Tipo.VOID) {
            ctx.reportar("La funcion no debe retornar un valor", getLinea(), getColumna());
            return TipoSemantico.de(Tipo.VOID);
        }
        if (tipoExpresion != null) {
            if (!CompatibilidadTipos.esAsignable(tipoRetorno, tipoExpresion, ctx.getTablaTipos())) {
                ctx.reportar("El valor retornado no es compatible con el tipo de retorno", getLinea(), getColumna());
            }
        }
        return TipoSemantico.de(Tipo.VOID);
    }

    @Override
    public ResultadoC3D generar(ContextoC3D ctx) {
        if (expresion == null) {
            ctx.emitir("ret", null, null, null);
            return null;
        }
        ResultadoC3D valor = expresion.generar(ctx);
        if (valor == null || valor.getLugar() == null) {
            ctx.emitir("ret", null, null, null);
            return null;
        }
        ctx.emitir("ret", valor.getLugar(), null, null);
        return null;
    }
}
