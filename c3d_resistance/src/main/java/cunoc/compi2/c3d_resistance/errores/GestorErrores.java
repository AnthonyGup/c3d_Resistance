package cunoc.compi2.c3d_resistance.errores;

import java.util.ArrayList;
import java.util.List;

public class GestorErrores {

    private final List<ErrorCompilacion> errores;

    public GestorErrores() {
        this.errores = new ArrayList<>();
    }

    public void agregar(ErrorCompilacion error) {
        this.errores.add(error);
    }

    public boolean hayErrores() {
        return !errores.isEmpty();
    }

    public List<ErrorCompilacion> getErrores() {
        return List.copyOf(this.errores);
    }

    public void limpiar() {
        errores.clear();
    }

}
