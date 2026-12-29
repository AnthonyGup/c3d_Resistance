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
    private TipoSemantico tipoEsperado;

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
            return tipoEsperado == null ? TipoSemantico.de(Tipo.TEXTUM) : tipoEsperado;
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
            TipoSemantico tipo = tipoEsperado == null ? TipoSemantico.de(Tipo.TEXTUM) : tipoEsperado;
            Operando temporal = ctx.nuevoTemporal();
            ctx.emitir(operacionPara(tipo), null, null, temporal);
            return new ResultadoC3D(temporal, tipo);
        }
        Acceso.Destino destino = objetivo.resolverDestino(ctx);
        if (destino == null) {
            return null;
        }
        Operando valor = ctx.nuevoTemporal();
        ctx.emitir(operacionPara(destino.getTipo()), null, null, valor);
        destino.escribir(ctx, valor);
        return null;
    }

    /** Tipo de la variable que recibe 'leer()' o 'readln()' cuando se usa como valor. */
    public void esperar(TipoSemantico tipo) {
        if (tipo != null && !tipo.esArreglo() && tipo.getTipo() != Tipo.STRUCT) {
            tipoEsperado = tipo;
        }
    }

    private String operacionPara(TipoSemantico tipo) {
        if (tipo == null) {
            return "read_int";
        }
        return switch (tipo.getTipo()) {
            case TEXTUM -> "read_str";
            case LITTERA -> "read_char";
            case DECIMALIS -> "read_float";
            default -> "read_int";
        };
    }
}
