package cunoc.compi2.c3d_resistance.semantico;

import java.util.ArrayList;
import java.util.List;

public class TablaSimbolos {

    private final Pila<Ambito> ambitos;
    private final List<RegistroSimbolo> registros;

    public TablaSimbolos() {
        this.ambitos = new Pila<>();
        this.registros = new ArrayList<>();
        this.ambitos.apilar(new Ambito("global"));
    }

    public void abrirAmbito() {
        abrirAmbito("bloque");
    }

    public void abrirAmbito(String nombre) {
        ambitos.apilar(new Ambito(nombre));
    }

    public void cerrarAmbito() {
        if (ambitos.getTamano() > 1) {
            ambitos.desapilar();
        }
    }

    public boolean declarar(Simbolo simbolo) {
        boolean declarado = ambitos.cima().declarar(simbolo);
        if (declarado) {
            registros.add(new RegistroSimbolo(simbolo, ambitos.cima().getNombre()));
        }
        return declarado;
    }

    public Simbolo resolver(String nombre) {
        for (Ambito ambito : ambitos) {
            Simbolo simbolo = ambito.obtener(nombre);
            if (simbolo != null) {
                return simbolo;
            }
        }
        return null;
    }

    public Simbolo resolverActual(String nombre) {
        return ambitos.cima().obtener(nombre);
    }

    public List<RegistroSimbolo> getRegistros() {
        return List.copyOf(registros);
    }
}
