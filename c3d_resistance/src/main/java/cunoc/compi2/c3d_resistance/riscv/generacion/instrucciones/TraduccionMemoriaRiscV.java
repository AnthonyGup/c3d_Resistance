package cunoc.compi2.c3d_resistance.riscv.generacion.instrucciones;

import cunoc.compi2.c3d_resistance.c3d.Cuadrupla;
import cunoc.compi2.c3d_resistance.riscv.generacion.EmisorRiscV;
import cunoc.compi2.c3d_resistance.riscv.generacion.RegistroRiscV;
import cunoc.compi2.c3d_resistance.riscv.generacion.operandos.AccesoOperandoRiscV;
import cunoc.compi2.c3d_resistance.riscv.generacion.operandos.EtiquetasRiscV;

public class TraduccionMemoriaRiscV extends TraduccionRiscV {

    private final RegistroRiscV registros;

    public TraduccionMemoriaRiscV(AccesoOperandoRiscV acceso, EtiquetasRiscV etiquetas, RegistroRiscV registros) {
        super(acceso, etiquetas);
        this.registros = registros;
    }

    @Override
    public boolean soporta(String op) {
        return op.equals("=s") || op.equals("s=") || op.equals("=h") || op.equals("h=");
    }

    @Override
    public void traducir(Cuadrupla c, EmisorRiscV emisor) {
        String op = c.getOperacion();
        if (op.equals("=s")) {
            cargarDesdeMemoria(c, emisor, registros.stack());
            return;
        }
        if (op.equals("s=")) {
            guardarEnMemoria(c, emisor, registros.stack());
            return;
        }
        if (op.equals("=h")) {
            cargarDesdeMemoria(c, emisor, registros.heap());
            return;
        }
        guardarEnMemoria(c, emisor, registros.heap());
    }

    private void cargarDesdeMemoria(Cuadrupla c, EmisorRiscV emisor, String base) {
        acceso.cargar(c.getArg1(), registros.dobleTemp(), emisor);
        emisor.ins("fcvt.w.d " + registros.enteroTemp() + ", " + registros.dobleTemp());
        emisor.ins("slli " + registros.enteroTemp() + ", " + registros.enteroTemp() + ", 3");
        emisor.ins("add " + registros.direccionTemp() + ", " + base + ", " + registros.enteroTemp());
        emisor.ins("fld " + registros.dobleTemp2() + ", 0(" + registros.direccionTemp() + ")");
        acceso.guardar(c.getResultado(), registros.dobleTemp2(), emisor);
    }

    private void guardarEnMemoria(Cuadrupla c, EmisorRiscV emisor, String base) {
        acceso.cargar(c.getArg1(), registros.dobleTemp(), emisor);
        acceso.cargar(c.getResultado(), registros.dobleTemp2(), emisor);
        emisor.ins("fcvt.w.d " + registros.enteroTemp() + ", " + registros.dobleTemp2());
        emisor.ins("slli " + registros.enteroTemp() + ", " + registros.enteroTemp() + ", 3");
        emisor.ins("add " + registros.direccionTemp() + ", " + base + ", " + registros.enteroTemp());
        emisor.ins("fsd " + registros.dobleTemp() + ", 0(" + registros.direccionTemp() + ")");
    }
}
