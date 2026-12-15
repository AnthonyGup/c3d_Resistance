package cunoc.compi2.c3d_resistance.semantico;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class InfoEstructura {

    private final String nombre;
    private final LinkedHashMap<String, TipoSemantico> campos;

    public InfoEstructura(String nombre) {
        this.nombre = nombre;
        this.campos = new LinkedHashMap<>();
    }

    public boolean agregarCampo(String nombre, TipoSemantico tipo) {
        if (campos.containsKey(nombre)) {
            return false;
        }
        campos.put(nombre, tipo);
        return true;
    }

    public TipoSemantico buscarCampo(String nombre) {
        return campos.get(nombre);
    }

    public boolean existeCampo(String nombre) {
        return campos.containsKey(nombre);
    }

    public String getNombre() {
        return nombre;
    }

    public Map<String, TipoSemantico> getCampos() {
        return Collections.unmodifiableMap(campos);
    }
}
