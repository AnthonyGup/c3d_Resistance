package cunoc.compi2.c3d_resistance.ast.declaracion;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.ast.programa.Bloque;
import java.util.List;

public class Metodo extends Nodo {

    private final boolean override;
    private final String visibilidad;
    private final Tipo tipoRetorno;
    private final String nombreTipoRetorno;
    private final int dimensionesRetorno;
    private final String nombre;
    private final List<Parametro> parametros;
    private final Bloque cuerpo;

    public Metodo(boolean override, String visibilidad, Tipo tipoRetorno, String nombreTipoRetorno, int dimensionesRetorno, String nombre, List<Parametro> parametros, Bloque cuerpo, int linea, int columna) {
        super(linea, columna);
        this.override = override;
        this.visibilidad = visibilidad;
        this.tipoRetorno = tipoRetorno;
        this.nombreTipoRetorno = nombreTipoRetorno;
        this.dimensionesRetorno = dimensionesRetorno;
        this.nombre = nombre;
        this.parametros = List.copyOf(parametros);
        this.cuerpo = cuerpo;
    }

    public boolean isOverride() {
        return override;
    }

    public String getVisibilidad() {
        return visibilidad;
    }

    public Tipo getTipoRetorno() {
        return tipoRetorno;
    }

    public String getNombreTipoRetorno() {
        return nombreTipoRetorno;
    }

    public int getDimensionesRetorno() {
        return dimensionesRetorno;
    }

    public String getNombre() {
        return nombre;
    }

    public List<Parametro> getParametros() {
        return parametros;
    }

    public Bloque getCuerpo() {
        return cuerpo;
    }
}
