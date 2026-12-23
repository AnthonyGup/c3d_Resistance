package cunoc.compi2.c3d_resistance.generador;

import cunoc.compi2.c3d_resistance.c3d.Cuadrupla;
import cunoc.compi2.c3d_resistance.c3d.Operando;
import cunoc.compi2.c3d_resistance.c3d.TipoOperando;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class GeneradorC {

    public String generar(List<Cuadrupla> cuadruplas) {
        StringBuilder c = new StringBuilder();
        c.append("#include <stdio.h>\n");
        c.append("#include <math.h>\n");
        c.append("\n");
        c.append("double stack[100000];\n");
        c.append("double heap[100000];\n");
        c.append("int P;\n");
        c.append("int H;\n");
        c.append("\n");
        List<String> temporales = recolectarTemporales(cuadruplas);
        for (String temporal : temporales) {
            c.append("double ");
            c.append(temporal);
            c.append(";\n");
        }
        if (!temporales.isEmpty()) {
            c.append("\n");
        }
        c.append("int main(void) {\n");
        c.append("    P = 0;\n");
        c.append("    H = 0;\n");
        if (cuadruplas != null) {
            for (Cuadrupla cuadrupla : cuadruplas) {
                String linea = generarLinea(cuadrupla);
                if (linea.isEmpty()) {
                    continue;
                }
                if (esEtiqueta(cuadrupla)) {
                    c.append(linea);
                    c.append("\n");
                } else {
                    c.append("    ");
                    c.append(linea);
                    c.append("\n");
                }
            }
        }
        c.append("    return 0;\n");
        c.append("}\n");
        return c.toString();
    }

    private boolean esEtiqueta(Cuadrupla cuadrupla) {
        String op = cuadrupla.getOperacion() == null ? "" : cuadrupla.getOperacion();
        return op.equals("label");
    }

    private String generarLinea(Cuadrupla cuadrupla) {
        String op = cuadrupla.getOperacion() == null ? "" : cuadrupla.getOperacion();
        String a1 = valor(cuadrupla.getArg1());
        String a2 = valor(cuadrupla.getArg2());
        String res = valor(cuadrupla.getResultado());
        if (op.equals("label")) {
            return destino(res) + ":";
        }
        if (op.equals("goto")) {
            return "goto " + destino(res) + ";";
        }
        if (op.equals("if_false")) {
            return "if (" + a1 + " == 0) goto " + destino(res) + ";";
        }
        if (op.equals("if_true")) {
            return "if (" + a1 + " != 0) goto " + destino(res) + ";";
        }
        if (op.startsWith("if") && op.length() > 2) {
            String rel = op.substring(2);
            return "if (" + a1 + " " + rel + " " + a2 + ") goto " + destino(res) + ";";
        }
        if (op.equals("if")) {
            return "if (" + a1 + " != 0) goto " + destino(res) + ";";
        }
        if (op.equals("=")) {
            return res + " = " + a1 + ";";
        }
        if (op.equals("uminus") || op.equals("menos")) {
            return res + " = -" + a1 + ";";
        }
        if (op.equals("!")) {
            return res + " = !" + a1 + ";";
        }
        if (op.equals("print_c")) {
            return "printf(\"%c\", (char)((int)" + a1 + "));";
        }
        if (op.equals("print_d")) {
            return "printf(\"%d\", (int)" + a1 + ");";
        }
        if (op.equals("print_f")) {
            return "printf(\"%f\", (double)" + a1 + ");";
        }
        if (op.equals("print_int")) {
            return "printf(\"%d\", (int)" + a1 + ");";
        }
        if (op.equals("print_float")) {
            return "printf(\"%f\", (double)" + a1 + ");";
        }
        if (op.equals("print_char")) {
            return "printf(\"%c\", (char)((int)" + a1 + "));";
        }
        if (op.equals("print_str")) {
            return "printf(\"%s\", " + a1 + ");";
        }
        if (op.equals("read_int")) {
            return "scanf(\"%lf\", &" + res + ");";
        }
        if (op.equals("read_float")) {
            return "scanf(\"%lf\", &" + res + ");";
        }
        if (op.equals("read_char")) {
            return "scanf(\" %c\", (char*)&" + res + ");";
        }
        if (op.equals("=[]")) {
            return res + " = heap[(int)(" + a1 + " + " + a2 + ")];";
        }
        if (op.equals("[]=")) {
            return "heap[(int)(" + res + " + " + a2 + ")] = " + a1 + ";";
        }
        if (esBinario(op)) {
            return res + " = " + a1 + " " + op + " " + a2 + ";";
        }
        return "";
    }

    private boolean esBinario(String op) {
        return op.equals("+")
                || op.equals("-")
                || op.equals("*")
                || op.equals("/")
                || op.equals("%")
                || op.equals("==")
                || op.equals("!=")
                || op.equals("<")
                || op.equals("<=")
                || op.equals(">")
                || op.equals(">=")
                || op.equals("&&")
                || op.equals("||");
    }

    private List<String> recolectarTemporales(List<Cuadrupla> cuadruplas) {
        Set<String> nombres = new LinkedHashSet<>();
        if (cuadruplas == null) {
            return new ArrayList<>();
        }
        for (Cuadrupla cuadrupla : cuadruplas) {
            recolectarTemporal(nombres, cuadrupla.getArg1());
            recolectarTemporal(nombres, cuadrupla.getArg2());
            recolectarTemporal(nombres, cuadrupla.getResultado());
        }
        return new ArrayList<>(nombres);
    }

    private void recolectarTemporal(Set<String> nombres, Operando operando) {
        if (operando == null) {
            return;
        }
        if (operando.getTipo() != TipoOperando.TEMPORAL) {
            return;
        }
        if (operando.getValor() == null) {
            return;
        }
        if (operando.getValor().isBlank()) {
            return;
        }
        nombres.add(operando.getValor());
    }

    private String destino(String valor) {
        if (valor == null || valor.isBlank() || valor.equals("-")) {
            return "L0";
        }
        return valor;
    }

    private String valor(Operando operando) {
        if (operando == null) {
            return "-";
        }
        if (operando.getValor() == null) {
            return "-";
        }
        return operando.getValor();
    }
}

