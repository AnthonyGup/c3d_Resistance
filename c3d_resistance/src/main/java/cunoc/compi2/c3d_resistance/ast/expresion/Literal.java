package cunoc.compi2.c3d_resistance.ast.expresion;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.c3d.ContextoC3D;
import cunoc.compi2.c3d_resistance.c3d.ResultadoC3D;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;

public class Literal extends Nodo {

    private final Tipo tipo;
    private final String valor;

    public Literal(Tipo tipo, String valor, int linea, int columna) {
        super(linea, columna);
        this.tipo = tipo;
        this.valor = valor;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public String getValor() {
        return valor;
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        return TipoSemantico.de(tipo);
    }

    @Override
    public ResultadoC3D generar(ContextoC3D ctx) {
        String valorC3D = valor;
        if (tipo == Tipo.BOOL) {
            if ("true".equals(valor) || "verum".equals(valor)) {
                valorC3D = "1";
            } else {
                valorC3D = "0";
            }
        }
        if (tipo == Tipo.TEXTUM) {
            return new ResultadoC3D(ctx.registrarCadena(valor), TipoSemantico.de(tipo));
        }
        if (tipo == Tipo.LITTERA && valor != null && valor.length() >= 2) {
            valorC3D = String.valueOf((int) decodificarCaracter(valor));
        }
        if (tipo == Tipo.NULO) {
            valorC3D = "0";
        }
        return new ResultadoC3D(ctx.literal(valorC3D), TipoSemantico.de(tipo));
    }

    private char decodificarCaracter(String valor) {
        char c = valor.charAt(1);
        if (c == '\\' && valor.length() >= 3) {
            char siguiente = valor.charAt(2);
            return switch (siguiente) {
                case 'n' -> '\n';
                case 't' -> '\t';
                case 'r' -> '\r';
                case '0' -> '\0';
                case '\\' -> '\\';
                case '\'' -> '\'';
                case '"' -> '"';
                default -> siguiente;
            };
        }
        return c;
    }
}
