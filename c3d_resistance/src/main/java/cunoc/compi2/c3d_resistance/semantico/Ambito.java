package cunoc.compi2.c3d_resistance.semantico;

import java.util.HashMap;
import java.util.Map;

public class Ambito {

    private final Map<String, Simbolo> simbolos;

    public Ambito() {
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
}
