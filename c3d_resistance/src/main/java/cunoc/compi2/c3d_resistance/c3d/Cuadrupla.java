package cunoc.compi2.c3d_resistance.c3d;

public class Cuadrupla {

    private final String operacion;
    private final Operando arg1;
    private final Operando arg2;
    private final Operando resultado;

    public Cuadrupla(String operacion, Operando arg1, Operando arg2, Operando resultado) {
        this.operacion = operacion;
        this.arg1 = arg1;
        this.arg2 = arg2;
        this.resultado = resultado;
    }

    public String getOperacion() {
        return operacion;
    }

    public Operando getArg1() {
        return arg1;
    }

    public Operando getArg2() {
        return arg2;
    }

    public Operando getResultado() {
        return resultado;
    }
}
