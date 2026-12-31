package cunoc.compi2.c3d_resistance.riscv.generacion.operandos;

import cunoc.compi2.c3d_resistance.c3d.Cuadrupla;
import cunoc.compi2.c3d_resistance.c3d.Operando;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class EtiquetasRiscV {

    private final Set<String> binarios;
    private final NombreOperandoRiscV nombres;
    private final Set<String> definidas;

    public EtiquetasRiscV(NombreOperandoRiscV nombres) {
        this.nombres = nombres;
        this.definidas = new HashSet<>();
        this.binarios = new HashSet<>();
        this.binarios.add("+");
        this.binarios.add("-");
        this.binarios.add("*");
        this.binarios.add("/");
        this.binarios.add("%");
        this.binarios.add("==");
        this.binarios.add("!=");
        this.binarios.add("<");
        this.binarios.add("<=");
        this.binarios.add(">");
        this.binarios.add(">=");
        this.binarios.add("&&");
        this.binarios.add("||");
    }

    public void recolectar(List<Cuadrupla> cuadruplas) {
        definidas.clear();
        if (cuadruplas == null) {
            return;
        }
        for (Cuadrupla c : cuadruplas) {
            if ("label".equals(c.getOperacion()) && c.getResultado() != null
                    && c.getResultado().getValor() != null && !c.getResultado().getValor().isBlank()) {
                definidas.add(c.getResultado().getValor());
            }
        }
    }

    public String destino(Operando operando) {
        if (operando == null || operando.getValor() == null || operando.getValor().isBlank()) {
            return "L0";
        }
        return nombres.normalizar(operando.getValor());
    }

    public String objetivoPendiente(Cuadrupla c) {
        String op = c.getOperacion() == null ? "" : c.getOperacion();
        boolean esSalto = op.equals("goto") || op.equals("if_false") || op.equals("if_true")
                || op.equals("ret_if")
                || (op.startsWith("if") && op.length() > 2 && binarios.contains(op.substring(2)));
        if (!esSalto) {
            return null;
        }
        Operando target = c.getResultado();
        if (target == null || target.getValor() == null || target.getValor().isBlank()) {
            return null;
        }
        if (definidas.contains(target.getValor())) {
            return null;
        }
        definidas.add(target.getValor());
        return nombres.normalizar(target.getValor());
    }

    public boolean esBinario(String op) {
        return binarios.contains(op);
    }
}
