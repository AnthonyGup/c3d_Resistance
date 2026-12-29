package cunoc.compi2.c3d_resistance.generador;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import cunoc.compi2.c3d_resistance.c3d.Cuadrupla;
import cunoc.compi2.c3d_resistance.c3d.Operando;
import cunoc.compi2.c3d_resistance.c3d.TipoOperando;

public class GeneradorC {

    private static final Set<String> BINARIOS = Set.of(
            "+", "-", "*", "/", "%",
            "==", "!=", "<", "<=", ">", ">=", "&&", "||"
    );

    public String generar(List<Cuadrupla> cuadruplas) {
        List<String> lineas = new ArrayList<>();
        lineas.add("#include <stdio.h>");
        lineas.add("");
        lineas.add("double stack[1000000];");
        lineas.add("double heap[1000000];");
        lineas.add("int P;");
        lineas.add("int H;");
        lineas.add("int R;");
        lineas.add("double A0;");
        for (String temporal : recolectarTemporales(cuadruplas)) {
            lineas.add("double " + temporal + ";");
        }
        lineas.add("char c3d_char;");
        lineas.add("");
        lineas.add("int main(void) {");
        // Sin buffer para que los mensajes salgan antes de que el programa espere una entrada.
        lineas.add("    setvbuf(stdout, NULL, _IONBF, 0);");
        lineas.add("    P = 0;");
        lineas.add("    R = 0;");
        lineas.add("    A0 = 0;");
        Set<String> etiquetasDefinidas = new HashSet<>();
        for (Cuadrupla c : cuadruplas) {
            if ("label".equals(c.getOperacion()) && c.getResultado() != null
                    && c.getResultado().getValor() != null && !c.getResultado().getValor().isBlank()) {
                etiquetasDefinidas.add(c.getResultado().getValor());
            }
        }
        for (Cuadrupla c : cuadruplas) {
            String objetivo = etiquetaObjetivo(c);
            if (objetivo != null && !etiquetasDefinidas.contains(objetivo)) {
                lineas.add("    " + objetivo + ":;");
                etiquetasDefinidas.add(objetivo);
            }
            lineas.add("    " + traducir(c) + ";");
        }
        lineas.add("    L0:;");
        lineas.add("    return 0;");
        lineas.add("}");
        return String.join("\n", lineas) + "\n";
    }

