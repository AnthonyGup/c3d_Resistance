package cunoc.compi2.c3d_resistance.riscv.generacion;

import cunoc.compi2.c3d_resistance.c3d.Cuadrupla;
import cunoc.compi2.c3d_resistance.riscv.generacion.instrucciones.TraduccionAritmeticaRiscV;
import cunoc.compi2.c3d_resistance.riscv.generacion.instrucciones.TraduccionControlRiscV;
import cunoc.compi2.c3d_resistance.riscv.generacion.instrucciones.TraduccionESRiscV;
import cunoc.compi2.c3d_resistance.riscv.generacion.instrucciones.TraduccionMemoriaRiscV;
import cunoc.compi2.c3d_resistance.riscv.generacion.instrucciones.TraduccionRiscV;
import cunoc.compi2.c3d_resistance.riscv.generacion.operandos.AccesoOperandoRiscV;
import cunoc.compi2.c3d_resistance.riscv.generacion.operandos.EtiquetasRiscV;
import cunoc.compi2.c3d_resistance.riscv.generacion.operandos.NombreOperandoRiscV;
import cunoc.compi2.c3d_resistance.riscv.generacion.operandos.PlanificadorSlotsRiscV;
import cunoc.compi2.c3d_resistance.riscv.generacion.operandos.RecolectorTemporalesRiscV;
import cunoc.compi2.c3d_resistance.riscv.generacion.operandos.TablaLiteralesRiscV;
import cunoc.compi2.c3d_resistance.riscv.generacion.runtime.RuntimeEntradaRiscV;
import cunoc.compi2.c3d_resistance.riscv.generacion.runtime.RuntimeSalidaRiscV;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GeneradorRiscV {

    private final EmisorRiscV emisor;
    private final RegistroRiscV registros;
    private final NombreOperandoRiscV nombres;
    private final PlanificadorSlotsRiscV slots;
    private final TablaLiteralesRiscV literales;
    private final EtiquetasRiscV etiquetas;
    private final AccesoOperandoRiscV acceso;
    private final List<TraduccionRiscV> traducciones;
    private final RuntimeEntradaRiscV runtimeEntrada;
    private final RuntimeSalidaRiscV runtimeSalida;

    public GeneradorRiscV() {
        this.emisor = new EmisorRiscV();
        this.registros = new RegistroRiscV();
        this.nombres = new NombreOperandoRiscV();
        this.slots = new PlanificadorSlotsRiscV(new RecolectorTemporalesRiscV(), nombres);
        this.literales = new TablaLiteralesRiscV();
        this.etiquetas = new EtiquetasRiscV(nombres);
        this.acceso = new AccesoOperandoRiscV(slots, nombres, registros, literales);
        this.runtimeEntrada = new RuntimeEntradaRiscV(registros);
        this.runtimeSalida = new RuntimeSalidaRiscV();
        this.traducciones = new ArrayList<>();
        this.traducciones.add(new TraduccionControlRiscV(acceso, etiquetas, registros));
        this.traducciones.add(new TraduccionMemoriaRiscV(acceso, etiquetas, registros));
        this.traducciones.add(new TraduccionESRiscV(acceso, etiquetas, registros));
        this.traducciones.add(new TraduccionAritmeticaRiscV(acceso, etiquetas, registros));
    }

    public String generar(List<Cuadrupla> cuadruplas) {
        List<Cuadrupla> lista = cuadruplas == null ? List.of() : cuadruplas;
        slots.planificar(lista);
        literales.recolectar(lista);
        etiquetas.recolectar(lista);
        emitirDatos(lista);
        emitirTexto(lista);
        return emisor.construir();
    }

    private void emitirDatos(List<Cuadrupla> cuadruplas) {
        emisor.dato(".align 3");
        for (Map.Entry<String, String> entrada : slots.entradas()) {
            emisor.dato(entrada.getValue() + ": .double 0");
        }
        literales.emitir(emisor);
        runtimeEntrada.emitirDatos(emisor);
    }

    private void emitirTexto(List<Cuadrupla> cuadruplas) {
        emisor.etiqueta("main");
        emisor.ins("li a0, 1000000");
        emisor.ins("li a7, 9");
        emisor.ins("ecall");
        emisor.ins("mv " + registros.stack() + ", a0");
        emisor.ins("li a0, 1000000");
        emisor.ins("li a7, 9");
        emisor.ins("ecall");
        emisor.ins("mv " + registros.heap() + ", a0");
        emisor.ins("li " + registros.p() + ", 0");
        emisor.ins("li " + registros.h() + ", 0");
        emisor.ins("li " + registros.r() + ", 0");
        emisor.ins("fcvt.d.w " + registros.a0Ret() + ", zero");
        for (Cuadrupla c : cuadruplas) {
            traducir(c);
        }
        emisor.etiqueta("L0");
        emisor.ins("li a7, 10");
        emisor.ins("ecall");
        runtimeEntrada.emitir(emisor);
        runtimeSalida.emitir(emisor);
    }

    private void traducir(Cuadrupla c) {
        String pendiente = etiquetas.objetivoPendiente(c);
        if (pendiente != null) {
            emisor.etiqueta(pendiente);
        }
        String op = c.getOperacion() == null ? "" : c.getOperacion();
        for (TraduccionRiscV traduccion : traducciones) {
            if (traduccion.soporta(op)) {
                traduccion.traducir(c, emisor);
                return;
            }
        }
        emisor.ins("nop");
    }
}
