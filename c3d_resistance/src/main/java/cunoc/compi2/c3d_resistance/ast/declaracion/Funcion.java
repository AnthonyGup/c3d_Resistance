package cunoc.compi2.c3d_resistance.ast.declaracion;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.ast.programa.Bloque;

import java.util.List;

public class Funcion extends Nodo {

    private final String nombre;
    private final List<Parametro> parametros;
    private final Tipo tipoRetorno;
    private final String nombreTipoRetorno;
    private final Bloque cuerpo;

    public Funcion(int linea, int columna, String nombre, List<Parametro> parametros, Tipo tipoRetorno, String nombreTipoRetorno, Bloque cuerpo) {
        super(linea, columna);
        this.nombre = nombre;
        this.parametros = parametros;
        this.tipoRetorno = tipoRetorno;
        this.nombreTipoRetorno = nombreTipoRetorno;
        this.cuerpo = cuerpo;
    }

    public String getNombre() {
        return nombre;
    }

    public List<Parametro> getParametros() {
        return parametros;
    }

    public Tipo getTipoRetorno() {
        return tipoRetorno;
    }

    public String getNombreTipoRetorno() {
        return nombreTipoRetorno;
    }

    public Bloque getCuerpo() {
        return cuerpo;
    }
}
