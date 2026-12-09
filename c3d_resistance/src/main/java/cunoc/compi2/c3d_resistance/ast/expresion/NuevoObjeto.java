package cunoc.compi2.c3d_resistance.ast.expresion;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import java.util.List;

public class NuevoObjeto extends Nodo {

    private final String nombreClase;
    private final List<Nodo> argumentos;

    public NuevoObjeto(String nombreClase, List<Nodo> argumentos, int linea, int columna) {
        super(linea, columna);
        this.nombreClase = nombreClase;
        this.argumentos = List.copyOf(argumentos);
    }

    public String getNombreClase() {
        return nombreClase;
    }

    public List<Nodo> getArgumentos() {
        return argumentos;
    }
}
