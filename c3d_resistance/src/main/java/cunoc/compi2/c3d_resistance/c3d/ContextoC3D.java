package cunoc.compi2.c3d_resistance.c3d;

import cunoc.compi2.c3d_resistance.semantico.Pila;
import java.util.ArrayList;
import java.util.List;

public class ContextoC3D {

    private final List<Cuadrupla> cuadruplas;
    private final Pila<String> etiquetasSalidaCiclo;
    private final Pila<String> etiquetasInicioCiclo;
    private int contadorTemporales;
    private int contadorEtiquetas;
    private String ambitoActual;

    public ContextoC3D() {
        this.cuadruplas = new ArrayList<>();
        this.etiquetasSalidaCiclo = new Pila<>();
        this.etiquetasInicioCiclo = new Pila<>();
        this.contadorTemporales = 0;
        this.contadorEtiquetas = 0;
        this.ambitoActual = "global";
    }

    public Operando nuevoTemporal() {
        contadorTemporales = contadorTemporales + 1;
        return new Operando(TipoOperando.TEMPORAL, "t" + contadorTemporales);
    }

    public Operando nuevaEtiqueta() {
        contadorEtiquetas = contadorEtiquetas + 1;
        return new Operando(TipoOperando.ETIQUETA, "L" + contadorEtiquetas);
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

    public void entrarAmbito(String ambito) {
        this.ambitoActual = ambito;
    }

    public void salirAmbito(String ambito) {
        this.ambitoActual = ambito;
    }

    public String getAmbitoActual() {
        return ambitoActual;
    }

    public void entrarCiclo(String etiquetaInicio, String etiquetaSalida) {
        etiquetasInicioCiclo.apilar(etiquetaInicio);
        etiquetasSalidaCiclo.apilar(etiquetaSalida);
    }

    public void salirCiclo() {
        if (!etiquetasInicioCiclo.estaVacia()) {
            etiquetasInicioCiclo.desapilar();
        }
        if (!etiquetasSalidaCiclo.estaVacia()) {
            etiquetasSalidaCiclo.desapilar();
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

    public List<Cuadrupla> getCuadruplas() {
        return List.copyOf(cuadruplas);
    }
}
