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
            if (tipoDimension != null) {
                if (!CompatibilidadTipos.esNumerico(tipoDimension)) {
                    ctx.reportar("La dimension del arreglo debe ser numerica", getLinea(), getColumna());
                }
            }
        }
        return TipoSemantico.arreglo(tipoElemento, nombreTipo, dimensiones.size());
    }

    @Override
    public ResultadoC3D generar(ContextoC3D ctx) {
        if (dimensiones.isEmpty()) {
            return null;
        }
        if (dimensiones.size() == 1) {
            return generarUnaDimensione(ctx);
        }
        return generarMultidimensional(ctx);
    }

    private ResultadoC3D generarUnaDimensione(ContextoC3D ctx) {
        ResultadoC3D tamano = dimensiones.get(0).generar(ctx);
        if (tamano == null || tamano.getLugar() == null) {
            return null;
        }
        Operando base = ctx.nuevoTemporal();
        Operando heap = ctx.heap();
        ctx.emitir("=", heap, null, base);
        Operando total = ctx.nuevoTemporal();
        ctx.emitir("*", tamano.getLugar(), ctx.literal(String.valueOf(tamanoElemento)), total);
        ctx.emitir("+", heap, total, heap);
        Operando i = ctx.nuevoTemporal();
        Operando cero = ctx.literal("0");
        ctx.emitir("=", cero, null, i);
        String etiquetaInicio = ctx.nuevaEtiqueta();
        String etiquetaFin = ctx.nuevaEtiqueta();
        ctx.emitir("label", null, null, ctx.etiqueta(etiquetaInicio));
        ctx.emitir("if_false", i, tamano.getLugar(), ctx.etiqueta(etiquetaFin));
        ctx.emitir("=[]", cero, i, base);
        Operando uno = ctx.literal("1");
        Operando siguiente = ctx.nuevoTemporal();
        ctx.emitir("+", i, uno, siguiente);
        ctx.emitir("=", siguiente, null, i);
        ctx.emitir("goto", null, null, ctx.etiqueta(etiquetaInicio));
        ctx.emitir("label", null, null, ctx.etiqueta(etiquetaFin));
        return new ResultadoC3D(base, TipoSemantico.arreglo(tipoElemento, nombreTipo, dimensiones.size()));
    }

    private ResultadoC3D generarMultidimensional(ContextoC3D ctx) {
        Operando heap = ctx.heap();
        Operando baseRaiz = ctx.nuevoTemporal();
        ctx.emitir("=", heap, null, baseRaiz);
        generarNivel(ctx, 0, baseRaiz, baseRaiz);
        return new ResultadoC3D(baseRaiz, TipoSemantico.arreglo(tipoElemento, nombreTipo, dimensiones.size()));
    }

    private void generarNivel(ContextoC3D ctx, int nivel, Operando direccionBaseGuardar, Operando baseRaiz) {
        if (nivel >= dimensiones.size()) {
            return;
        }
        ResultadoC3D tamano = dimensiones.get(nivel).generar(ctx);
        if (tamano == null || tamano.getLugar() == null) {
            return;
        }
        Operando heap = ctx.heap();
        Operando inicioNivel = ctx.nuevoTemporal();
        ctx.emitir("=", heap, null, inicioNivel);
        if (nivel < dimensiones.size() - 1) {
            Operando totalPunteros = ctx.nuevoTemporal();
            ctx.emitir("*", tamano.getLugar(), ctx.literal("1"), totalPunteros);
            ctx.emitir("+", heap, totalPunteros, heap);
        } else {
            Operando totalDatos = ctx.nuevoTemporal();
            ctx.emitir("*", tamano.getLugar(), ctx.literal(String.valueOf(tamanoElemento)), totalDatos);
            ctx.emitir("+", heap, totalDatos, heap);
        }
        Operando indice = ctx.nuevoTemporal();
        Operando cero = ctx.literal("0");
        ctx.emitir("=", cero, null, indice);
        String etiquetaInicio = ctx.nuevaEtiqueta();
        String etiquetaFin = ctx.nuevaEtiqueta();
        ctx.emitir("label", null, null, ctx.etiqueta(etiquetaInicio));
        ctx.emitir("if_false", indice, tamano.getLugar(), ctx.etiqueta(etiquetaFin));
        if (nivel < dimensiones.size() - 1) {
            Operando tempDir = ctx.nuevoTemporal();
            ctx.emitir("=", heap, null, tempDir);
            generarNivel(ctx, nivel + 1, tempDir, baseRaiz);
            ctx.emitir("[]=", tempDir, indice, direccionBaseGuardar);
        }
        Operando siguiente = ctx.nuevoTemporal();
        ctx.emitir("+", indice, ctx.literal("1"), siguiente);
        ctx.emitir("=", siguiente, null, indice);
        ctx.emitir("goto", null, null, ctx.etiqueta(etiquetaInicio));
        ctx.emitir("label", null, null, ctx.etiqueta(etiquetaFin));
    }
}
