package cunoc.compi2.c3d_resistance.ast.sentencia;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.ast.programa.Bloque;
import cunoc.compi2.c3d_resistance.c3d.ContextoC3D;
import cunoc.compi2.c3d_resistance.c3d.ResultadoC3D;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;
import cunoc.compi2.c3d_resistance.semantico.helpers.CompatibilidadTipos;

public class RamaSi extends Nodo {

    private final Nodo condicion;
    private final Bloque bloque;

    public RamaSi(Nodo condicion, Bloque bloque, int linea, int columna) {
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

    public boolean esElse() {
        return condicion == null;
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        if (condicion != null) {
            TipoSemantico tipoCondicion = condicion.analizar(ctx);
            if (tipoCondicion != null && !CompatibilidadTipos.esBooleano(tipoCondicion)) {
                ctx.reportar("La condicion debe ser booleana", getLinea(), getColumna());
            }
        }
        bloque.analizar(ctx);
        return TipoSemantico.de(Tipo.VOID);
    }

    @Override
    public ResultadoC3D generar(ContextoC3D ctx) {
        bloque.generar(ctx);
        return null;
    }
}
