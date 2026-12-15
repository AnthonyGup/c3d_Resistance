package cunoc.compi2.c3d_resistance.ast.expresion;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;
import cunoc.compi2.c3d_resistance.semantico.helpers.CompatibilidadTipos;

import java.util.List;

public class NuevoArreglo extends Nodo {

    private final Tipo tipoElemento;
    private final String nombreTipo;
    private final List<Nodo> dimensiones;

    public NuevoArreglo(Tipo tipoElemento, String nombreTipo, List<Nodo> dimensiones, int linea, int columna) {
        super(linea, columna);
        this.tipoElemento = tipoElemento;
        this.nombreTipo = nombreTipo;
        this.dimensiones = List.copyOf(dimensiones);
    }

    public Tipo getTipoElemento() {
        return tipoElemento;
    }

    public String getNombreTipo() {
        return nombreTipo;
    }

    public List<Nodo> getDimensiones() {
        return dimensiones;
    }


    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        if (tipoElemento == Tipo.STRUCT) {
            if (nombreTipo == null) {
                ctx.reportar("El tipo del arreglo no es valido", getLinea(), getColumna());
                return null;
            }
            if (!ctx.getTablaTipos().existeTipo(nombreTipo)) {
                ctx.reportar("El tipo '" + nombreTipo + "' no existe", getLinea(), getColumna());
                return null;
            }
        }
        for (Nodo dimension : dimensiones) {
            TipoSemantico tipoDimension = dimension.analizar(ctx);
            if (tipoDimension != null) {
                if (!CompatibilidadTipos.esNumerico(tipoDimension)) {
                    ctx.reportar("La dimension del arreglo debe ser numerica", getLinea(), getColumna());
                }
            }
        }
        return TipoSemantico.arreglo(tipoElemento, nombreTipo, dimensiones.size());
    }
}
