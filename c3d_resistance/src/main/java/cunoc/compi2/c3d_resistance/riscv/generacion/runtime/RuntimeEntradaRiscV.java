package cunoc.compi2.c3d_resistance.riscv.generacion.runtime;

import cunoc.compi2.c3d_resistance.riscv.generacion.EmisorRiscV;
import cunoc.compi2.c3d_resistance.riscv.generacion.RegistroRiscV;

public class RuntimeEntradaRiscV {

    private final RegistroRiscV registros;

    public RuntimeEntradaRiscV(RegistroRiscV registros) {
        this.registros = registros;
    }

    public void emitirDatos(EmisorRiscV emisor) {
        emisor.dato("in_buf: .space 4096");
        emisor.dato("in_ptr: .word 0");
        emisor.dato("in_len: .word 0");
    }

    public void emitir(EmisorRiscV emisor) {
        emitirReadByte(emisor);
        emitirReadInt(emisor);
        emitirReadChar(emisor);
    }

    private void emitirReadByte(EmisorRiscV emisor) {
        emisor.etiqueta("rv_read_byte");
        emisor.ins("la t0, in_ptr");
        emisor.ins("lw t1, 0(t0)");
        emisor.ins("la t2, in_len");
        emisor.ins("lw t3, 0(t2)");
        emisor.ins("blt t1, t3, rv_rb_next");
        emisor.ins("la a0, in_buf");
        emisor.ins("li a1, 4095");
        emisor.ins("li a7, 8");
        emisor.ins("ecall");
        emisor.ins("la t4, in_buf");
        emisor.ins("li t3, 0");
        emisor.ins("rv_rb_len:");
        emisor.ins("add t5, t4, t3");
        emisor.ins("lbu t6, 0(t5)");
        emisor.ins("beq t6, zero, rv_rb_len_done");
        emisor.ins("addi t3, t3, 1");
        emisor.ins("li t5, 4095");
        emisor.ins("blt t3, t5, rv_rb_len");
        emisor.ins("rv_rb_len_done:");
        emisor.ins("la t2, in_len");
        emisor.ins("sw t3, 0(t2)");
        emisor.ins("la t0, in_ptr");
        emisor.ins("sw zero, 0(t0)");
        emisor.ins("li t1, 0");
        emisor.ins("beq t3, zero, rv_rb_eof");
        emisor.ins("rv_rb_next:");
        emisor.ins("la t4, in_buf");
        emisor.ins("add t5, t4, t1");
        emisor.ins("lbu a0, 0(t5)");
        emisor.ins("addi t1, t1, 1");
        emisor.ins("la t0, in_ptr");
        emisor.ins("sw t1, 0(t0)");
        emisor.ins("li t6, 4");
        emisor.ins("beq a0, t6, rv_rb_eof");
        emisor.ins("ret");
        emisor.ins("rv_rb_eof:");
        emisor.ins("li a0, -1");
        emisor.ins("ret");
    }

