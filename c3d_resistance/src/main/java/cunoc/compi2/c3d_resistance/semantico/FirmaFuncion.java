package cunoc.compi2.c3d_resistance.semantico;

import cunoc.compi2.c3d_resistance.semantico.helpers.CompatibilidadTipos;
import java.util.List;

public class FirmaFuncion {

    private final String nombre;
    private final TipoSemantico retorno;
    private final List<TipoSemantico> parametros;
    private final List<Boolean> porReferencia;
    private final CategoriaSimbolo categoria;
    private final String propietario;
    private final String nombreInterno;

    public FirmaFuncion(String nombre, TipoSemantico retorno, List<TipoSemantico> parametros, List<Boolean> porReferencia, CategoriaSimbolo categoria, String propietario) {
        this(nombre, retorno, parametros, porReferencia, categoria, propietario, null);
    }

    public FirmaFuncion(String nombre, TipoSemantico retorno, List<TipoSemantico> parametros, List<Boolean> porReferencia, CategoriaSimbolo categoria, String propietario, String nombreInterno) {
        this.nombre = nombre;
        this.retorno = retorno;
        this.parametros = List.copyOf(parametros);
        this.porReferencia = List.copyOf(porReferencia);
        this.categoria = categoria;
        this.propietario = propietario;
        this.nombreInterno = nombreInterno;
    }

    public FirmaFuncion conNombreInterno(String nombreInterno) {
        return new FirmaFuncion(nombre, retorno, parametros, porReferencia, categoria, propietario, nombreInterno);
    }

    public String getNombre() {
        return nombre;
    }

    public TipoSemantico getRetorno() {
        return retorno;
    }

    public List<TipoSemantico> getParametros() {
        return parametros;
    }

    public List<Boolean> getPorReferencia() {
        return porReferencia;
    }

    public CategoriaSimbolo getCategoria() {
        return categoria;
    }

    public String getPropietario() {
        return propietario;
    }

    public String getNombreInterno() {
        return nombreInterno;
    }

    public int getCantidadParametros() {
        return parametros.size();
    }

    public boolean esConstructor() {
        return categoria == CategoriaSimbolo.CONSTRUCTOR;
    }

    public boolean mismaFirma(FirmaFuncion otra) {
        if (otra == null) {
            return false;
        }
        if (parametros.size() != otra.parametros.size()) {
            return false;
        }
        for (int i = 0; i < parametros.size(); i++) {
            if (!mismoTipo(parametros.get(i), otra.parametros.get(i))) {
                return false;
            }
        }
        return true;
    }

    public boolean coincidenciaExacta(List<TipoSemantico> argumentos) {
        if (argumentos == null) {
            return false;
        }
        if (parametros.size() != argumentos.size()) {
            return false;
        }
        for (int i = 0; i < parametros.size(); i++) {
            if (!mismoTipo(parametros.get(i), argumentos.get(i))) {
                return false;
            }
        }
        return true;
    }

    public boolean compatible(List<TipoSemantico> argumentos) {
        return compatible(argumentos, null);
    }

    public boolean compatible(List<TipoSemantico> argumentos, TablaTipos tablaTipos) {
        if (argumentos == null) {
            return false;
        }
        if (parametros.size() != argumentos.size()) {
            return false;
        }
        for (int i = 0; i < parametros.size(); i++) {
            if (!CompatibilidadTipos.esAsignable(parametros.get(i), argumentos.get(i), tablaTipos)) {
                return false;
            }
        }
        return true;
    }

    private static boolean mismoTipo(TipoSemantico a, TipoSemantico b) {
        if (a == null || b == null) {
            return false;
        }
        if (a.getTipo() != b.getTipo()) {
            return false;
        }
        if (a.getDimensiones() != b.getDimensiones()) {
            return false;
        }
        if (a.getNombreTipo() == null || b.getNombreTipo() == null) {
            return a.getNombreTipo() == b.getNombreTipo();
        }
        return a.getNombreTipo().equals(b.getNombreTipo());
    }
}
