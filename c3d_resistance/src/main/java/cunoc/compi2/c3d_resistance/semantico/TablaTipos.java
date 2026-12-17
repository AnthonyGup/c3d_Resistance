package cunoc.compi2.c3d_resistance.semantico;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class TablaTipos {

    private final Map<String, List<FirmaFuncion>> funciones;
    private final Map<String, InfoEstructura> estructuras;
    private final Map<String, InfoClase> clases;

    public TablaTipos() {
        this.funciones = new LinkedHashMap<>();
        this.estructuras = new LinkedHashMap<>();
        this.clases = new LinkedHashMap<>();
    }

    public FirmaFuncion registrarFuncion(FirmaFuncion firma) {
        List<FirmaFuncion> firmas = funciones.get(firma.getNombre());
        if (firmas == null) {
            firmas = new ArrayList<>();
            funciones.put(firma.getNombre(), firmas);
        }
        for (FirmaFuncion existente : firmas) {
            if (existente.mismaFirma(firma)) {
                return null;
            }
        }
        String nombreInterno = firma.getNombreInterno();
        if (nombreInterno == null) {
            nombreInterno = firma.getNombre() + "_" + (firmas.size() + 1);
        }
        FirmaFuncion registrada = firma.conNombreInterno(nombreInterno);
        firmas.add(registrada);
        return registrada;
    }

    public boolean registrarEstructura(InfoEstructura estructura) {
        if (estructuras.containsKey(estructura.getNombre())) {
            return false;
        }
        estructuras.put(estructura.getNombre(), estructura);
        return true;
    }

    public boolean registrarClase(InfoClase clase) {
        if (clases.containsKey(clase.getNombre())) {
            return false;
        }
        clases.put(clase.getNombre(), clase);
        return true;
    }

    public List<FirmaFuncion> buscarFunciones(String nombre) {
        List<FirmaFuncion> firmas = funciones.get(nombre);
        if (firmas == null) {
            return List.of();
        }
        return List.copyOf(firmas);
    }

    public List<FirmaFuncion> buscarMetodos(String nombreClase, String nombreMetodo) {
        List<FirmaFuncion> resultado = new ArrayList<>();
        Set<String> visitadas = new HashSet<>();
        InfoClase clase = clases.get(nombreClase);
        while (clase != null && visitadas.add(clase.getNombre())) {
            for (FirmaFuncion firma : clase.buscarMetodos(nombreMetodo)) {
                if (!contieneFirma(resultado, firma)) {
                    resultado.add(firma);
                }
            }
            if (clase.getSuperclase() == null) {
                break;
            }
            clase = clases.get(clase.getSuperclase());
        }
        return resultado;
    }

    public List<FirmaFuncion> buscarConstructores(String nombreClase) {
        InfoClase clase = clases.get(nombreClase);
        if (clase == null) {
            return List.of();
        }
        return clase.buscarConstructores();
    }

    public TipoSemantico buscarCampo(TipoSemantico tipo, String nombreCampo) {
        if (tipo == null) {
            return null;
        }
        if (tipo.esArreglo()) {
            return null;
        }
        if (tipo.getNombreTipo() == null) {
            return null;
        }
        InfoEstructura estructura = estructuras.get(tipo.getNombreTipo());
        if (estructura != null) {
            return estructura.buscarCampo(nombreCampo);
        }
        Set<String> visitadas = new HashSet<>();
        InfoClase clase = clases.get(tipo.getNombreTipo());
        while (clase != null && visitadas.add(clase.getNombre())) {
            TipoSemantico atributo = clase.buscarAtributo(nombreCampo);
            if (atributo != null) {
                return atributo;
            }
            if (clase.getSuperclase() == null) {
                break;
            }
            clase = clases.get(clase.getSuperclase());
        }
        return null;
    }

    public InfoEstructura buscarEstructura(String nombre) {
        return estructuras.get(nombre);
    }

    public InfoClase buscarClase(String nombre) {
        return clases.get(nombre);
    }

    public boolean existeTipo(String nombre) {
        return estructuras.containsKey(nombre) || clases.containsKey(nombre);
    }

    public TipoSemantico buscarTipo(String nombre) {
        if (existeTipo(nombre)) {
            return TipoSemantico.struct(nombre);
        }
        return null;
    }

    public boolean esSubtipo(String nombreSubtipo, String nombreSupertipo) {
        if (nombreSubtipo == null || nombreSupertipo == null) {
            return false;
        }
        if (nombreSubtipo.equals(nombreSupertipo)) {
            return true;
        }
        Set<String> visitadas = new HashSet<>();
        InfoClase clase = clases.get(nombreSubtipo);
        while (clase != null && visitadas.add(clase.getNombre())) {
            String superclase = clase.getSuperclase();
            if (superclase == null) {
                return false;
            }
            if (superclase.equals(nombreSupertipo)) {
                return true;
            }
            clase = clases.get(superclase);
        }
        return false;
    }

    public Map<String, List<FirmaFuncion>> getFunciones() {
        return java.util.Collections.unmodifiableMap(funciones);
    }

    public Map<String, InfoEstructura> getEstructuras() {
        return java.util.Collections.unmodifiableMap(estructuras);
    }

    public Map<String, InfoClase> getClases() {
        return java.util.Collections.unmodifiableMap(clases);
    }

    private boolean contieneFirma(List<FirmaFuncion> firmas, FirmaFuncion firma) {
        for (FirmaFuncion existente : firmas) {
            if (existente.mismaFirma(firma)) {
                return true;
            }
        }
        return false;
    }
}
