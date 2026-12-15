package cunoc.compi2.c3d_resistance.ast.sentencia;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.ast.programa.Bloque;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;
import cunoc.compi2.c3d_resistance.semantico.helpers.CompatibilidadTipos;

public class Mientras extends Nodo {

    private final Nodo condicion;
    private final Bloque bloque;

    public Mientras(Nodo condicion, Bloque bloque, int linea, int columna) {
        super(linea, columna);
        this.condicion = condicion;
        this.bloque = bloque;
    }

    public Nodo getCondicion() {
        return condicion;
    }

    public Bloque getBloque() {
        return bloque;
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        TipoSemantico tipoCondicion = condicion.analizar(ctx);
        if (tipoCondicion != null && !CompatibilidadTipos.esBooleano(tipoCondicion)) {
            ctx.reportar("La condicion debe ser booleana", getLinea(), getColumna());
        }
        ctx.entrarCiclo();
        bloque.analizar(ctx);
        ctx.salirCiclo();
        return TipoSemantico.de(Tipo.VOID);
    }
}
