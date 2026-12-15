package cunoc.compi2.c3d_resistance.ast.sentencia;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;

import java.util.List;

public class Seleccion extends Nodo {

    private final Nodo expresion;
    private final List<Caso> casos;

    public Seleccion(int linea, int columna, Nodo expresion, List<Caso> casos) {
        super(linea, columna);
        this.expresion = expresion;
        this.casos = casos;
    }

    public Nodo getExpresion() {
        return expresion;
    }

    public List<Caso> getCasos() {
        return casos;
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        TipoSemantico tipoExpresion = expresion.analizar(ctx);
        if (tipoExpresion != null && !esSeleccionable(tipoExpresion)) {
            ctx.reportar("La expresion de seleccion debe ser numerica, texto o booleana", getLinea(), getColumna());
        }
        ctx.entrarSeleccion();
        for (Caso caso : casos) {
            caso.analizar(ctx, tipoExpresion);
        }
        ctx.salirSeleccion();
        return TipoSemantico.de(Tipo.VOID);
    }

    private boolean esSeleccionable(TipoSemantico tipo) {
        if (tipo.esArreglo()) {
            return false;
        }
        if (tipo.getTipo() == Tipo.NUMERUS) {
            return true;
        }
        if (tipo.getTipo() == Tipo.DECIMALIS) {
            return true;
        }
        if (tipo.getTipo() == Tipo.TEXTUM) {
            return true;
        }
        return tipo.getTipo() == Tipo.BOOL;
    }
}
