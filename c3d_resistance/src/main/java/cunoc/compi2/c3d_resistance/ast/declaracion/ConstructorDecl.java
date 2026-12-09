package cunoc.compi2.c3d_resistance.ast.declaracion;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.programa.Bloque;
import java.util.List;

public class ConstructorDecl extends Nodo {

    private final String visibilidad;
    private final String nombre;
    private final List<Parametro> parametros;
    private final Bloque cuerpo;

    public ConstructorDecl(String visibilidad, String nombre, List<Parametro> parametros, Bloque cuerpo, int linea, int columna) {
        super(linea, columna);
        this.visibilidad = visibilidad;
        this.nombre = nombre;
        this.parametros = List.copyOf(parametros);
        this.cuerpo = cuerpo;
    }

    public String getVisibilidad() {
        return visibilidad;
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
