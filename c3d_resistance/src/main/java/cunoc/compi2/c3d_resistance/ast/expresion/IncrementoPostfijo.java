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
        if (objetivo.esIndiceSimple()) {
            Operando base = ctx.direccionVariable(objetivo.getNombre());
            ResultadoC3D indice = objetivo.getIndiceSimple().generar(ctx);
            if (indice == null || indice.getLugar() == null) {
                return null;
            }
            Operando dirBase = ctx.nuevoTemporal();
            ctx.emitir("=", base, null, dirBase);
            Operando original = ctx.nuevoTemporal();
            ctx.emitir("=[]", dirBase, indice.getLugar(), original);
            Operando actualizado = ctx.nuevoTemporal();
            String op = incremento ? "+" : "-";
            ctx.emitir(op, original, ctx.literal("1"), actualizado);
            ctx.emitir("[]=", actualizado, indice.getLugar(), dirBase);
            return new ResultadoC3D(original, null);
        }
        if (objetivo.esCampoSimple()) {
            Operando base;
            if (objetivo.getNombre().equals("this")) {
                base = ctx.direccionVariable("this");
            } else {
                base = ctx.direccionVariable(objetivo.getNombre());
            }
            Operando original = ctx.nuevoTemporal();
            ctx.emitir("get", base, ctx.literal(objetivo.getSufijos().get(0).getNombreCampo()), original);
            Operando actualizado = ctx.nuevoTemporal();
            String op = incremento ? "+" : "-";
            ctx.emitir(op, original, ctx.literal("1"), actualizado);
            ctx.emitir("set", base, ctx.literal(objetivo.getSufijos().get(0).getNombreCampo()), actualizado);
            return new ResultadoC3D(original, null);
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
            Operando original = ctx.nuevoTemporal();
            ctx.emitir("=[]", dirBase.getLugar(), indiceUltimo.getLugar(), original);
            Operando actualizado = ctx.nuevoTemporal();
            String op = incremento ? "+" : "-";
            ctx.emitir(op, original, ctx.literal("1"), actualizado);
            ctx.emitir("[]=", actualizado, indiceUltimo.getLugar(), dirBase.getLugar());
            return new ResultadoC3D(original, null);
        }
        ResultadoC3D destino = objetivo.generar(ctx);
        if (destino == null || destino.getLugar() == null) {
            return null;
        }
        Operando original = ctx.nuevoTemporal();
        ctx.emitir("=", destino.getLugar(), null, original);
        Operando actualizado = ctx.nuevoTemporal();
        String op = incremento ? "+" : "-";
        ctx.emitir(op, destino.getLugar(), ctx.literal("1"), actualizado);
        ctx.emitir("=", actualizado, null, destino.getLugar());
        return new ResultadoC3D(original, destino.getTipo());
    }

    public Acceso getObjetivo() {
        return objetivo;
    }

    public boolean esIncremento() {
        return incremento;
    }
}
