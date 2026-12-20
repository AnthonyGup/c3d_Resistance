package cunoc.compi2.c3d_resistance.c3d;

import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;

public class ResultadoC3D {

    private final Operando lugar;
    private final TipoSemantico tipo;

    public ResultadoC3D(Operando lugar, TipoSemantico tipo) {
        this.lugar = lugar;
        this.tipo = tipo;
    }

    public Operando getLugar() {
        return lugar;
    }

    public TipoSemantico getTipo() {
        return tipo;
    }
}
