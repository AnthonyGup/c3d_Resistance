package cunoc.compi2.c3d_resistance.riscv.generacion;

import java.util.ArrayList;
import java.util.List;

public class EmisorRiscV {

    private final List<String> datos;
    private final List<String> texto;

    public EmisorRiscV() {
        this.datos = new ArrayList<>();
        this.texto = new ArrayList<>();
    }

    public void dato(String linea) {
        datos.add(linea);
    }

    public void ins(String linea) {
        texto.add("    " + linea);
    }

    public void etiqueta(String nombre) {
        texto.add(nombre + ":");
    }

    public void crudo(String linea) {
        texto.add(linea);
    }

    public String construir() {
        StringBuilder sb = new StringBuilder();
        sb.append(".data\n");
        for (String linea : datos) {
            sb.append(linea).append("\n");
        }
        sb.append("\n.text\n");
        sb.append(".globl main\n");
        for (String linea : texto) {
            sb.append(linea).append("\n");
        }
        return sb.toString();
    }
}
