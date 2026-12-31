package cunoc.compi2.c3d_resistance.riscv.generacion.runtime;

import cunoc.compi2.c3d_resistance.riscv.generacion.EmisorRiscV;

public class RuntimeSalidaRiscV {

    public void emitir(EmisorRiscV emisor) {
        emitirPrintDouble(emisor);
    }

    private void emitirPrintDouble(EmisorRiscV emisor) {
        emisor.etiqueta("rv_print_double");
        emisor.ins("addi sp, sp, -16");
        emisor.ins("sw ra, 12(sp)");
        emisor.ins("sw s6, 8(sp)");
        emisor.ins("sw s7, 4(sp)");
        emisor.ins("fmv.d ft3, fa0");
        emisor.ins("li t0, 0");
        emisor.ins("fcvt.d.w ft4, t0");
        emisor.ins("flt.d t1, ft3, ft4");
        emisor.ins("beq t1, zero, rv_pd_pos");
        emisor.ins("li a0, 45");
        emisor.ins("li a7, 11");
        emisor.ins("ecall");
        emisor.ins("fneg.d ft3, ft3");
        emisor.ins("rv_pd_pos:");
        emisor.ins("fcvt.w.d s6, ft3, rtz");
        emisor.ins("mv a0, s6");
        emisor.ins("li a7, 1");
        emisor.ins("ecall");
        emisor.ins("li a0, 46");
        emisor.ins("li a7, 11");
        emisor.ins("ecall");
        emisor.ins("fcvt.d.w ft4, s6");
        emisor.ins("fsub.d ft3, ft3, ft4");
        emisor.ins("li t0, 1000000");
        emisor.ins("fcvt.d.w ft5, t0");
        emisor.ins("fmul.d ft3, ft3, ft5");
        emisor.ins("fcvt.w.d s7, ft3, rtz");
        emisor.ins("fcvt.d.w ft4, s7");
        emisor.ins("fsub.d ft4, ft3, ft4");
        emisor.ins("li t0, 1");
        emisor.ins("fcvt.d.w ft5, t0");
        emisor.ins("li t0, 2");
        emisor.ins("fcvt.d.w ft6, t0");
        emisor.ins("fdiv.d ft5, ft5, ft6");
        emisor.ins("flt.d t1, ft4, ft5");
        emisor.ins("bne t1, zero, rv_pd_frac_ok");
        emisor.ins("addi s7, s7, 1");
        emisor.ins("rv_pd_frac_ok:");
        emisor.ins("li t1, 1000000");
        emisor.ins("blt s7, t1, rv_pd_frac_ok2");
        emisor.ins("addi s7, t1, -1");
        emisor.ins("rv_pd_frac_ok2:");
        emisor.ins("li t2, 100000");
        emisor.ins("rv_pd_loop:");
        emisor.ins("div t3, s7, t2");
        emisor.ins("rem s7, s7, t2");
        emisor.ins("addi a0, t3, 48");
        emisor.ins("li a7, 11");
        emisor.ins("ecall");
        emisor.ins("li t4, 1");
        emisor.ins("beq t2, t4, rv_pd_end");
        emisor.ins("li t4, 10");
        emisor.ins("div t2, t2, t4");
        emisor.ins("j rv_pd_loop");
        emisor.ins("rv_pd_end:");
        emisor.ins("lw s7, 4(sp)");
        emisor.ins("lw s6, 8(sp)");
        emisor.ins("lw ra, 12(sp)");
        emisor.ins("addi sp, sp, 16");
        emisor.ins("ret");
    }
}
