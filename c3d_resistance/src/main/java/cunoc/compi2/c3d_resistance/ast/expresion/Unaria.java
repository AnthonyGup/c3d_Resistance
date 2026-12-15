package cunoc.compi2.c3d_resistance.ast.expresion;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;
import cunoc.compi2.c3d_resistance.semantico.helpers.CompatibilidadTipos;

public class Unaria extends Nodo {

    private final String operador;
    private final Nodo expresion;

    public Unaria(String operador, Nodo expresion, int linea, int columna) {
        super(linea, columna);
        this.operador = operador;
        this.expresion = expresion;
    }

    public String getOperador() {
        return operador;
    }

    public Nodo getExpresion() {
        return expresion;
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        TipoSemantico tipoExpresion = expresion.analizar(ctx);
        if (operador.equals("-")) {
            if (!CompatibilidadTipos.esNumerico(tipoExpresion)) {
                ctx.reportar("El operador '-' requiere un operando numerico", getLinea(), getColumna());
                return null;
            }
            return tipoExpresion;
        }
        if (operador.equals("!") || operador.equalsIgnoreCase("non")) {
            if (!CompatibilidadTipos.esBooleano(tipoExpresion)) {
                ctx.reportar("El operador '" + operador + "' requiere un operando booleano", getLinea(), getColumna());
                return null;
            }
            return TipoSemantico.de(Tipo.BOOL);
        }
        ctx.reportar("Operador unario no soportado '" + operador + "'", getLinea(), getColumna());
        return null;
    }
}
