package cunoc.compi2.c3d_resistance.ast.expresion;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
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
            if (operador.equals("/")) {
                return TipoSemantico.de(Tipo.DECIMALIS);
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
}
