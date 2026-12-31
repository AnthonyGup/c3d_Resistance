package cunoc.compi2.c3d_resistance.ast.expresion;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.c3d.ContextoC3D;
import cunoc.compi2.c3d_resistance.c3d.Operando;
import cunoc.compi2.c3d_resistance.c3d.ResultadoC3D;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;
import cunoc.compi2.c3d_resistance.semantico.helpers.CompatibilidadTipos;

public class Binaria extends Nodo {

    private final Nodo izquierda;
    private final String operador;
    private final Nodo derecha;

    public Binaria(Nodo izquierda, String operador, Nodo derecha, int linea, int columna) {
        super(linea, columna);
        this.izquierda = izquierda;
        this.operador = operador;
        this.derecha = derecha;
    }

    public Nodo getIzquierda() {
        return izquierda;
    }

    public String getOperador() {
        return operador;
    }

    public Nodo getDerecha() {
        return derecha;
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        TipoSemantico tipoIzquierda = izquierda.analizar(ctx);
        TipoSemantico tipoDerecha = derecha.analizar(ctx);
        if (tipoIzquierda == null || tipoDerecha == null) {
            return null;
        }
        if (operador.equals("+")) {
            if (tipoIzquierda.getTipo() == Tipo.TEXTUM || tipoDerecha.getTipo() == Tipo.TEXTUM) {
                if (!tipoIzquierda.esArreglo() && !tipoDerecha.esArreglo()) {
                    return TipoSemantico.de(Tipo.TEXTUM);
                }
            }
            if (!CompatibilidadTipos.esNumerico(tipoIzquierda) || !CompatibilidadTipos.esNumerico(tipoDerecha)) {
                ctx.reportar("El operador '+' requiere operandos numericos o texto", getLinea(), getColumna());
                return null;
            }
            if (tipoIzquierda.getTipo() == Tipo.DECIMALIS || tipoDerecha.getTipo() == Tipo.DECIMALIS) {
                return TipoSemantico.de(Tipo.DECIMALIS);
            }
            return TipoSemantico.de(Tipo.NUMERUS);
        }
        if (operador.equals("-") || operador.equals("*") || operador.equals("/") || operador.equals("%")) {
            if (!CompatibilidadTipos.esNumerico(tipoIzquierda) || !CompatibilidadTipos.esNumerico(tipoDerecha)) {
                ctx.reportar("El operador '" + operador + "' requiere operandos numericos", getLinea(), getColumna());
                return null;
            }
            if (tipoIzquierda.getTipo() == Tipo.DECIMALIS || tipoDerecha.getTipo() == Tipo.DECIMALIS) {
                return TipoSemantico.de(Tipo.DECIMALIS);
            }
            return TipoSemantico.de(Tipo.NUMERUS);
        }
        if (operador.equals("<") || operador.equals(">") || operador.equals("<=") || operador.equals(">=")) {
            if (!CompatibilidadTipos.esNumerico(tipoIzquierda) || !CompatibilidadTipos.esNumerico(tipoDerecha)) {
                ctx.reportar("El operador '" + operador + "' requiere operandos numericos", getLinea(), getColumna());
                return null;
            }
            return TipoSemantico.de(Tipo.BOOL);
        }
        if (operador.equals("==") || operador.equals("!=")) {
            if (!CompatibilidadTipos.equivalentes(tipoIzquierda, tipoDerecha) && !CompatibilidadTipos.esAsignable(tipoIzquierda, tipoDerecha, ctx.getTablaTipos()) && !CompatibilidadTipos.esAsignable(tipoDerecha, tipoIzquierda, ctx.getTablaTipos())) {
                ctx.reportar("No se pueden comparar " + tipoIzquierda.getTipo() + " y " + tipoDerecha.getTipo(), getLinea(), getColumna());
                return null;
            }
            return TipoSemantico.de(Tipo.BOOL);
        }
        if (operador.equals("&&") || operador.equals("||")) {
            if (!CompatibilidadTipos.esBooleano(tipoIzquierda) || !CompatibilidadTipos.esBooleano(tipoDerecha)) {
                ctx.reportar("El operador '" + operador + "' requiere operandos booleanos", getLinea(), getColumna());
                return null;
            }
            return TipoSemantico.de(Tipo.BOOL);
        }
        ctx.reportar("Operador binario no soportado '" + operador + "'", getLinea(), getColumna());
        return null;
    }

