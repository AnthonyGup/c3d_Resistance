package cunoc.compi2.c3d_resistance.ast.sentencia;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.ast.expresion.Acceso;
import cunoc.compi2.c3d_resistance.c3d.ContextoC3D;
import cunoc.compi2.c3d_resistance.c3d.ResultadoC3D;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;
import cunoc.compi2.c3d_resistance.semantico.helpers.CompatibilidadTipos;

public class Asignacion extends Nodo {

    private final Acceso objetivo;
    private final Nodo valor;

    public Asignacion(Acceso objetivo, Nodo valor, int linea, int columna) {
        super(linea, columna);
        this.objetivo = objetivo;
        this.valor = valor;
    }

    public Acceso getObjetivo() {
        return objetivo;
    }

    public Nodo getValor() {
        return valor;
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        TipoSemantico tipoObjetivo = objetivo.analizar(ctx);
        if (valor instanceof Leer lectura) {
            lectura.esperar(tipoObjetivo);
        }
        TipoSemantico tipoValor = valor.analizar(ctx);
        if (!objetivo.esLValue()) {
            ctx.reportar("El lado izquierdo de la asignacion debe ser una variable", getLinea(), getColumna());
            return TipoSemantico.de(Tipo.VOID);
        }
        if (tipoObjetivo != null && tipoValor != null) {
            if (!CompatibilidadTipos.esAsignable(tipoObjetivo, tipoValor, ctx.getTablaTipos())) {
                ctx.reportar("No se puede asignar: " + tipoValor.getTipo() + " a " + tipoObjetivo.getTipo(), getLinea(), getColumna());
            }
        }
        return TipoSemantico.de(Tipo.VOID);
    }

    @Override
    public ResultadoC3D generar(ContextoC3D ctx) {
        ResultadoC3D origen = valor.generar(ctx);
        if (origen == null || origen.getLugar() == null) {
            return null;
        }
        Acceso.Destino destino = objetivo.resolverDestino(ctx);
        if (destino != null) {
            destino.escribir(ctx, origen.getLugar());
        }
        return null;
    }
}
