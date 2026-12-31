package cunoc.compi2.c3d_resistance.riscv.generacion.instrucciones;

import cunoc.compi2.c3d_resistance.c3d.Cuadrupla;
import cunoc.compi2.c3d_resistance.riscv.generacion.EmisorRiscV;
import cunoc.compi2.c3d_resistance.riscv.generacion.RegistroRiscV;
import cunoc.compi2.c3d_resistance.riscv.generacion.operandos.AccesoOperandoRiscV;
import cunoc.compi2.c3d_resistance.riscv.generacion.operandos.EtiquetasRiscV;

public class TraduccionESRiscV extends TraduccionRiscV {

    private final RegistroRiscV registros;

    public TraduccionESRiscV(AccesoOperandoRiscV acceso, EtiquetasRiscV etiquetas, RegistroRiscV registros) {
        super(acceso, etiquetas);
        this.registros = registros;
    }

    @Override
    public boolean soporta(String op) {
        return op.equals("print_c") || op.equals("print_d") || op.equals("print_f") || op.equals("print_int")
                || op.equals("print_float") || op.equals("print_char")
                || op.equals("read_int") || op.equals("read_float") || op.equals("read_raw") || op.equals("read_char");
    }

    @Override
    public void traducir(Cuadrupla c, EmisorRiscV emisor) {
        String op = c.getOperacion();
        switch (op) {
            case "print_c", "print_char" -> imprimirChar(c, emisor);
            case "print_d", "print_int" -> imprimirEntero(c, emisor);
            case "print_f", "print_float" -> imprimirFloat(c, emisor);
            case "read_int", "read_float" -> leerDouble(c, emisor);
            case "read_raw" -> leerRaw(c, emisor);
            case "read_char" -> leerChar(c, emisor);
            default -> {
            }
        }
    }

    private void imprimirChar(Cuadrupla c, EmisorRiscV emisor) {
        acceso.cargar(c.getArg1(), registros.dobleTemp(), emisor);
        emisor.ins("fcvt.w.d a0, " + registros.dobleTemp() + ", rtz");
        emisor.ins("li a7, 11");
        emisor.ins("ecall");
    }

    private void imprimirEntero(Cuadrupla c, EmisorRiscV emisor) {
        acceso.cargar(c.getArg1(), registros.dobleTemp(), emisor);
        emisor.ins("fcvt.w.d a0, " + registros.dobleTemp() + ", rtz");
        emisor.ins("li a7, 1");
        emisor.ins("ecall");
    }

    private void imprimirFloat(Cuadrupla c, EmisorRiscV emisor) {
        acceso.cargar(c.getArg1(), registros.dobleTemp(), emisor);
        emisor.ins("fmv.d fa0, " + registros.dobleTemp());
        emisor.ins("jal ra, rv_print_double");
    }

    private void leerDouble(Cuadrupla c, EmisorRiscV emisor) {
        emisor.ins("jal ra, rv_read_double");
        emisor.ins("fmv.d " + registros.dobleTemp() + ", ft0");
        acceso.guardar(c.getResultado(), registros.dobleTemp(), emisor);
    }

    private void leerRaw(Cuadrupla c, EmisorRiscV emisor) {
        emisor.ins("jal ra, rv_read_byte");
        emisor.ins("fcvt.d.w " + registros.dobleTemp() + ", a0");
        acceso.guardar(c.getResultado(), registros.dobleTemp(), emisor);
    }

    private void leerChar(Cuadrupla c, EmisorRiscV emisor) {
        emisor.ins("jal ra, rv_read_char");
        emisor.ins("fcvt.d.w " + registros.dobleTemp() + ", a0");
        acceso.guardar(c.getResultado(), registros.dobleTemp(), emisor);
    }
}
