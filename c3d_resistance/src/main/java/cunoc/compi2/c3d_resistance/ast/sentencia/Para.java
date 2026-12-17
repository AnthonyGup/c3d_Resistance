package cunoc.compi2.c3d_resistance.ast.sentencia;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.ast.programa.Bloque;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;
import cunoc.compi2.c3d_resistance.semantico.helpers.CompatibilidadTipos;

public class Para extends Nodo {

    private final Nodo inicializador;
    private final Nodo condicion;
    private final Nodo paso;
    private final Bloque bloque;

    public Para(Nodo inicializador, Nodo condicion, Nodo paso, Bloque bloque, int linea, int columna) {
        super(linea, columna);
        this.inicializador = inicializador;
        this.condicion = condicion;
        this.paso = paso;
        this.bloque = bloque;
    }

    public Nodo getInicializador() {
        return inicializador;
    }

    public Nodo getCondicion() {
        return condicion;
    }

    public Nodo getPaso() {
        return paso;
    }

    public Bloque getBloque() {
        return bloque;
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        ctx.getTablaSimbolos().abrirAmbito("para");
        if (inicializador != null) {
            inicializador.analizar(ctx);
        }
        if (condicion != null) {
            TipoSemantico tipoCondicion = condicion.analizar(ctx);
            if (tipoCondicion != null && !CompatibilidadTipos.esBooleano(tipoCondicion)) {
                ctx.reportar("La condicion debe ser booleana", getLinea(), getColumna());
            }
        }
        if (paso != null) {
            paso.analizar(ctx);
        }
        ctx.entrarCiclo();
        bloque.analizar(ctx);
        ctx.salirCiclo();
        ctx.getTablaSimbolos().cerrarAmbito();
        return TipoSemantico.de(Tipo.VOID);
    }
}
