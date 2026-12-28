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
            Operando baseHeap;
            TipoSemantico tipoBase;
            String nombre = objetivo.getNombre();
            if (ctx.getClaseActual() != null && !ctx.tieneVariable(nombre)) {
                tipoBase = ctx.getTablaTipos().buscarCampo(
                        new TipoSemantico(Tipo.STRUCT, ctx.getClaseActual(), 0), nombre);
                if (tipoBase != null) {
                    baseHeap = ctx.nuevoTemporal();
                    ctx.emitir("get", ctx.direccionVariable("this"),
                            ctx.literal(ctx.etiquetaCampo("this", nombre)), baseHeap);
                } else {
                    baseHeap = ctx.direccionVariable(nombre);
                    tipoBase = ctx.tipoVariable(nombre);
                }
            } else {
                baseHeap = ctx.direccionVariable(nombre);
                tipoBase = ctx.tipoVariable(nombre);
            }
            ResultadoC3D base = new ResultadoC3D(baseHeap, tipoBase);
            Nodo indiceNodo = objetivo.getIndiceSimple();
            ResultadoC3D indice = indiceNodo.generar(ctx);
            if (indice == null || indice.getLugar() == null) {
                return null;
            }
            int dimensiones = base.getTipo() == null ? 1 : base.getTipo().getDimensiones();
            if (dimensiones > 1) {
                ResultadoC3D dir = objetivo.generarDireccionBaseEncadenado(ctx);
                if (dir != null && dir.getLugar() != null) {
                    ctx.emitir("[]=", origen.getLugar(), ctx.literal("0"), dir.getLugar());
                }
                return null;
            }
            Operando desplazamiento = indice.getLugar();
            if (tipoBase != null && tipoBase.getTipo() == Tipo.STRUCT) {
                int tamanoElemento = 1;
                if (tipoBase.getNombreTipo() != null) {
                    var info = ctx.getTablaTipos().buscarClase(tipoBase.getNombreTipo());
                    if (info != null) {
                        tamanoElemento = Math.max(1, info.getAtributos().size());
                    }
                }
                Operando producto = ctx.nuevoTemporal();
                ctx.emitir("*", indice.getLugar(), ctx.literal(String.valueOf(tamanoElemento)), producto);
                desplazamiento = producto;
            }
            Operando direccionDato = ctx.nuevoTemporal();
            ctx.emitir("+", base.getLugar(), desplazamiento, direccionDato);
            ctx.emitir("[]=", origen.getLugar(), ctx.literal("0"), direccionDato);
            return null;
        }
        if (objetivo.esIndiceEncadenado()) {
            ResultadoC3D dirBase = objetivo.generarDireccionBaseEncadenado(ctx);
            if (dirBase == null || dirBase.getLugar() == null) {
                return null;
            }
            ctx.emitir("[]=", origen.getLugar(), ctx.literal("0"), dirBase.getLugar());
            return null;
        }
        if (objetivo.esCampoSimple()) {
            String nombreBase = objetivo.getNombre();
            Operando base = ctx.direccionVariable(nombreBase.equals("this") || !ctx.tieneVariable(nombreBase) ? "this" : nombreBase);
            ctx.emitir("set", base, ctx.literal(ctx.etiquetaCampo(nombreBase, objetivo.getSufijos().get(0).getNombreCampo())), origen.getLugar());
            return null;
        }
        if (objetivo.esCampoIndice()) {
            String nombreBase = objetivo.getNombre();
            if (nombreBase.equals("this") || !ctx.tieneVariable(nombreBase)) {
                nombreBase = "this";
            }
            Operando baseObjeto = ctx.direccionVariable(nombreBase);
            String nombreCampo = objetivo.getSufijos().get(0).getNombreCampo();
            Operando baseArreglo = ctx.nuevoTemporal();
            ctx.emitir("get", baseObjeto,
                    ctx.literal(ctx.etiquetaCampo(nombreBase, nombreCampo)), baseArreglo);
            int dimensiones = objetivo.getSufijos().size() - 1;
            Operando desplazamientoTotal = ctx.nuevoTemporal();
            ctx.emitir("=", ctx.literal("0"), null, desplazamientoTotal);
            for (int i = 1; i < objetivo.getSufijos().size(); i++) {
                ResultadoC3D indice = objetivo.getSufijos().get(i).getIndice().generar(ctx);
                if (indice == null || indice.getLugar() == null) {
                    return null;
                }
                Operando desplazamiento = ctx.nuevoTemporal();
                ctx.emitir("+", desplazamientoTotal, indice.getLugar(), desplazamiento);
                Operando siguiente = ctx.nuevoTemporal();
                ctx.emitir("+", desplazamientoTotal, desplazamiento, siguiente);
                desplazamientoTotal = siguiente;
            }
            Operando direccionDato = ctx.nuevoTemporal();
            ctx.emitir("+", baseArreglo, desplazamientoTotal, direccionDato);
            ctx.emitir("h=", origen.getLugar(), null, direccionDato);
            return null;
        }
        if (objetivo.getSufijos().isEmpty()
                && objetivo.getNombre() != null
                && ctx.getClaseActual() != null
                && !ctx.tieneVariable(objetivo.getNombre())) {
            TipoSemantico tipoCampo = ctx.getTablaTipos().buscarCampo(
                    new TipoSemantico(Tipo.STRUCT, ctx.getClaseActual(), 0),
                    objetivo.getNombre());
            if (tipoCampo != null) {
                ctx.emitir("set", ctx.direccionVariable("this"),
                        ctx.literal(ctx.etiquetaCampo("this", objetivo.getNombre())),
                        origen.getLugar());
                return null;
            }
        }
        ResultadoC3D destino = objetivo.generar(ctx);
        if (destino == null || destino.getLugar() == null) {
            return null;
        }
        ctx.emitir("=", origen.getLugar(), null, destino.getLugar());
        return null;
    }
}
