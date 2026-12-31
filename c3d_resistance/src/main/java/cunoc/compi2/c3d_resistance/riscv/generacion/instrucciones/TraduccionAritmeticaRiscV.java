package cunoc.compi2.c3d_resistance.riscv.generacion.instrucciones;

import cunoc.compi2.c3d_resistance.c3d.Cuadrupla;
import cunoc.compi2.c3d_resistance.riscv.generacion.EmisorRiscV;
import cunoc.compi2.c3d_resistance.riscv.generacion.RegistroRiscV;
import cunoc.compi2.c3d_resistance.riscv.generacion.operandos.AccesoOperandoRiscV;
import cunoc.compi2.c3d_resistance.riscv.generacion.operandos.EtiquetasRiscV;

public class TraduccionAritmeticaRiscV extends TraduccionRiscV {

    private final RegistroRiscV registros;

    public TraduccionAritmeticaRiscV(AccesoOperandoRiscV acceso, EtiquetasRiscV etiquetas, RegistroRiscV registros) {
        super(acceso, etiquetas);
        this.registros = registros;
    }

    @Override
    public boolean soporta(String op) {
        return op.equals("=") || op.equals("+") || op.equals("-") || op.equals("*") || op.equals("/")
                || op.equals("mod") || op.equals("a_int") || op.equals("!") || op.equals("uminus")
                || op.equals("==") || op.equals("!=") || op.equals("<") || op.equals("<=") || op.equals(">") || op.equals(">=");
    }

    @Override
    public void traducir(Cuadrupla c, EmisorRiscV emisor) {
        String op = c.getOperacion();
        switch (op) {
            case "=" -> {
                acceso.cargar(c.getArg1(), registros.dobleTemp(), emisor);
                acceso.guardar(c.getResultado(), registros.dobleTemp(), emisor);
            }
            case "+", "-", "*", "/" -> traducirBinaria(op, c, emisor);
            case "mod" -> traducirMod(c, emisor);
            case "a_int" -> traducirAInt(c, emisor);
            case "!" -> traducirNot(c, emisor);
            case "uminus" -> traducirUminus(c, emisor);
            default -> traducirComparacion(op, c, emisor);
        }
    }

    private void traducirBinaria(String op, Cuadrupla c, EmisorRiscV emisor) {
        acceso.cargar(c.getArg1(), registros.dobleTemp(), emisor);
        acceso.cargar(c.getArg2(), registros.dobleTemp2(), emisor);
        String instruccion = switch (op) {
            case "+" -> "fadd.d";
            case "-" -> "fsub.d";
            case "*" -> "fmul.d";
            case "/" -> "fdiv.d";
            default -> "fadd.d";
        };
        emisor.ins(instruccion + " " + registros.dobleTemp() + ", " + registros.dobleTemp() + ", " + registros.dobleTemp2());
        acceso.guardar(c.getResultado(), registros.dobleTemp(), emisor);
    }

    private void traducirMod(Cuadrupla c, EmisorRiscV emisor) {
        acceso.cargar(c.getArg1(), registros.dobleTemp(), emisor);
        acceso.cargar(c.getArg2(), registros.dobleTemp2(), emisor);
        emisor.ins("fcvt.w.d " + registros.enteroTemp() + ", " + registros.dobleTemp() + ", rtz");
        emisor.ins("fcvt.w.d " + registros.enteroTemp2() + ", " + registros.dobleTemp2() + ", rtz");
        emisor.ins("rem " + registros.enteroTemp3() + ", " + registros.enteroTemp() + ", " + registros.enteroTemp2());
        emisor.ins("fcvt.d.w " + registros.dobleTemp() + ", " + registros.enteroTemp3());
        acceso.guardar(c.getResultado(), registros.dobleTemp(), emisor);
    }

    private void traducirAInt(Cuadrupla c, EmisorRiscV emisor) {
        acceso.cargar(c.getArg1(), registros.dobleTemp(), emisor);
        emisor.ins("fcvt.w.d " + registros.enteroTemp() + ", " + registros.dobleTemp() + ", rtz");
        emisor.ins("fcvt.d.w " + registros.dobleTemp2() + ", " + registros.enteroTemp());
        acceso.guardar(c.getResultado(), registros.dobleTemp2(), emisor);
    }

    private void traducirNot(Cuadrupla c, EmisorRiscV emisor) {
        acceso.cargar(c.getArg1(), registros.dobleTemp(), emisor);
        emisor.ins("fcvt.w.d " + registros.enteroTemp() + ", " + registros.dobleTemp() + ", rtz");
        emisor.ins("seqz " + registros.enteroTemp() + ", " + registros.enteroTemp());
        emisor.ins("fcvt.d.w " + registros.dobleTemp2() + ", " + registros.enteroTemp());
        acceso.guardar(c.getResultado(), registros.dobleTemp2(), emisor);
    }

    private void traducirUminus(Cuadrupla c, EmisorRiscV emisor) {
        acceso.cargar(c.getArg1(), registros.dobleTemp(), emisor);
        emisor.ins("fneg.d " + registros.dobleTemp2() + ", " + registros.dobleTemp());
        acceso.guardar(c.getResultado(), registros.dobleTemp2(), emisor);
    }

    private void traducirComparacion(String op, Cuadrupla c, EmisorRiscV emisor) {
        acceso.cargar(c.getArg1(), registros.dobleTemp(), emisor);
        acceso.cargar(c.getArg2(), registros.dobleTemp2(), emisor);
        switch (op) {
            case "==" -> emisor.ins("feq.d " + registros.enteroTemp() + ", " + registros.dobleTemp() + ", " + registros.dobleTemp2());
            case "!=" -> {
                emisor.ins("feq.d " + registros.enteroTemp() + ", " + registros.dobleTemp() + ", " + registros.dobleTemp2());
                emisor.ins("seqz " + registros.enteroTemp() + ", " + registros.enteroTemp());
            }
            case "<" -> emisor.ins("flt.d " + registros.enteroTemp() + ", " + registros.dobleTemp() + ", " + registros.dobleTemp2());
            case "<=" -> emisor.ins("fle.d " + registros.enteroTemp() + ", " + registros.dobleTemp() + ", " + registros.dobleTemp2());
            case ">" -> emisor.ins("flt.d " + registros.enteroTemp() + ", " + registros.dobleTemp2() + ", " + registros.dobleTemp());
            case ">=" -> emisor.ins("fle.d " + registros.enteroTemp() + ", " + registros.dobleTemp2() + ", " + registros.dobleTemp());
            default -> emisor.ins("li " + registros.enteroTemp() + ", 0");
        }
        emisor.ins("fcvt.d.w " + registros.dobleCmp() + ", " + registros.enteroTemp());
        acceso.guardar(c.getResultado(), registros.dobleCmp(), emisor);
    }
}
