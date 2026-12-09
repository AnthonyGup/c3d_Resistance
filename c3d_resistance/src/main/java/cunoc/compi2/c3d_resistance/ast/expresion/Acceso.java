package cunoc.compi2.c3d_resistance.ast.expresion;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import java.util.List;

public class Acceso extends Nodo {

    private final String nombre;
    private final List<SufijoAcceso> sufijos;

    public Acceso(String nombre, List<SufijoAcceso> sufijos, int linea, int columna) {
        super(linea, columna);
        this.nombre = nombre;
        this.sufijos = List.copyOf(sufijos);
    }

    public String getNombre() {
        return nombre;
    }

    public List<SufijoAcceso> getSufijos() {
        return sufijos;
    }
}
