package cunoc.compi2.c3d_resistance.riscv.generacion.operandos;

import cunoc.compi2.c3d_resistance.c3d.Cuadrupla;
import cunoc.compi2.c3d_resistance.riscv.generacion.SimboloRiscV;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PlanificadorSlotsRiscV {

    private final RecolectorTemporalesRiscV recolector;
    private final NombreOperandoRiscV nombres;
    private final SimboloRiscV nombreSimbolo;
    private final Map<String, String> slots;

public PlanificadorSlotsRiscV(RecolectorTemporalesRiscV recolector, NombreOperandoRiscV nombres) {
    this.recolector = recolector;
    this.nombres = nombres;
    this.slots = new LinkedHashMap<>();
    this.nombreSimbolo = new SimboloRiscV();
    }

    public void planificar(List<Cuadrupla> cuadruplas) {
        slots.clear();
        slots.put("P", "P");
        slots.put("H", "H");
        slots.put("R", "R");
        slots.put("A0", "A0");
        for (String temporal : recolector.recolectar(cuadruplas)) {
            asegurar(temporal);
        }
        if (cuadruplas == null) {
            return;
        }
        for (Cuadrupla cuadrupla : cuadruplas) {
            asegurarOperando(cuadrupla.getArg1());
            asegurarOperando(cuadrupla.getArg2());
            asegurarOperando(cuadrupla.getResultado());
        }
    }

    public String asegurar(String nombre) {
        String existente = slots.get(nombre);
        if (existente != null) {
            return existente;
        }
        String etiqueta = nombreSimbolo.nombreSimbolo(nombre);
        if (slots.containsValue(etiqueta)) {
            etiqueta = etiqueta + "_" + slots.size();
        }
        slots.put(nombre, etiqueta);
        return etiqueta;
    }

    public String slot(String nombre) {
        return asegurar(nombre);
    }

    public Iterable<Map.Entry<String, String>> entradas() {
        return slots.entrySet();
    }

    private void asegurarOperando(cunoc.compi2.c3d_resistance.c3d.Operando operando) {
        if (operando == null || operando.getValor() == null) {
            return;
        }
        if (operando.getTipo() == cunoc.compi2.c3d_resistance.c3d.TipoOperando.TEMPORAL
                || operando.getTipo() == cunoc.compi2.c3d_resistance.c3d.TipoOperando.VARIABLE) {
            asegurar(operando.getValor());
        }
    }
}
