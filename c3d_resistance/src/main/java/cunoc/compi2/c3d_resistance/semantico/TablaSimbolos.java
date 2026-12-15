package cunoc.compi2.c3d_resistance.semantico;

public class TablaSimbolos {

    private final Pila<Ambito> ambitos;

    public TablaSimbolos() {
        this.ambitos = new Pila<>();
        this.ambitos.apilar(new Ambito());
    }

    public void abrirAmbito() {
        ambitos.apilar(new Ambito());
    }

    public void cerrarAmbito() {
        if (ambitos.getTamano() > 1) {
            ambitos.desapilar();
        }
    }

    public boolean declarar(Simbolo simbolo) {
        return ambitos.cima().declarar(simbolo);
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
}
