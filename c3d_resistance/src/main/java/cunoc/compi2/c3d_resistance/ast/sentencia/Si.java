package cunoc.compi2.c3d_resistance.ast.sentencia;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.ast.programa.Bloque;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;
import cunoc.compi2.c3d_resistance.semantico.helpers.CompatibilidadTipos;
import java.util.List;

public class Si extends Nodo {

    private final Nodo condicion;
    private final Bloque bloqueSi;
    private final List<RamaSi> ramas;

    public Si(Nodo condicion, Bloque bloqueSi, List<RamaSi> ramas, int linea, int columna) {
        super(linea, columna);
        this.condicion = condicion;
        this.bloqueSi = bloqueSi;
        this.ramas = List.copyOf(ramas);
    }

    public Nodo getCondicion() {
        return condicion;
    }

    public Bloque getBloqueSi() {
        return bloqueSi;
    }

    public List<RamaSi> getRamas() {
        return ramas;
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        TipoSemantico tipoCondicion = condicion.analizar(ctx);
        if (tipoCondicion != null && !CompatibilidadTipos.esBooleano(tipoCondicion)) {
            ctx.reportar("La condicion debe ser booleana", getLinea(), getColumna());
        }
        bloqueSi.analizar(ctx);
        for (RamaSi rama : ramas) {
            rama.analizar(ctx);
        }
        return TipoSemantico.de(Tipo.VOID);
    }
}
