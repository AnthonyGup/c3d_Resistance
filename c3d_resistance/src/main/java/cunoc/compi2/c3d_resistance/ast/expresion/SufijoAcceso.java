package cunoc.compi2.c3d_resistance.ast.expresion;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import java.util.List;

public class SufijoAcceso {

    public enum TipoSufijo {
        CAMPO,
        INDICE,
        LLAMADA
    }

    private final TipoSufijo tipo;
    private final String nombreCampo;
    private final Nodo indice;
    private final List<Nodo> argumentos;

    private SufijoAcceso(TipoSufijo tipo, String nombreCampo, Nodo indice, List<Nodo> argumentos) {
        this.tipo = tipo;
        this.nombreCampo = nombreCampo;
        this.indice = indice;
        this.argumentos = argumentos;
    }

    public static SufijoAcceso campo(String nombreCampo) {
        return new SufijoAcceso(TipoSufijo.CAMPO, nombreCampo, null, List.of());
    }

    public static SufijoAcceso indice(Nodo indice) {
        return new SufijoAcceso(TipoSufijo.INDICE, null, indice, List.of());
    }

    public static SufijoAcceso llamada(List<Nodo> argumentos) {
        return new SufijoAcceso(TipoSufijo.LLAMADA, null, null, List.copyOf(argumentos));
    }

    public TipoSufijo getTipo() {
        return tipo;
    }

    public String getNombreCampo() {
        return nombreCampo;
    }

    public Nodo getIndice() {
        return indice;
    }

    public List<Nodo> getArgumentos() {
        return argumentos;
    }
}
