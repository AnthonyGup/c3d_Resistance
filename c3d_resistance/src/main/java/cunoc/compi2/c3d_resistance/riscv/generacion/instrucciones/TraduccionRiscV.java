package cunoc.compi2.c3d_resistance.riscv.generacion.instrucciones;

import cunoc.compi2.c3d_resistance.c3d.Cuadrupla;
import cunoc.compi2.c3d_resistance.riscv.generacion.EmisorRiscV;
import cunoc.compi2.c3d_resistance.riscv.generacion.operandos.AccesoOperandoRiscV;
import cunoc.compi2.c3d_resistance.riscv.generacion.operandos.EtiquetasRiscV;

public abstract class TraduccionRiscV {

    protected final AccesoOperandoRiscV acceso;
    protected final EtiquetasRiscV etiquetas;

    protected TraduccionRiscV(AccesoOperandoRiscV acceso, EtiquetasRiscV etiquetas) {
        this.acceso = acceso;
        this.etiquetas = etiquetas;
    }

    public abstract boolean soporta(String op);

    public abstract void traducir(Cuadrupla c, EmisorRiscV emisor);
}
