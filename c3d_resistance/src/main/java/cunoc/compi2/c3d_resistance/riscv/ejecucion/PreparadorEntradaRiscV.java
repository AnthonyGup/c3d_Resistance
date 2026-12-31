package cunoc.compi2.c3d_resistance.riscv.ejecucion;

public class PreparadorEntradaRiscV extends PreparadorTextoRiscV {

    @Override
    public String preparar(String texto) {
        String entrada = texto == null ? "" : texto;
        if (!entrada.isEmpty() && !entrada.endsWith("\n")) {
            entrada += "\n";
        }
        return entrada + "\u0004\n";
    }
}
