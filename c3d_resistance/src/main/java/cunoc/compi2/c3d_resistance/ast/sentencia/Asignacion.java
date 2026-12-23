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

public class Asignacion extends Nodo {

    private final Acceso objetivo;
    private final Nodo valor;

    public Asignacion(Acceso objetivo, Nodo valor, int linea, int columna) {
        super(linea, columna);
        this.objetivo = objetivo;
        this.valor = valor;
    }

    public Acceso getObjetivo() {
        return objetivo;
    }

    public Nodo getValor() {
        return valor;
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        TipoSemantico tipoObjetivo = objetivo.analizar(ctx);
        TipoSemantico tipoValor = valor.analizar(ctx);
        if (!objetivo.esLValue()) {
            ctx.reportar("El lado izquierdo de la asignacion debe ser una variable", getLinea(), getColumna());
            return TipoSemantico.de(Tipo.VOID);
        }
        if (tipoObjetivo != null && tipoValor != null) {
            if (!CompatibilidadTipos.esAsignable(tipoObjetivo, tipoValor, ctx.getTablaTipos())) {
                ctx.reportar("No se puede asignar: " + tipoValor.getTipo() + " a " + tipoObjetivo.getTipo(), getLinea(), getColumna());
            }
        }
        return TipoSemantico.de(Tipo.VOID);
    }

    @Override
    public ResultadoC3D generar(ContextoC3D ctx) {
        ResultadoC3D origen = valor.generar(ctx);
        if (origen == null || origen.getLugar() == null) {
            return null;
        }
        if (objetivo.esIndiceSimple()) {
            ResultadoC3D base = new ResultadoC3D(ctx.direccionVariable(objetivo.getNombre()), ctx.tipoVariable(objetivo.getNombre()));
            Nodo indiceNodo = objetivo.getIndiceSimple();
            ResultadoC3D indice = indiceNodo.generar(ctx);
            if (indice == null || indice.getLugar() == null) {
                return null;
            }
            Operando direccionBase = ctx.nuevoTemporal();
            ctx.emitir("=", base.getLugar(), null, direccionBase);
            ctx.emitir("[]=", origen.getLugar(), indice.getLugar(), direccionBase);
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
            ctx.emitir("[]=", origen.getLugar(), indiceUltimo.getLugar(), dirBase.getLugar());
            return null;
        }
        if (objetivo.esCampoSimple()) {
            Operando base = null;
            if (objetivo.getNombre().equals("this")) {
                base = ctx.direccionVariable("this");
            } else {
                Operando direccion = ctx.direccionVariable(objetivo.getNombre());
                if (direccion != null) {
                    base = direccion;
                } else {
                    base = ctx.variable(objetivo.getNombre());
                }
            }
            ctx.emitir("set", base, ctx.literal(objetivo.getSufijos().get(0).getNombreCampo()), origen.getLugar());
            return null;
        }
        ResultadoC3D destino = objetivo.generar(ctx);
        if (destino == null || destino.getLugar() == null) {
            return null;
        }
        ctx.emitir("=", origen.getLugar(), null, destino.getLugar());
        return null;
    }
}
