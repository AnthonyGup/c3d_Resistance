package cunoc.compi2.c3d_resistance.ast.expresion;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.c3d.ContextoC3D;
import cunoc.compi2.c3d_resistance.c3d.Operando;
import cunoc.compi2.c3d_resistance.c3d.ResultadoC3D;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.InfoClase;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;
import cunoc.compi2.c3d_resistance.semantico.helpers.CompatibilidadTipos;

import java.util.ArrayList;
import java.util.List;

public class NuevoArreglo extends Nodo {

    private final Tipo tipoElemento;
    private final String nombreTipo;
    private final List<Nodo> dimensiones;
    private int tamanoElemento;

    public NuevoArreglo(Tipo tipoElemento, String nombreTipo, List<Nodo> dimensiones, int linea, int columna) {
        super(linea, columna);
        this.tipoElemento = tipoElemento;
        this.nombreTipo = nombreTipo;
        this.dimensiones = List.copyOf(dimensiones);
        this.tamanoElemento = 1;
    }

    public int getTamanoElemento() {
        return tamanoElemento;
    }

    public Tipo getTipoElemento() {
        return tipoElemento;
    }

    public String getNombreTipo() {
        return nombreTipo;
    }

    public List<Nodo> getDimensiones() {
        return dimensiones;
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        if (tipoElemento == Tipo.STRUCT) {
            if (nombreTipo == null) {
                ctx.reportar("El tipo del arreglo no es valido", getLinea(), getColumna());
                return null;
            }
            if (!ctx.getTablaTipos().existeTipo(nombreTipo)) {
                ctx.reportar("El tipo '" + nombreTipo + "' no existe", getLinea(), getColumna());
                return null;
            }
            InfoClase info = ctx.getTablaTipos().buscarClase(nombreTipo);
            if (info != null) {
                tamanoElemento = info.getAtributos().size();
                if (tamanoElemento == 0) {
                    tamanoElemento = 1;
                }
            }
        } else {
            tamanoElemento = 1;
        }
        for (Nodo dimension : dimensiones) {
            TipoSemantico tipoDimension = dimension.analizar(ctx);
            if (tipoDimension != null && !CompatibilidadTipos.esNumerico(tipoDimension)) {
                ctx.reportar("La dimension del arreglo debe ser numerica", getLinea(), getColumna());
            }
        }
        return TipoSemantico.arreglo(tipoElemento, nombreTipo, dimensiones.size());
    }

    @Override
    public ResultadoC3D generar(ContextoC3D ctx) {
        if (dimensiones.isEmpty()) {
            return null;
        }
        if (tipoElemento == Tipo.STRUCT && nombreTipo != null) {
            InfoClase info = ctx.getTablaTipos().buscarClase(nombreTipo);
            if (info != null) {
                tamanoElemento = Math.max(1, info.getAtributos().size());
            }
        }
        if (dimensiones.size() == 1) {
            return generarUnaDimension(ctx);
        }
        return generarMultidimensional(ctx);
    }

    private ResultadoC3D generarUnaDimension(ContextoC3D ctx) {
        ResultadoC3D tamano = dimensiones.get(0).generar(ctx);
        if (tamano == null || tamano.getLugar() == null) {
            return null;
        }
        Operando base = ctx.nuevoTemporal();
        ctx.emitir("=", ctx.heap(), null, base);
        Operando totalCeldas = ctx.nuevoTemporal();
        ctx.emitir("*", tamano.getLugar(), ctx.literal(String.valueOf(tamanoElemento)), totalCeldas);
        Operando i = ctx.nuevoTemporal();
        ctx.emitir("=", ctx.literal("0"), null, i);
        String etiquetaInicio = ctx.nuevaEtiqueta();
        String etiquetaFin = ctx.nuevaEtiqueta();
        ctx.emitir("label", null, null, ctx.etiqueta(etiquetaInicio));
        ctx.emitir("if_false", i, totalCeldas, ctx.etiqueta(etiquetaFin));
        Operando direccionDato = ctx.nuevoTemporal();
        ctx.emitir("+", base, i, direccionDato);
        ctx.emitir("h=", ctx.literal("0"), null, direccionDato);
        Operando siguiente = ctx.nuevoTemporal();
        ctx.emitir("+", i, ctx.literal("1"), siguiente);
        ctx.emitir("=", siguiente, null, i);
        ctx.emitir("goto", null, null, ctx.etiqueta(etiquetaInicio));
        ctx.emitir("label", null, null, ctx.etiqueta(etiquetaFin));
        ctx.emitir("+", base, totalCeldas, ctx.heap());
        return new ResultadoC3D(base, TipoSemantico.arreglo(tipoElemento, nombreTipo, 1));
    }

