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

    /** Identificador que cada objeto guarda en su primera celda para el despacho dinamico. */
    public int idClase(String nombre) {
        return new ArrayList<>(clases.keySet()).indexOf(nombre) + 1;
    }

    // Primero la clase raiz, para que los atributos heredados conserven su posicion en las hijas.
    private List<InfoClase> cadenaHerencia(String nombreClase) {
        List<InfoClase> cadena = new ArrayList<>();
        Set<String> visitadas = new HashSet<>();
        InfoClase clase = clases.get(nombreClase);
        while (clase != null && visitadas.add(clase.getNombre())) {
            cadena.add(0, clase);
            clase = clase.getSuperclase() == null ? null : clases.get(clase.getSuperclase());
        }
        return cadena;
    }

    public int tamanoObjeto(String nombreClase) {
        int tamano = 1;
        for (InfoClase clase : cadenaHerencia(nombreClase)) {
            tamano += clase.getAtributos().size();
        }
        return tamano;
    }

    public int offsetAtributo(String nombreClase, String atributo) {
        int base = 1;
        int encontrado = 0;
        for (InfoClase clase : cadenaHerencia(nombreClase)) {
            int posicion = new ArrayList<>(clase.getAtributos().keySet()).indexOf(atributo);
            if (posicion >= 0) {
                encontrado = base + posicion;
            }
            base += clase.getAtributos().size();
        }
        return encontrado;
    }

    /** Etiqueta que atiende la firma en la clase o sus hijas, con los ids de clase que la usan. */
    public Map<String, List<Integer>> implementaciones(String nombreClase, FirmaFuncion firma) {
        Map<String, List<Integer>> resultado = new LinkedHashMap<>();
        for (String subclase : clases.keySet()) {
            if (!esSubtipo(subclase, nombreClase)) {
                continue;
            }
            for (FirmaFuncion candidata : buscarMetodos(subclase, firma.getNombre())) {
                if (candidata.mismaFirma(firma)) {
                    resultado.computeIfAbsent(candidata.getNombreInterno(), k -> new ArrayList<>())
                            .add(idClase(subclase));
                    break;
                }
            }
        }
        return resultado;
    }

    /** 'desde' es la clase que accede al miembro, o null si accede Pig Latin. */
    public boolean esAccesible(String claseObjeto, String miembro, String desde, String paqueteDesde) {
        List<InfoClase> cadena = cadenaHerencia(claseObjeto);
        for (int i = cadena.size() - 1; i >= 0; i--) {
            InfoClase duena = cadena.get(i);
            String visibilidad = duena.getVisibilidad(miembro);
            if (visibilidad == null) {
                continue;
            }
            boolean mismoPaquete = duena.getPaquete().equals(paqueteDesde);
            return switch (visibilidad) {
                case "public" -> true;
                case "private" -> duena.getNombre().equals(desde);
                case "protected" -> mismoPaquete || (desde != null && esSubtipo(desde, duena.getNombre()));
                // Sin modificador se trata como publico: los proyectos sin encapsulamiento deben compilar.
                default -> true;
            };
        }
        return true;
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
