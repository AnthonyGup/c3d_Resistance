package cunoc.compi2.c3d_resistance.riscv.generacion.instrucciones;

import cunoc.compi2.c3d_resistance.c3d.Cuadrupla;
import cunoc.compi2.c3d_resistance.riscv.generacion.EmisorRiscV;
import cunoc.compi2.c3d_resistance.riscv.generacion.RegistroRiscV;
import cunoc.compi2.c3d_resistance.riscv.generacion.operandos.AccesoOperandoRiscV;
import cunoc.compi2.c3d_resistance.riscv.generacion.operandos.EtiquetasRiscV;

public class TraduccionControlRiscV extends TraduccionRiscV {

    private final RegistroRiscV registros;
    private int contadorSaltos;

    public TraduccionControlRiscV(AccesoOperandoRiscV acceso, EtiquetasRiscV etiquetas, RegistroRiscV registros) {
        super(acceso, etiquetas);
        this.registros = registros;
        this.contadorSaltos = 0;
    }

    @Override
    public boolean soporta(String op) {
        return op.equals("label") || op.equals("goto") || op.equals("if_false") || op.equals("if_true")
                || op.equals("ret_if") || (op.startsWith("if") && op.length() > 2 && etiquetas.esBinario(op.substring(2)));
    }

    @Override
    public void traducir(Cuadrupla c, EmisorRiscV emisor) {
        String op = c.getOperacion();
        if (op.equals("label")) {
            emisor.etiqueta(etiquetas.destino(c.getResultado()));
            return;
        }
        if (op.equals("goto")) {
            emisor.ins("j " + etiquetas.destino(c.getResultado()));
            return;
        }
        if (op.equals("if_false")) {
            traducirIfFalse(c, emisor);
            return;
        }
        if (op.equals("if_true")) {
            acceso.cargar(c.getArg1(), registros.dobleTemp(), emisor);
            emisor.ins("fcvt.w.d " + registros.enteroTemp() + ", " + registros.dobleTemp() + ", rtz");
            saltarSiNoCero(etiquetas.destino(c.getResultado()), emisor);
            return;
        }
        if (op.equals("ret_if")) {
            acceso.cargar(c.getArg1(), registros.dobleTemp(), emisor);
            emisor.ins("fcvt.w.d " + registros.enteroTemp() + ", " + registros.dobleTemp() + ", rtz");
            saltarSiIgual(registros.r(), registros.enteroTemp(), etiquetas.destino(c.getResultado()), emisor);
            return;
        }
        traducirIfRelacional(c, emisor);
    }

    private void traducirIfFalse(Cuadrupla c, EmisorRiscV emisor) {
        acceso.cargar(c.getArg1(), registros.dobleTemp(), emisor);
        if (c.getArg2() != null && c.getArg2().getValor() != null && !c.getArg2().getValor().isBlank()) {
            acceso.cargar(c.getArg2(), registros.dobleTemp2(), emisor);
            emisor.ins("flt.d " + registros.enteroTemp() + ", " + registros.dobleTemp() + ", " + registros.dobleTemp2());
            saltarSiCero(etiquetas.destino(c.getResultado()), emisor);
            return;
        }
        emisor.ins("fcvt.w.d " + registros.enteroTemp() + ", " + registros.dobleTemp() + ", rtz");
        saltarSiCero(etiquetas.destino(c.getResultado()), emisor);
    }

    private void traducirIfRelacional(Cuadrupla c, EmisorRiscV emisor) {
        String rel = c.getOperacion().substring(2);
        acceso.cargar(c.getArg1(), registros.dobleTemp(), emisor);
        acceso.cargar(c.getArg2(), registros.dobleTemp2(), emisor);
        switch (rel) {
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
        saltarSiNoCero(etiquetas.destino(c.getResultado()), emisor);
    }

    private void saltarSiCero(String destino, EmisorRiscV emisor) {
        String skip = nuevaEtiqueta();
        emisor.ins("bne " + registros.enteroTemp() + ", zero, " + skip);
        emisor.ins("j " + destino);
        emisor.etiqueta(skip);
    }

    private void saltarSiNoCero(String destino, EmisorRiscV emisor) {
        String skip = nuevaEtiqueta();
        emisor.ins("beq " + registros.enteroTemp() + ", zero, " + skip);
        emisor.ins("j " + destino);
        emisor.etiqueta(skip);
    }

    private void saltarSiIgual(String a, String b, String destino, EmisorRiscV emisor) {
        String skip = nuevaEtiqueta();
        emisor.ins("bne " + a + ", " + b + ", " + skip);
        emisor.ins("j " + destino);
        emisor.etiqueta(skip);
    }

    private String nuevaEtiqueta() {
        contadorSaltos++;
        return "rv_br_" + contadorSaltos;
    }
}
