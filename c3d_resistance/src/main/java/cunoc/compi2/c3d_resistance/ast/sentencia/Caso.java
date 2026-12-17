package cunoc.compi2.c3d_resistance.ast.sentencia;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.ast.programa.Bloque;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;
import cunoc.compi2.c3d_resistance.semantico.helpers.CompatibilidadTipos;

public class Caso extends Nodo {

    private final Nodo valor;
    private final Bloque bloque;

    public Caso(Nodo valor, Bloque bloque, int linea, int columna) {
        super(linea, columna);
        this.valor = valor;
        this.bloque = bloque;
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        return analizar(ctx, null);
    }

    public TipoSemantico analizar(ContextoSemantico ctx, TipoSemantico tipoSeleccion) {
        if (valor != null) {
            TipoSemantico tipoValor = valor.analizar(ctx);
            if (tipoValor != null && tipoSeleccion != null) {
                if (!CompatibilidadTipos.esAsignable(tipoSeleccion, tipoValor, ctx.getTablaTipos())) {
                    ctx.reportar("El valor del caso no es compatible con la expresion de seleccion", getLinea(), getColumna());
                }
            }
        }
        bloque.analizar(ctx);
        return TipoSemantico.de(Tipo.VOID);
    }

    public Nodo getValor() {
        return valor;
    }

    public Bloque getBloque() {
        return bloque;
    }

    public boolean esDefecto() {
        return valor == null;
    }

}
