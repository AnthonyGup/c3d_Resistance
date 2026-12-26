package cunoc.compi2.c3d_resistance.interprete;

import cunoc.compi2.c3d_resistance.c3d.Cuadrupla;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EtiquetaResolver {

    private final Map<String, Integer> etiquetas;

    public EtiquetaResolver(List<Cuadrupla> cuadruplas) {
        this.etiquetas = new HashMap<>();
        for (int i = 0; i < cuadruplas.size(); i++) {
            Cuadrupla c = cuadruplas.get(i);
            String op = c.getOperacion();
            if ("label".equals(op) || "etiqueta".equals(op)) {
                OperandoValor res = operandoResultado(c.getResultado());
                if (res != null && res.tipo == Tipo.ETIQUETA) {
                    etiquetas.put(res.valor, i);
                }
            }
        }
    }

    public Integer obtenerIndice(String nombreEtiqueta) {
        return etiquetas.get(nombreEtiqueta);
    }

    public boolean existe(String nombreEtiqueta) {
        return etiquetas.containsKey(nombreEtiqueta);
    }

    private enum Tipo {
        ETIQUETA, VARIABLE, LITERAL, TEMPORAL
    }

    private static class OperandoValor {
        final Tipo tipo;
        final String valor;

        OperandoValor(Tipo tipo, String valor) {
            this.tipo = tipo;
            this.valor = valor;
        }
    }

    private static OperandoValor operandoResultado(cunoc.compi2.c3d_resistance.c3d.Operando o) {
        if (o == null) {
            return null;
        }
        String val = o.getValor();
        cunoc.compi2.c3d_resistance.c3d.TipoOperando tipo = o.getTipo();
        Tipo t;
        switch (tipo) {
            case ETIQUETA:
                t = Tipo.ETIQUETA;
                break;
            case VARIABLE:
                t = Tipo.VARIABLE;
                break;
            case LITERAL:
                t = Tipo.LITERAL;
                break;
            case TEMPORAL:
                t = Tipo.TEMPORAL;
                break;
            default:
                return null;
        }
        return new OperandoValor(t, val);
    }
}
