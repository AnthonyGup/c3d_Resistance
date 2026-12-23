package cunoc.compi2.c3d_resistance.ast.sentencia;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.ast.expresion.Acceso;
import cunoc.compi2.c3d_resistance.c3d.ContextoC3D;
import cunoc.compi2.c3d_resistance.c3d.ResultadoC3D;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;

public class Llamada extends Nodo {

    private final Acceso acceso;

    public Llamada(Acceso acceso, int linea, int columna) {
        super(linea, columna);
        this.acceso = acceso;
    }

    public Acceso getAcceso() {
        return acceso;
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        acceso.analizar(ctx);
        if (!acceso.esInvocacion()) {
            ctx.reportar("La sentencia debe ser una llamada a funcion o metodo", getLinea(), getColumna());
        }
        return TipoSemantico.de(Tipo.VOID);
    }

    @Override
    public ResultadoC3D generar(ContextoC3D ctx) {
        acceso.generar(ctx);
        return null;
    }
}
