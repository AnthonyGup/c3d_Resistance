package cunoc.compi2.c3d_resistance.semantico;

import java.util.HashMap;
import java.util.Map;

public class Ambito {

    private final String nombre;
    private final Map<String, Simbolo> simbolos;

    public Ambito(String nombre) {
        this.nombre = nombre;
        this.simbolos = new HashMap<>();
    }

    public boolean declarar(Simbolo simbolo) {
        if (simbolos.containsKey(simbolo.getNombre())) {
            return false;
        }
        simbolos.put(simbolo.getNombre(), simbolo);
        return true;
    }

    public Simbolo obtener(String nombre) {
        return simbolos.get(nombre);
    }

    public String getNombre() {
        return nombre;
    }
}
