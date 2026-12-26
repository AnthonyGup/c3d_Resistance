package cunoc.compi2.c3d_resistance.interprete;

import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Valor {

    public enum TipoValor {
        NUMERUS, DECIMALIS, LITTERA, TEXTUM, VERUM, FALSUS, NULO, REFERENCIA
    }

    private final TipoValor tipo;
    private final Object valor;
    private final String nombreTipo;

    private Valor(TipoValor tipo, Object valor, String nombreTipo) {
        this.tipo = tipo;
        this.valor = valor;
        this.nombreTipo = nombreTipo;
    }

    public TipoValor getTipo() {
        return tipo;
    }

    public Object getValor() {
        return valor;
    }

    public String getNombreTipo() {
        return nombreTipo;
    }

    public boolean esNulo() {
        return tipo == TipoValor.NULO;
    }

    public boolean esNumero() {
        return tipo == TipoValor.NUMERUS || tipo == TipoValor.DECIMALIS;
    }

    public double comoNumero() {
        if (valor instanceof Number) {
            return ((Number) valor).doubleValue();
        }
        if (valor instanceof String s) {
            if (tipo == TipoValor.LITTERA && s.length() == 1) {
                return s.charAt(0);
            }
            try {
                return Double.parseDouble(s);
            } catch (NumberFormatException ignored) {
                return 0;
            }
        }
        return 0;
    }

    public long comoEntero() {
        return (long) comoNumero();
    }

    public boolean comoBooleano() {
        if (tipo == TipoValor.VERUM) {
            return true;
        }
        if (tipo == TipoValor.FALSUS) {
            return false;
        }
        if (valor instanceof Boolean) {
            return (Boolean) valor;
        }
        return comoNumero() != 0;
    }

    public String comoTexto() {
        if (valor == null) {
            return "null";
        }
        return valor.toString();
    }

    public static Valor numerus(double v) {
        return new Valor(TipoValor.NUMERUS, v, null);
    }

    public static Valor numerus(int v) {
        return new Valor(TipoValor.NUMERUS, (double) v, null);
    }

    public static Valor decimalis(double v) {
        return new Valor(TipoValor.DECIMALIS, v, null);
    }

    public static Valor littera(char v) {
        return new Valor(TipoValor.LITTERA, String.valueOf(v), null);
    }

    public static Valor textum(String v) {
        return new Valor(TipoValor.TEXTUM, v, null);
    }

    public static Valor verum() {
        return new Valor(TipoValor.VERUM, Boolean.TRUE, null);
    }

    public static Valor falsus() {
        return new Valor(TipoValor.FALSUS, Boolean.FALSE, null);
    }

    public static Valor nulo() {
        return new Valor(TipoValor.NULO, null, null);
    }

    public static Valor referencia(String nombreTipo, Object ref) {
        return new Valor(TipoValor.REFERENCIA, ref, nombreTipo);
    }

    @Override
    public String toString() {
        switch (tipo) {
            case VERUM:
                return "verum";
            case FALSUS:
                return "falsus";
            case NULO:
                return "null";
            case LITTERA:
                return "'" + comoTexto() + "'";
            case TEXTUM:
                return "\"" + comoTexto() + "\"";
            case NUMERUS:
            case DECIMALIS:
                return comoTexto();
            case REFERENCIA:
                return "ref(" + nombreTipo + ")=" + valor;
            default:
                return String.valueOf(valor);
        }
    }

    public static Valor desdeTipoSemantico(TipoSemantico ts, Object valor) {
        if (valor == null) {
            return nulo();
        }
        switch (ts.getTipo()) {
            case NUMERUS:
                return numerus(Double.parseDouble(valor.toString()));
            case DECIMALIS:
                return decimalis(Double.parseDouble(valor.toString()));
            case LITTERA:
                return littera(valor.toString().charAt(0));
            case TEXTUM:
                return textum(valor.toString());
            case BOOL:
                return Boolean.parseBoolean(valor.toString()) ? verum() : falsus();
            case STRUCT:
                return referencia(ts.getNombreTipo(), valor);
            case NULO:
            default:
                return nulo();
        }
    }
}