    @Override
    public ResultadoC3D generar(ContextoC3D ctx) {
        if (operador.equals("&&")) {
            return generarAnd(ctx);
        }
        if (operador.equals("||")) {
            return generarOr(ctx);
        }
        ResultadoC3D izq = izquierda.generar(ctx);
        ResultadoC3D der = derecha.generar(ctx);
        if (izq == null || izq.getLugar() == null) {
            return null;
        }
        if (der == null || der.getLugar() == null) {
            return null;
        }
        Operando temporal = ctx.nuevoTemporal();
        String operacion = operador;
        Operando izqOp = izq.getLugar();
        Operando derOp = der.getLugar();
        boolean izqTexto = izq.getTipo() != null && izq.getTipo().getTipo() == Tipo.TEXTUM && !izq.getTipo().esArreglo();
        boolean derTexto = der.getTipo() != null && der.getTipo().getTipo() == Tipo.TEXTUM && !der.getTipo().esArreglo();
        if (izqTexto && derTexto) {
            if (operador.equals("+")) {
                operacion = "concat";
            } else if (operador.equals("==")) {
                operacion = "streq";
            } else if (operador.equals("!=")) {
                operacion = "strne";
            }
        } else if ((izqTexto || derTexto) && operador.equals("+")) {
            if (!izqTexto) {
                Operando convertido = ctx.nuevoTemporal();
                ctx.emitir(conversion(izq), izqOp, null, convertido);
                izqOp = convertido;
            }
            if (!derTexto) {
                Operando convertido = ctx.nuevoTemporal();
                ctx.emitir(conversion(der), derOp, null, convertido);
                derOp = convertido;
            }
            operacion = "concat";
        }
        if (operador.equals("%")) {            operacion = "mod";
        }
        ctx.emitir(operacion, izqOp, derOp, temporal);
        TipoSemantico tipo = operacion.equals("concat")
                ? TipoSemantico.de(Tipo.TEXTUM)
                : tipoResultado(izq.getTipo(), der.getTipo());
        // Entre enteros la division trunca; en C los temporales son double.
        if (operador.equals("/") && tipo != null && tipo.getTipo() != Tipo.DECIMALIS) {
            ctx.emitir("a_int", temporal, null, temporal);
        }
        return new ResultadoC3D(temporal, tipo);
    }

    private String conversion(ResultadoC3D valor) {
        TipoSemantico tipo = valor.getTipo();
        if (tipo == null || tipo.esArreglo()) {
            return "to_str";
        }
        if (tipo.getTipo() == Tipo.LITTERA) {
            return "char_to_str";
        }
        if (tipo.getTipo() == Tipo.BOOL) {
            return "bool_to_str";
        }
        return tipo.getTipo() == Tipo.DECIMALIS ? "float_to_str" : "to_str";
    }

    private ResultadoC3D generarAnd(ContextoC3D ctx) {
        ResultadoC3D izq = izquierda.generar(ctx);
        if (izq == null || izq.getLugar() == null) {
            return null;
        }
        Operando resultado = ctx.nuevoTemporal();
        String etiquetaFalso = ctx.nuevaEtiqueta();
        String etiquetaFin = ctx.nuevaEtiqueta();
        ctx.emitir("if_false", izq.getLugar(), null, ctx.etiqueta(etiquetaFalso));
        ResultadoC3D der = derecha.generar(ctx);
        if (der == null || der.getLugar() == null) {
            return null;
        }
        ctx.emitir("=", der.getLugar(), null, resultado);
        ctx.emitir("goto", null, null, ctx.etiqueta(etiquetaFin));
        ctx.emitir("label", null, null, ctx.etiqueta(etiquetaFalso));
        ctx.emitir("=", ctx.literal("0"), null, resultado);
        ctx.emitir("label", null, null, ctx.etiqueta(etiquetaFin));
        return new ResultadoC3D(resultado, TipoSemantico.de(Tipo.BOOL));
    }

    private ResultadoC3D generarOr(ContextoC3D ctx) {
        ResultadoC3D izq = izquierda.generar(ctx);
        if (izq == null || izq.getLugar() == null) {
            return null;
        }
        Operando resultado = ctx.nuevoTemporal();
        String etiquetaVerdadero = ctx.nuevaEtiqueta();
        String etiquetaFin = ctx.nuevaEtiqueta();
        ctx.emitir("if_true", izq.getLugar(), null, ctx.etiqueta(etiquetaVerdadero));
        ResultadoC3D der = derecha.generar(ctx);
        if (der == null || der.getLugar() == null) {
            return null;
        }
        ctx.emitir("=", der.getLugar(), null, resultado);
        ctx.emitir("goto", null, null, ctx.etiqueta(etiquetaFin));
        ctx.emitir("label", null, null, ctx.etiqueta(etiquetaVerdadero));
        ctx.emitir("=", ctx.literal("1"), null, resultado);
        ctx.emitir("label", null, null, ctx.etiqueta(etiquetaFin));
        return new ResultadoC3D(resultado, TipoSemantico.de(Tipo.BOOL));
    }

    private TipoSemantico tipoResultado(TipoSemantico tipoIzquierda, TipoSemantico tipoDerecha) {
        if (operador.equals("<") || operador.equals(">") || operador.equals("<=") || operador.equals(">=")
                || operador.equals("==") || operador.equals("!=") || operador.equals("&&") || operador.equals("||")) {
            return TipoSemantico.de(Tipo.BOOL);
        }
        if (tipoIzquierda != null && tipoDerecha != null) {
            if (tipoIzquierda.getTipo() == Tipo.DECIMALIS || tipoDerecha.getTipo() == Tipo.DECIMALIS) {
                return TipoSemantico.de(Tipo.DECIMALIS);
            }
        }
        if (tipoIzquierda != null) {
            return tipoIzquierda;
        }
        return tipoDerecha;
    }
}
