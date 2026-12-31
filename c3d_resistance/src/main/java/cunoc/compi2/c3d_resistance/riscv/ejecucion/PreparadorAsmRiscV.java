package cunoc.compi2.c3d_resistance.riscv.ejecucion;

public class PreparadorAsmRiscV extends PreparadorTextoRiscV {

    @Override
    public String preparar(String texto) {
        String asm = texto == null ? "" : texto;
        if (asm.startsWith("\uFEFF")) {
            asm = asm.substring(1);
        }
        return asm.replace("\r\n", "\n");
    }
}
