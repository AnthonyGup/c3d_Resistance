package cunoc.compi2.c3d_resistance.ast.sentencia;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.ast.expresion.Acceso;
import cunoc.compi2.c3d_resistance.c3d.ContextoC3D;
import cunoc.compi2.c3d_resistance.c3d.Operando;
import cunoc.compi2.c3d_resistance.c3d.ResultadoC3D;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;

public class Leer extends Nodo {

    private final Acceso objetivo;

    public Leer(Acceso objetivo, int linea, int columna) {
        super(linea, columna);
        this.objetivo = objetivo;
    }

    public Acceso getObjetivo() {
        return objetivo;
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        if (objetivo == null) {
            return TipoSemantico.de(Tipo.TEXTUM);
        }
        TipoSemantico tipoObjetivo = objetivo.analizar(ctx);
        if (!objetivo.esLValue()) {
            ctx.reportar("La sentencia 'leer' requiere una variable asignable", getLinea(), getColumna());
            return TipoSemantico.de(Tipo.VOID);
        }
        if (tipoObjetivo == null) {
            return TipoSemantico.de(Tipo.VOID);
        }
        if (tipoObjetivo.esArreglo() || tipoObjetivo.getTipo() == Tipo.STRUCT) {
            ctx.reportar("No se puede leer sobre un arreglo o estructura completa", getLinea(), getColumna());
        }
        return TipoSemantico.de(Tipo.VOID);
    }

    @Override
    public ResultadoC3D generar(ContextoC3D ctx) {
        if (objetivo == null) {
            Operando temporal = ctx.nuevoTemporal();
            ctx.emitir("read_int", null, null, temporal);
            return new ResultadoC3D(temporal, TipoSemantico.de(Tipo.NUMERUS));
        }
        String operacion = "read_int";
        if (objetivo.esIndiceSimple()) {
            Operando base = ctx.direccionVariable(objetivo.getNombre());
            ResultadoC3D indice = objetivo.getIndiceSimple().generar(ctx);
            if (indice == null || indice.getLugar() == null) {
                return null;
            }
            Operando dirBase = ctx.nuevoTemporal();
            ctx.emitir("=", base, null, dirBase);
            Operando valor = ctx.nuevoTemporal();
            ctx.emitir(operacion, null, null, valor);
            ctx.emitir("[]=", valor, indice.getLugar(), dirBase);
            return null;
        }
        if (objetivo.esCampoSimple()) {
            Operando base;
            if (objetivo.getNombre().equals("this")) {
                base = ctx.direccionVariable("this");
            } else {
                base = ctx.direccionVariable(objetivo.getNombre());
            }
            Operando valor = ctx.nuevoTemporal();
            ctx.emitir(operacion, null, null, valor);
            ctx.emitir("set", base, ctx.literal(objetivo.getSufijos().get(0).getNombreCampo()), valor);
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
            Operando valor = ctx.nuevoTemporal();
            ctx.emitir(operacion, null, null, valor);
            ctx.emitir("[]=", valor, indiceUltimo.getLugar(), dirBase.getLugar());
            return null;
        }
        ResultadoC3D destino = objetivo.generar(ctx);
        if (destino == null || destino.getLugar() == null) {
            return null;
        }
        TipoSemantico tipo = destino.getTipo();
        if (tipo != null && tipo.getTipo() == Tipo.DECIMALIS) {
            operacion = "read_float";
        }
        if (tipo != null && (tipo.getTipo() == Tipo.TEXTUM || tipo.getTipo() == Tipo.LITTERA)) {
            operacion = "read_char";
        }
        ctx.emitir(operacion, null, null, destino.getLugar());
        return null;
    }
}
