package cunoc.compi2.c3d_resistance.riscv.generacion.operandos;

import cunoc.compi2.c3d_resistance.c3d.Cuadrupla;
import cunoc.compi2.c3d_resistance.c3d.Operando;
import cunoc.compi2.c3d_resistance.c3d.TipoOperando;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class RecolectorTemporalesRiscV {

    public List<String> recolectar(List<Cuadrupla> cuadruplas) {
        Set<String> nombres = new LinkedHashSet<>();
        if (cuadruplas == null) {
            return new ArrayList<>();
        }
        for (Cuadrupla cuadrupla : cuadruplas) {
            agregar(nombres, cuadrupla.getArg1());
            agregar(nombres, cuadrupla.getArg2());
            agregar(nombres, cuadrupla.getResultado());
        }
        return new ArrayList<>(nombres);
    }

    private void agregar(Set<String> nombres, Operando operando) {
        if (operando == null || operando.getTipo() != TipoOperando.TEMPORAL) {
            return;
        }
        if (operando.getValor() == null || operando.getValor().isBlank()) {
            return;
        }
        nombres.add(operando.getValor());
    }
}