    private ResultadoC3D generarMultidimensional(ContextoC3D ctx) {
        List<Operando> tamanos = new ArrayList<>();
        for (Nodo dimension : dimensiones) {
            ResultadoC3D tamano = dimension.generar(ctx);
            if (tamano == null || tamano.getLugar() == null) {
                return null;
            }
            tamanos.add(tamano.getLugar());
        }

        Operando headerBase = ctx.nuevoTemporal();
        ctx.emitir("=", ctx.heap(), null, headerBase);
        ctx.emitir("h=", ctx.literal(String.valueOf(dimensiones.size())), null, headerBase);
        ctx.emitir("+", ctx.heap(), ctx.literal("1"), ctx.heap());

        for (int d = 0; d < dimensiones.size(); d++) {
            Operando stride = ctx.nuevoTemporal();
            ctx.emitir("=", ctx.literal(String.valueOf(tamanoElemento)), null, stride);
            for (int k = d + 1; k < dimensiones.size(); k++) {
                Operando producto = ctx.nuevoTemporal();
                ctx.emitir("*", stride, tamanos.get(k), producto);
                stride = producto;
            }
            Operando posicionStride = ctx.nuevoTemporal();
            ctx.emitir("+", headerBase, ctx.literal(String.valueOf(d + 1)), posicionStride);
            ctx.emitir("h=", stride, null, posicionStride);
            ctx.emitir("+", ctx.heap(), ctx.literal("1"), ctx.heap());
        }

        Operando base = ctx.nuevoTemporal();
        ctx.emitir("=", ctx.heap(), null, base);
        Operando totalDatos = ctx.nuevoTemporal();
        ctx.emitir("=", tamanos.get(0), null, totalDatos);
        for (int d = 1; d < tamanos.size(); d++) {
            Operando producto = ctx.nuevoTemporal();
            ctx.emitir("*", totalDatos, tamanos.get(d), producto);
            totalDatos = producto;
        }
        Operando totalCeldas = ctx.nuevoTemporal();
        ctx.emitir("*", totalDatos, ctx.literal(String.valueOf(tamanoElemento)), totalCeldas);

        Operando i = ctx.nuevoTemporal();
        ctx.emitir("=", ctx.literal("0"), null, i);
        String etiquetaInicio = ctx.nuevaEtiqueta();
        String etiquetaFin = ctx.nuevaEtiqueta();
        ctx.emitir("label", null, null, ctx.etiqueta(etiquetaInicio));
        ctx.emitir("if_false", i, totalCeldas, ctx.etiqueta(etiquetaFin));
        Operando direccionDato = ctx.nuevoTemporal();
        ctx.emitir("+", base, i, direccionDato);
        ctx.emitir("h=", ctx.literal("0"), null, direccionDato);
        Operando siguiente = ctx.nuevoTemporal();
        ctx.emitir("+", i, ctx.literal("1"), siguiente);
        ctx.emitir("=", siguiente, null, i);
        ctx.emitir("goto", null, null, ctx.etiqueta(etiquetaInicio));
        ctx.emitir("label", null, null, ctx.etiqueta(etiquetaFin));
        ctx.emitir("+", base, totalCeldas, ctx.heap());
        return new ResultadoC3D(base, TipoSemantico.arreglo(tipoElemento, nombreTipo, dimensiones.size()));
    }
}
