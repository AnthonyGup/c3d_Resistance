package cunoc.compi2.c3d_resistance.semantico.pila;

import java.util.Iterator;

public class Pila<T> implements Iterable<T> {

    private NodoPila<T> cima;
    private int tamano;

    public void apilar(T valor) {
        NodoPila<T> nuevo = new NodoPila<>(valor, cima);
        cima = nuevo;
        tamano++;
    }

    public T desapilar() {
        T valor = cima.getValor();
        cima = cima.getSiguiente();
        tamano--;
        return valor;
    }

    public T cima() {
        return cima.getValor();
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
                T valor = actual.getValor();
                actual = actual.getSiguiente();
                return valor;
            }
        };
    }

    public void apl() {

    }
}
