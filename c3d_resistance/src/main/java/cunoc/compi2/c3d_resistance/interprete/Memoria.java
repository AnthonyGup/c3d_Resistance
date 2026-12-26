package cunoc.compi2.c3d_resistance.interprete;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Memoria {

    private final List<Valor> stack;
    private final Map<Integer, Valor> heap;
    private int siguienteDireccionHeap;

    public Memoria() {
        this.stack = new ArrayList<>();
        this.heap = new HashMap<>();
        this.siguienteDireccionHeap = 0;
    }

    public void asegurarTamanoStack(int tamano) {
        while (stack.size() < tamano) {
            stack.add(Valor.nulo());
        }
    }

    public Valor leerStack(int direccion) {
        asegurarTamanoStack(direccion + 1);
        return stack.get(direccion);
    }

    public void escribirStack(int direccion, Valor valor) {
        asegurarTamanoStack(direccion + 1);
        stack.set(direccion, valor);
    }

    public int asignarHeap() {
        int dir = siguienteDireccionHeap;
        siguienteDireccionHeap++;
        return dir;
    }

    public Valor leerHeap(int direccion) {
        return heap.getOrDefault(direccion, Valor.nulo());
    }

    public void escribirHeap(int direccion, Valor valor) {
        heap.put(direccion, valor);
    }

    public int tamanoStack() {
        return stack.size();
    }

    public int tamanoHeap() {
        return siguienteDireccionHeap;
    }

    public void limpiar() {
        stack.clear();
        heap.clear();
        siguienteDireccionHeap = 0;
    }
}