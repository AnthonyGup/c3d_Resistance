package cunoc.compi2.c3d_resistance.semantico.pila;

public class NodoPila<T> {

    private final T valor;
    private final NodoPila<T> siguiente;

    public NodoPila(T valor, NodoPila<T> siguiente) {
        this.valor = valor;
        this.siguiente = siguiente;
    }

    public T getValor() {
        return valor;
    }

    public NodoPila<T> getSiguiente() {
        return siguiente;
    }
}
