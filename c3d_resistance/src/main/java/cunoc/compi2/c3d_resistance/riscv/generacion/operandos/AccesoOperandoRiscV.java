package cunoc.compi2.c3d_resistance.riscv.generacion.operandos;

import cunoc.compi2.c3d_resistance.c3d.Operando;
import cunoc.compi2.c3d_resistance.c3d.TipoOperando;
import cunoc.compi2.c3d_resistance.riscv.generacion.EmisorRiscV;
import cunoc.compi2.c3d_resistance.riscv.generacion.RegistroRiscV;

public class AccesoOperandoRiscV {

    private final PlanificadorSlotsRiscV slots;
    private final NombreOperandoRiscV nombres;
    private final RegistroRiscV registros;
    private final TablaLiteralesRiscV literales;

    public AccesoOperandoRiscV(PlanificadorSlotsRiscV slots, NombreOperandoRiscV nombres, RegistroRiscV registros, TablaLiteralesRiscV literales) {
        this.slots = slots;
        this.nombres = nombres;
        this.registros = registros;
        this.literales = literales;
    }

    public void cargar(Operando operando, String registroDouble, EmisorRiscV emisor) {
        if (operando == null || operando.getValor() == null) {
            emisor.ins("fcvt.d.w " + registroDouble + ", zero");
            return;
        }
        if (operando.getTipo() == TipoOperando.LITERAL) {
            cargarLiteral(operando.getValor(), registroDouble, emisor);
            return;
        }
        if (esRegistroEspecial(operando.getValor())) {
            cargarEspecial(operando.getValor(), registroDouble, emisor);
            return;
        }
        cargarSlot(operando.getValor(), registroDouble, emisor);
    }

    public void guardar(Operando destino, String registroDouble, EmisorRiscV emisor) {
        if (destino == null || destino.getValor() == null) {
            return;
        }
        if (esRegistroEspecial(destino.getValor())) {
            guardarEspecial(destino.getValor(), registroDouble, emisor);
            return;
        }
        guardarSlot(destino.getValor(), registroDouble, emisor);
    }

    public void cargarSlot(String nombre, String registroDouble, EmisorRiscV emisor) {
        String etiqueta = slots.slot(nombre);
        emisor.ins("la " + registros.enteroTemp() + ", " + etiqueta);
        emisor.ins("fld " + registroDouble + ", 0(" + registros.enteroTemp() + ")");
    }

    public void guardarSlot(String nombre, String registroDouble, EmisorRiscV emisor) {
        String etiqueta = slots.slot(nombre);
        emisor.ins("la " + registros.enteroTemp() + ", " + etiqueta);
        emisor.ins("fsd " + registroDouble + ", 0(" + registros.enteroTemp() + ")");
    }

    public void cargarLiteral(String valor, String registroDouble, EmisorRiscV emisor) {
        if (esEntero(valor)) {
            cargarEnteroLiteral(valor, registroDouble, emisor);
            return;
        }
        cargarDoubleLiteral(valor, registroDouble, emisor);
    }

    private void cargarEnteroLiteral(String valor, String registroDouble, EmisorRiscV emisor) {
        long numero = Long.parseLong(valor);
        if (numero >= Integer.MIN_VALUE && numero <= Integer.MAX_VALUE) {
            emisor.ins("li " + registros.enteroTemp() + ", " + valor);
            emisor.ins("fcvt.d.w " + registroDouble + ", " + registros.enteroTemp());
            return;
        }
        cargarDoubleLiteral(valor, registroDouble, emisor);
    }

    private void cargarDoubleLiteral(String valor, String registroDouble, EmisorRiscV emisor) {
        String etiqueta = literales.etiqueta(valor);
        emisor.ins("la " + registros.enteroTemp() + ", " + etiqueta);
        emisor.ins("fld " + registroDouble + ", 0(" + registros.enteroTemp() + ")");
    }

    private void cargarEspecial(String nombre, String registroDouble, EmisorRiscV emisor) {
        if (nombre.equals("P")) {
            emisor.ins("fcvt.d.w " + registroDouble + ", " + registros.p());
            return;
        }
        if (nombre.equals("H")) {
            emisor.ins("fcvt.d.w " + registroDouble + ", " + registros.h());
            return;
        }
        if (nombre.equals("R")) {
            emisor.ins("fcvt.d.w " + registroDouble + ", " + registros.r());
            return;
        }
        emisor.ins("fmv.d " + registroDouble + ", " + registros.a0Ret());
    }

    private void guardarEspecial(String nombre, String registroDouble, EmisorRiscV emisor) {
        if (nombre.equals("P")) {
            emisor.ins("fcvt.w.d " + registros.p() + ", " + registroDouble);
            return;
        }
        if (nombre.equals("H")) {
            emisor.ins("fcvt.w.d " + registros.h() + ", " + registroDouble);
            return;
        }
        if (nombre.equals("R")) {
            emisor.ins("fcvt.w.d " + registros.r() + ", " + registroDouble);
            return;
        }
        emisor.ins("fmv.d " + registros.a0Ret() + ", " + registroDouble);
    }

    private boolean esRegistroEspecial(String nombre) {
        return "P".equals(nombre) || "H".equals(nombre) || "R".equals(nombre) || "A0".equals(nombre);
    }

    private boolean esEntero(String valor) {
        if (valor == null || valor.isEmpty()) {
            return false;
        }
        for (int i = 0; i < valor.length(); i++) {
            char c = valor.charAt(i);
            if (i == 0 && (c == '-' || c == '+')) {
                if (valor.length() == 1) {
                    return false;
                }
                continue;
            }
            if (!Character.isDigit(c)) {
                return false;
            }
        }
        return true;
    }
}
