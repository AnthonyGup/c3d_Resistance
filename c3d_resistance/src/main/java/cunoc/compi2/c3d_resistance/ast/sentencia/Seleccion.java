package cunoc.compi2.c3d_resistance.ast.sentencia;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.c3d.ContextoC3D;
import cunoc.compi2.c3d_resistance.c3d.Operando;
import cunoc.compi2.c3d_resistance.c3d.ResultadoC3D;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;

import java.util.ArrayList;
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

    @Override
    public ResultadoC3D generar(ContextoC3D ctx) {
        ResultadoC3D valorSeleccion = expresion.generar(ctx);
        if (valorSeleccion == null || valorSeleccion.getLugar() == null) {
            return null;
        }
        String etiquetaFin = ctx.nuevaEtiqueta();
        ctx.entrarBreak(etiquetaFin);
        boolean texto = valorSeleccion.getTipo() != null
                && valorSeleccion.getTipo().getTipo() == Tipo.TEXTUM;
        List<String> etiquetasCasos = new ArrayList<>();
        String etiquetaDefecto = etiquetaFin;
        for (Caso caso : casos) {
            String etiquetaCaso = ctx.nuevaEtiqueta();
            etiquetasCasos.add(etiquetaCaso);
            if (caso.esDefecto()) {
                etiquetaDefecto = etiquetaCaso;
                continue;
            }
            ResultadoC3D valorCaso = caso.getValor().generar(ctx);
            if (valorCaso == null || valorCaso.getLugar() == null) {
                continue;
            }
            Operando temporal = ctx.nuevoTemporal();
            ctx.emitir(texto ? "streq" : "==", valorSeleccion.getLugar(), valorCaso.getLugar(), temporal);
            ctx.emitir("if_true", temporal, null, ctx.etiqueta(etiquetaCaso));
        }
        ctx.emitir("goto", null, null, ctx.etiqueta(etiquetaDefecto));
        // Los cuerpos van seguidos: sin romper/break se cae al siguiente caso.
        for (int i = 0; i < casos.size(); i++) {
            ctx.emitir("label", null, null, ctx.etiqueta(etiquetasCasos.get(i)));
            casos.get(i).getBloque().generar(ctx);
        }
        ctx.emitir("label", null, null, ctx.etiqueta(etiquetaFin));
        ctx.salirBreak();
        return null;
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