    private String traducir(Cuadrupla c) {
        String op = c.getOperacion() == null ? "" : c.getOperacion();

        if (op.equals("label")) {
            return destino(c.getResultado()) + ":";
        }
        if (op.equals("goto")) {
            return "goto " + destino(c.getResultado());
        }
        if (op.equals("if_false")) {
            if (c.getArg2() != null && c.getArg2().getValor() != null && !c.getArg2().getValor().isBlank()) {
                return "if (" + valor(c.getArg1()) + " >= " + valor(c.getArg2()) + ") goto " + destino(c.getResultado());
            }
            return "if (" + valor(c.getArg1()) + " == 0) goto " + destino(c.getResultado());
        }
        if (op.equals("if_true")) {
            return "if (" + valor(c.getArg1()) + " != 0) goto " + destino(c.getResultado());
        }
        if (op.equals("ret_if")) {
            return "if (R == " + valor(c.getArg1()) + ") goto " + destino(c.getResultado());
        }
        if (op.startsWith("if") && op.length() > 2 && BINARIOS.contains(op.substring(2))) {
            String relacion = op.substring(2);
            return "if (" + valor(c.getArg1()) + " " + relacion + " " + valor(c.getArg2()) + ") goto " + destino(c.getResultado());
        }
        if (op.equals("=")) {
            return valor(c.getResultado()) + " = " + valor(c.getArg1());
        }
        if (op.equals("=s")) {
            return valor(c.getResultado()) + " = stack[(int)" + valor(c.getArg1()) + "]";
        }
        if (op.equals("s=")) {
            return "stack[(int)" + valor(c.getResultado()) + "] = " + valor(c.getArg1());
        }
        if (op.equals("=h")) {
            return valor(c.getResultado()) + " = heap[(int)" + valor(c.getArg1()) + "]";
        }
        if (op.equals("h=")) {
            return "heap[(int)" + valor(c.getResultado()) + "] = " + valor(c.getArg1());
        }
        if (op.equals("print_c")) {
            return "printf(\"%c\", (char)((int)" + valor(c.getArg1()) + "))";
        }
        if (op.equals("print_d")) {
            return "printf(\"%d\", (int)" + valor(c.getArg1()) + ")";
        }
        if (op.equals("print_f")) {
            return "printf(\"%f\", " + valor(c.getArg1()) + ")";
        }
        if (op.equals("print_int")) {
            return "printf(\"%d\", (int)" + valor(c.getArg1()) + ")";
        }
        if (op.equals("print_float")) {
            return "printf(\"%f\", (double)" + valor(c.getArg1()) + ")";
        }
        if (op.equals("print_char")) {
            return "printf(\"%c\", (char)((int)" + valor(c.getArg1()) + "))";
        }
        if (op.equals("read_int")) {
            return "scanf(\"%lf\", &" + valor(c.getResultado()) + ")";
        }
        if (op.equals("read_float")) {
            return "scanf(\"%lf\", &" + valor(c.getResultado()) + ")";
        }
        if (op.equals("read_raw")) {
            return valor(c.getResultado()) + " = getchar()";
        }
        if (op.equals("read_char")) {
            return "scanf(\" %c\", &c3d_char), " + valor(c.getResultado()) + " = c3d_char";
        }
        if (op.equals("a_int")) {
            return valor(c.getResultado()) + " = (int)" + valor(c.getArg1());
        }
        if (op.equals("mod")) {
            return valor(c.getResultado()) + " = (int)" + valor(c.getArg1()) + " % (int)" + valor(c.getArg2());
        }
        if (op.equals("!")) {
            return valor(c.getResultado()) + " = !(" + valor(c.getArg1()) + ")";
        }
        if (op.equals("uminus")) {
            return valor(c.getResultado()) + " = -(" + valor(c.getArg1()) + ")";
        }
        if (BINARIOS.contains(op)) {
            return valor(c.getResultado()) + " = " + valor(c.getArg1()) + " " + op + " " + valor(c.getArg2());
        }
        return "/* op no soportada: " + op + " */";
    }

    private String etiquetaObjetivo(Cuadrupla c) {
        String op = c.getOperacion() == null ? "" : c.getOperacion();
        boolean esSalto = op.equals("goto") || op.equals("if_false") || op.equals("if_true")
                || op.equals("ret_if")
                || (op.startsWith("if") && op.length() > 2 && BINARIOS.contains(op.substring(2)));
        if (!esSalto) {
            return null;
        }
        Operando target = c.getResultado();
        if (target == null || target.getValor() == null || target.getValor().isBlank()) {
            return null;
        }
        return target.getValor();
    }

    private String destino(Operando operando) {
        if (operando == null || operando.getValor() == null || operando.getValor().isBlank()) {
            return "L0";
        }
        return operando.getValor();
    }

    private String valor(Operando operando) {
        if (operando == null || operando.getValor() == null || operando.getValor().isBlank()) {
            return "-";
        }
        String v = operando.getValor();
        if (operando.getTipo() == TipoOperando.TEMPORAL) {
            return v.replace(':', '_');
        }
        if (operando.getTipo() == TipoOperando.VARIABLE) {
            if (v.equals("P") || v.equals("H") || v.equals("R") || v.equals("A0")) {
                return v;
            }
            return v.replace(':', '_');
        }
        return v;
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
        if (operando.getValor() == null || operando.getValor().isBlank()) {
            return;
        }
        nombres.add(operando.getValor());
    }
}
