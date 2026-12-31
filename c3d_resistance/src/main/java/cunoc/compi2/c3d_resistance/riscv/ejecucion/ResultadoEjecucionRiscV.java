package cunoc.compi2.c3d_resistance.riscv.ejecucion;

public class ResultadoEjecucionRiscV {

    private final EstadoEjecucionRiscV estado;
    private final String salida;
    private final String mensaje;
    private final int codigoSalida;

    public ResultadoEjecucionRiscV(EstadoEjecucionRiscV estado, String salida, String mensaje, int codigoSalida) {
        this.estado = estado;
        this.salida = salida;
        this.mensaje = mensaje;
        this.codigoSalida = codigoSalida;
    }

    public EstadoEjecucionRiscV getEstado() {
        return estado;
    }

    public String getSalida() {
        return salida;
    }

    public String getMensaje() {
        return mensaje;
    }

    public int getCodigoSalida() {
        return codigoSalida;
    }
}
