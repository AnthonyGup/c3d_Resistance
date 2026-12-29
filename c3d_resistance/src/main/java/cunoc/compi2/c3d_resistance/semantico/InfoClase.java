package cunoc.compi2.c3d_resistance.semantico;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class InfoClase {

    private final String nombre;
    private final String superclase;
    private final LinkedHashMap<String, TipoSemantico> atributos;
    private final LinkedHashMap<String, List<FirmaFuncion>> metodos;
    private final List<FirmaFuncion> constructores;
    // Atributos por nombre y metodos por nombre interno.
    private final Map<String, String> visibilidades = new java.util.HashMap<>();
    private String paquete = "";

    public void setVisibilidad(String miembro, String visibilidad) {
        visibilidades.put(miembro, visibilidad);
    }

    public String getVisibilidad(String miembro) {
        return visibilidades.get(miembro);
    }

    public String getPaquete() {
        return paquete;
    }

    public void setPaquete(String paquete) {
        this.paquete = paquete;
    }

    public InfoClase(String nombre, String superclase) {
        this.nombre = nombre;
        this.superclase = superclase;
        this.atributos = new LinkedHashMap<>();
        this.metodos = new LinkedHashMap<>();
        this.constructores = new ArrayList<>();
    }

    public boolean agregarAtributo(String nombre, TipoSemantico tipo) {
        if (atributos.containsKey(nombre)) {
            return false;
        }
        atributos.put(nombre, tipo);
        return true;
    }

    public FirmaFuncion agregarMetodo(FirmaFuncion firma) {
        List<FirmaFuncion> firmas = metodos.get(firma.getNombre());
        if (firmas == null) {
            firmas = new ArrayList<>();
            metodos.put(firma.getNombre(), firmas);
        }
        for (FirmaFuncion existente : firmas) {
            if (existente.mismaFirma(firma)) {
                return null;
            }
        }
        String nombreInterno = firma.getNombreInterno();
        if (nombreInterno == null) {
            nombreInterno = nombre + "_" + firma.getNombre() + "_" + (firmas.size() + 1);
        }
        FirmaFuncion registrada = firma.conNombreInterno(nombreInterno);
        firmas.add(registrada);
        return registrada;
    }

    public FirmaFuncion agregarConstructor(FirmaFuncion firma) {
        for (FirmaFuncion existente : constructores) {
            if (existente.mismaFirma(firma)) {
                return null;
            }
        }
        String nombreInterno = firma.getNombreInterno();
        if (nombreInterno == null) {
            nombreInterno = nombre + "_ctor_" + (constructores.size() + 1);
        }
        FirmaFuncion registrada = firma.conNombreInterno(nombreInterno);
        constructores.add(registrada);
        return registrada;
    }

    public TipoSemantico buscarAtributo(String nombre) {
        return atributos.get(nombre);
    }

    public boolean existeAtributo(String nombre) {
        return atributos.containsKey(nombre);
    }

    public List<FirmaFuncion> buscarMetodos(String nombre) {
        List<FirmaFuncion> firmas = metodos.get(nombre);
        if (firmas == null) {
            return List.of();
        }
        return List.copyOf(firmas);
    }

    public List<FirmaFuncion> buscarConstructores() {
        return List.copyOf(constructores);
    }

    public String getNombre() {
        return nombre;
    }

    public String getSuperclase() {
        return superclase;
    }

    public Map<String, TipoSemantico> getAtributos() {
        return Collections.unmodifiableMap(atributos);
    }

    public Map<String, List<FirmaFuncion>> getMetodos() {
        return Collections.unmodifiableMap(metodos);
    }

    public List<FirmaFuncion> getConstructores() {
        return List.copyOf(constructores);
    }
}