    private void emitirReadInt(EmisorRiscV emisor) {
        emisor.etiqueta("rv_read_double");
        emisor.ins("addi sp, sp, -16");
        emisor.ins("sw ra, 12(sp)");
        emisor.ins("sw s6, 8(sp)");
        emisor.ins("sw s7, 4(sp)");
        emisor.ins("li s6, 0");
        emisor.ins("li s7, 0");
        emisor.ins("fcvt.d.w ft0, zero");
        emisor.ins("rv_rd_skip:");
        emisor.ins("jal ra, rv_read_byte");
        emisor.ins("li t0, -1");
        emisor.ins("beq a0, t0, rv_rd_end");
        emisor.ins("li t0, 32");
        emisor.ins("beq a0, t0, rv_rd_skip");
        emisor.ins("li t0, 10");
        emisor.ins("beq a0, t0, rv_rd_skip");
        emisor.ins("li t0, 13");
        emisor.ins("beq a0, t0, rv_rd_skip");
        emisor.ins("li t0, 9");
        emisor.ins("beq a0, t0, rv_rd_skip");
        emisor.ins("li t0, 45");
        emisor.ins("bne a0, t0, rv_rd_num");
        emisor.ins("li s7, 1");
        emisor.ins("jal ra, rv_read_byte");
        emisor.ins("rv_rd_num:");
        emisor.ins("li t1, 48");
        emisor.ins("blt a0, t1, rv_rd_after_int");
        emisor.ins("li t1, 57");
        emisor.ins("bgt a0, t1, rv_rd_after_int");
        emisor.ins("addi t1, a0, -48");
        emisor.ins("li t2, 10");
        emisor.ins("mul s6, s6, t2");
        emisor.ins("add s6, s6, t1");
        emisor.ins("jal ra, rv_read_byte");
        emisor.ins("j rv_rd_num");
        emisor.ins("rv_rd_after_int:");
        emisor.ins("fcvt.d.w ft0, s6");
        emisor.ins("li t0, 46");
        emisor.ins("bne a0, t0, rv_rd_pushback");
        // rv_read_byte pisa t0-t6, por eso la fraccion se acumula en registros flotantes.
        emisor.ins("li t1, 10");
        emisor.ins("fcvt.d.w ft3, t1");
        emisor.ins("fcvt.d.w ft1, zero");
        emisor.ins("li t1, 1");
        emisor.ins("fcvt.d.w ft2, t1");
        emisor.ins("rv_rd_frac:");
        emisor.ins("jal ra, rv_read_byte");
        emisor.ins("li t1, 48");
        emisor.ins("blt a0, t1, rv_rd_frac_done");
        emisor.ins("li t1, 57");
        emisor.ins("bgt a0, t1, rv_rd_frac_done");
        emisor.ins("addi t1, a0, -48");
        emisor.ins("fcvt.d.w ft4, t1");
        emisor.ins("fmul.d ft1, ft1, ft3");
        emisor.ins("fadd.d ft1, ft1, ft4");
        emisor.ins("fmul.d ft2, ft2, ft3");
        emisor.ins("j rv_rd_frac");
        emisor.ins("rv_rd_frac_done:");
        emisor.ins("fdiv.d ft1, ft1, ft2");
        emisor.ins("fadd.d ft0, ft0, ft1");
        emisor.ins("rv_rd_pushback:");
        emisor.ins("li t0, -1");
        emisor.ins("beq a0, t0, rv_rd_end");
        emisor.ins("la t1, in_ptr");
        emisor.ins("lw t2, 0(t1)");
        emisor.ins("addi t2, t2, -1");
        emisor.ins("sw t2, 0(t1)");
        emisor.ins("rv_rd_end:");
        emisor.ins("beq s7, zero, rv_rd_store");
        emisor.ins("fneg.d ft0, ft0");
        emisor.ins("rv_rd_store:");
        emisor.ins("lw s7, 4(sp)");
        emisor.ins("lw s6, 8(sp)");
        emisor.ins("lw ra, 12(sp)");
        emisor.ins("addi sp, sp, 16");
        emisor.ins("ret");
    }

    private void emitirReadChar(EmisorRiscV emisor) {
        emisor.etiqueta("rv_read_char");
        emisor.ins("addi sp, sp, -4");
        emisor.ins("sw ra, 0(sp)");
        emisor.ins("rv_rc_skip:");
        emisor.ins("jal ra, rv_read_byte");
        emisor.ins("li t0, -1");
        emisor.ins("beq a0, t0, rv_rc_end");
        emisor.ins("li t0, 32");
        emisor.ins("beq a0, t0, rv_rc_skip");
        emisor.ins("li t0, 10");
        emisor.ins("beq a0, t0, rv_rc_skip");
        emisor.ins("li t0, 13");
        emisor.ins("beq a0, t0, rv_rc_skip");
        emisor.ins("li t0, 9");
        emisor.ins("beq a0, t0, rv_rc_skip");
        emisor.ins("rv_rc_end:");
        emisor.ins("lw ra, 0(sp)");
        emisor.ins("addi sp, sp, 4");
        emisor.ins("ret");
    }
}