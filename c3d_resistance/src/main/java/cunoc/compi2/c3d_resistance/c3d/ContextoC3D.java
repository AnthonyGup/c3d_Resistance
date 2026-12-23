package cunoc.compi2.c3d_resistance.c3d;

import cunoc.compi2.c3d_resistance.semantico.Pila;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ContextoC3D {

    private final List<Cuadrupla> cuadruplas;
    private final Pila<String> etiquetasSalidaCiclo;
    private final Pila<String> etiquetasInicioCiclo;
    private final Pila<String> etiquetasSalidaBreak;
    private final Pila<Map<String, Integer>> variablesGuardadas;
    private final Pila<Map<String, TipoSemantico>> tiposGuardados;
    private final Pila<Integer> offsetsGuardados;
    private final Map<String, Integer> offsetsVariables;
    private final Map<String, TipoSemantico> tiposVariables;
    private final java.util.Set<String> funcionesGlobales;
    private int contadorTemporales;
    private int contadorEtiquetas;
    private int siguienteOffset;
    private String ambitoActual;
    private String claseActual;
    private String superclaseActual;

    public ContextoC3D() {
        this.cuadruplas = new ArrayList<>();
        this.etiquetasSalidaCiclo = new Pila<>();
        this.etiquetasInicioCiclo = new Pila<>();
        this.etiquetasSalidaBreak = new Pila<>();
        this.variablesGuardadas = new Pila<>();
        this.tiposGuardados = new Pila<>();
        this.offsetsGuardados = new Pila<>();
        this.offsetsVariables = new HashMap<>();
        this.tiposVariables = new HashMap<>();
        this.funcionesGlobales = new java.util.HashSet<>();
        this.contadorTemporales = 0;
        this.contadorEtiquetas = 0;
        this.siguienteOffset = 0;
        this.ambitoActual = "global";
    }

    public Operando nuevoTemporal() {
        contadorTemporales = contadorTemporales + 1;
        return new Operando(TipoOperando.TEMPORAL, "t" + contadorTemporales);
    }

    public String nuevaEtiqueta() {
        contadorEtiquetas = contadorEtiquetas + 1;
        return "L" + contadorEtiquetas;
    }

    public void emitir(String operacion, Operando arg1, Operando arg2, Operando resultado) {
        Cuadrupla cuadrupla = new Cuadrupla(operacion, arg1, arg2, resultado);
        cuadruplas.add(cuadrupla);
    }

    public Operando variable(String nombre) {
        return new Operando(TipoOperando.VARIABLE, ambitoActual + "::" + nombre);
    }

    public Operando literal(String valor) {
        return new Operando(TipoOperando.LITERAL, valor);
    }

    public Operando etiqueta(String valor) {
        return new Operando(TipoOperando.ETIQUETA, valor);
    }

    public Operando heap() {
        return new Operando(TipoOperando.VARIABLE, "H");
    }

    public Operando declararVariable(String nombre) {
        Integer offsetExistente = offsetsVariables.get(nombre);
        if (offsetExistente != null) {
            return direccionStack(offsetExistente);
        }
        int offset = siguienteOffset;
        offsetsVariables.put(nombre, offset);
        siguienteOffset = siguienteOffset + 1;
        return direccionStack(offset);
    }

    public Operando declararVariable(String nombre, TipoSemantico tipo) {
        Operando direccion = declararVariable(nombre);
        if (tipo != null) {
            tiposVariables.put(nombre, tipo);
        }
        return direccion;
    }

    public Operando direccionVariable(String nombre) {
        Integer offset = offsetsVariables.get(nombre);
        if (offset == null) {
            return declararVariable(nombre);
        }
        return direccionStack(offset);
    }

    public boolean tieneVariable(String nombre) {
        return offsetsVariables.containsKey(nombre);
    }

    public TipoSemantico tipoVariable(String nombre) {
        return tiposVariables.get(nombre);
    }

    private Operando direccionStack(int offset) {
        return new Operando(TipoOperando.VARIABLE, "stack[(int)P + " + offset + "]");
    }

    public void entrarAmbito(String ambito) {
        this.ambitoActual = ambito;
    }

    public void salirAmbito(String ambito) {
        this.ambitoActual = ambito;
    }

    public String getAmbitoActual() {
        return ambitoActual;
    }

    public void entrarClase(String nombre) {
        this.claseActual = nombre;
        this.superclaseActual = null;
    }

    public void entrarClase(String nombre, String superclase) {
        this.claseActual = nombre;
        this.superclaseActual = superclase;
    }

    public void salirClase() {
        this.claseActual = null;
        this.superclaseActual = null;
    }

    public String getClaseActual() {
        return claseActual;
    }

    public String getSuperclaseActual() {
        return superclaseActual;
    }

    public void registrarFuncionGlobal(String nombre) {
        funcionesGlobales.add(nombre);
    }

    public boolean esFuncionGlobal(String nombre) {
        return funcionesGlobales.contains(nombre);
    }

    public void entrarCiclo(String etiquetaInicio, String etiquetaSalida) {
        etiquetasInicioCiclo.apilar(etiquetaInicio);
        etiquetasSalidaCiclo.apilar(etiquetaSalida);
        etiquetasSalidaBreak.apilar(etiquetaSalida);
    }

    public void salirCiclo() {
        if (!etiquetasInicioCiclo.estaVacia()) {
            etiquetasInicioCiclo.desapilar();
        }
        if (!etiquetasSalidaCiclo.estaVacia()) {
            etiquetasSalidaCiclo.desapilar();
        }
        if (!etiquetasSalidaBreak.estaVacia()) {
            etiquetasSalidaBreak.desapilar();
        }
    }

    public String getEtiquetaInicioCiclo() {
        if (etiquetasInicioCiclo.estaVacia()) {
            return null;
        }
        return etiquetasInicioCiclo.cima();
    }

    public String getEtiquetaSalidaCiclo() {
        if (etiquetasSalidaCiclo.estaVacia()) {
            return null;
        }
        return etiquetasSalidaCiclo.cima();
    }

    public void entrarBreak(String etiquetaSalida) {
        etiquetasSalidaBreak.apilar(etiquetaSalida);
    }

    public void salirBreak() {
        if (!etiquetasSalidaBreak.estaVacia()) {
            etiquetasSalidaBreak.desapilar();
        }
    }

    public String getEtiquetaSalidaBreak() {
        if (etiquetasSalidaBreak.estaVacia()) {
            return null;
        }
        return etiquetasSalidaBreak.cima();
    }

    public void entrarFuncion() {
        variablesGuardadas.apilar(new HashMap<>(offsetsVariables));
        tiposGuardados.apilar(new HashMap<>(tiposVariables));
        offsetsGuardados.apilar(siguienteOffset);
        offsetsVariables.clear();
        tiposVariables.clear();
        siguienteOffset = 0;
    }

    public void salirFuncion() {
        if (!variablesGuardadas.estaVacia()) {
            Map<String, Integer> guardadas = variablesGuardadas.desapilar();
            offsetsVariables.clear();
            offsetsVariables.putAll(guardadas);
        }
        if (!tiposGuardados.estaVacia()) {
            Map<String, TipoSemantico> guardados = tiposGuardados.desapilar();
            tiposVariables.clear();
            tiposVariables.putAll(guardados);
        }
        if (!offsetsGuardados.estaVacia()) {
            siguienteOffset = offsetsGuardados.desapilar();
        }
    }

    public List<Cuadrupla> getCuadruplas() {
        return List.copyOf(cuadruplas);
    }
}
