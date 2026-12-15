package cunoc.compi2.c3d_resistance.semantico;

import java.util.Iterator;

public class Pila<T> implements Iterable<T> {

    private NodoPila<T> cima;
    private int tamano;

    private static class NodoPila<T> {

        private final T valor;
        private final NodoPila<T> siguiente;

        private NodoPila(T valor, NodoPila<T> siguiente) {
            this.valor = valor;
            this.siguiente = siguiente;
        }
    }

    public void apilar(T valor) {
        NodoPila<T> nuevo = new NodoPila<>(valor, cima);
        cima = nuevo;
        tamano = tamano + 1;
    }

    public T desapilar() {
        T valor = cima.valor;
        cima = cima.siguiente;
        tamano = tamano - 1;
        return valor;
    }

    public T cima() {
        return cima.valor;
    }

    public boolean estaVacia() {
        return cima == null;
    }

    public int getTamano() {
        return tamano;
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {

            private NodoPila<T> actual = cima;

            @Override
            public boolean hasNext() {
                return actual != null;
            }

            @Override
            public T next() {
                T valor = actual.valor;
                actual = actual.siguiente;
                return valor;
            }
        };
    }
}
