package cunoc.compi2.c3d_resistance.riscv.generacion.operandos;

import cunoc.compi2.c3d_resistance.c3d.Operando;
import cunoc.compi2.c3d_resistance.c3d.TipoOperando;

public class NombreOperandoRiscV {

    public String nombre(Operando operando) {
        if (operando == null || operando.getValor() == null) {
            return "rv_null";
        }
        String valor = operando.getValor();
        if (operando.getTipo() == TipoOperando.TEMPORAL || operando.getTipo() == TipoOperando.VARIABLE) {
            return normalizar(valor);
        }
        return normalizar(valor);
    }

    public String normalizar(String valor) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < valor.length(); i++) {
            char c = valor.charAt(i);
            if (Character.isLetterOrDigit(c) || c == '_') {
                sb.append(c);
            } else {
                sb.append('_');
            }
        }
        if (sb.length() == 0) {
            return "rv_vacio";
        }
        if (Character.isDigit(sb.charAt(0))) {
            sb.insert(0, "rv_");
        }
        return sb.toString();
    }
}
