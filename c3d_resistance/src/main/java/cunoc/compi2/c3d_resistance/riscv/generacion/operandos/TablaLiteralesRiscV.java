package cunoc.compi2.c3d_resistance.riscv.generacion.operandos;

import cunoc.compi2.c3d_resistance.c3d.Cuadrupla;
import cunoc.compi2.c3d_resistance.c3d.Operando;
import cunoc.compi2.c3d_resistance.c3d.TipoOperando;
import cunoc.compi2.c3d_resistance.riscv.generacion.EmisorRiscV;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.LinkedHashMap;

public class TablaLiteralesRiscV {

    private final Map<String, String> etiquetas;
    private int dblCounter = 0;

    public TablaLiteralesRiscV() {
        this.etiquetas = new LinkedHashMap<>();
        this.dblCounter = 0;
    }

    public void recolectar(List<Cuadrupla> cuadruplas) {
        etiquetas.clear();
        if (cuadruplas == null) {
            return;
        }
        for (Cuadrupla c : cuadruplas) {
            registrar(c.getArg1());
            registrar(c.getArg2());
        }
    }

    public String etiqueta(String literal) {
        if (etiquetas.containsKey(literal)) {
            return etiquetas.get(literal);
        }
        int idx = dblCounter++;
        etiquetas.put(literal, "dbl_" + idx);
        dblCounter++;
        return etiquetas.get(literal);
    }

    public void emitir(EmisorRiscV emisor) {
        if (etiquetas.isEmpty()) {
            return;
        }
        emisor.dato(".align 3");
        for (Map.Entry<String, String> entrada : etiquetas.entrySet()) {
            emisor.dato(entrada.getValue() + ": .double " + entrada.getKey());
        }
    }

    private void registrar(Operando operando) {
        if (operando == null || operando.getTipo() != TipoOperando.LITERAL || operando.getValor() == null) {
            return;
        }
        if (esEntero(operando.getValor())) {
            return;
        }
        etiqueta(operando.getValor());
    }

    private boolean esEntero(String valor) {
        if (valor == null || valor.isEmpty()) {
            return false;
        }
        for (int i = 0; i < valor.length(); i++) {
            char c = valor.charAt(i);
            if (i == 0 && (c == '-' || c == '+')) {
                if (valor.length() == 1) {
                    return false;
                }
                continue;
            }
            if (!Character.isDigit(c)) {
                return false;
            }
        }
        return true;
    }
}