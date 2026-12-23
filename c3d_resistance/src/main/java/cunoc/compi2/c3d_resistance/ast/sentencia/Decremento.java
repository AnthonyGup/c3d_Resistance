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

public class Decremento extends Nodo {

    private final Acceso objetivo;

    public Decremento(Acceso objetivo, int linea, int columna) {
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
            ctx.reportar("El operador '--' requiere una variable asignable", getLinea(), getColumna());
            return TipoSemantico.de(Tipo.VOID);
        }
        if (tipoObjetivo == null) {
            return TipoSemantico.de(Tipo.VOID);
        }
        if (!CompatibilidadTipos.esNumerico(tipoObjetivo)) {
            ctx.reportar("El operador '--' requiere un operando numerico", getLinea(), getColumna());
        }
        return TipoSemantico.de(Tipo.VOID);
    }

    @Override
    public ResultadoC3D generar(ContextoC3D ctx) {
        if (objetivo.esIndiceSimple()) {
            Operando base = ctx.direccionVariable(objetivo.getNombre());
            ResultadoC3D indice = objetivo.getIndiceSimple().generar(ctx);
            if (indice == null || indice.getLugar() == null) {
                return null;
            }
            Operando dirBase = ctx.nuevoTemporal();
            ctx.emitir("=", base, null, dirBase);
            Operando actual = ctx.nuevoTemporal();
            ctx.emitir("=[]", dirBase, indice.getLugar(), actual);
            Operando nuevo = ctx.nuevoTemporal();
            ctx.emitir("-", actual, ctx.literal("1"), nuevo);
            ctx.emitir("[]=", nuevo, indice.getLugar(), dirBase);
            return null;
        }
        if (objetivo.esCampoSimple()) {
            Operando base;
            if (objetivo.getNombre().equals("this")) {
                base = ctx.direccionVariable("this");
            } else {
                base = ctx.direccionVariable(objetivo.getNombre());
            }
            Operando actual = ctx.nuevoTemporal();
            ctx.emitir("get", base, ctx.literal(objetivo.getSufijos().get(0).getNombreCampo()), actual);
            Operando nuevo = ctx.nuevoTemporal();
            ctx.emitir("-", actual, ctx.literal("1"), nuevo);
            ctx.emitir("set", base, ctx.literal(objetivo.getSufijos().get(0).getNombreCampo()), nuevo);
            return null;
        }
        if (objetivo.esIndiceEncadenado()) {
            ResultadoC3D dirBase = objetivo.generarDireccionBaseEncadenado(ctx);
            if (dirBase == null || dirBase.getLugar() == null) {
                return null;
            }
            ResultadoC3D indiceUltimo = objetivo.getUltimoIndice().generar(ctx);
            if (indiceUltimo == null || indiceUltimo.getLugar() == null) {
                return null;
            }
            Operando actual = ctx.nuevoTemporal();
            ctx.emitir("=[]", dirBase.getLugar(), indiceUltimo.getLugar(), actual);
            Operando nuevo = ctx.nuevoTemporal();
            ctx.emitir("-", actual, ctx.literal("1"), nuevo);
            ctx.emitir("[]=", nuevo, indiceUltimo.getLugar(), dirBase.getLugar());
            return null;
        }
        ResultadoC3D destino = objetivo.generar(ctx);
        if (destino == null || destino.getLugar() == null) {
            return null;
        }
        Operando temporal = ctx.nuevoTemporal();
        ctx.emitir("-", destino.getLugar(), ctx.literal("1"), temporal);
        ctx.emitir("=", temporal, null, destino.getLugar());
        return null;
    }
}
