package cunoc.compi2.c3d_resistance.ast.sentencia;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.c3d.ContextoC3D;
import cunoc.compi2.c3d_resistance.c3d.ResultadoC3D;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;
import java.util.List;

public class Imprimir extends Nodo {

    private final List<Nodo> expresiones;
    private final boolean saltoLinea;

    public Imprimir(List<Nodo> expresiones, int linea, int columna) {
        this(expresiones, linea, columna, true);
    }

    public Imprimir(List<Nodo> expresiones, int linea, int columna, boolean saltoLinea) {
        super(linea, columna);
        this.expresiones = List.copyOf(expresiones);
        this.saltoLinea = saltoLinea;
    }

    public List<Nodo> getExpresiones() {
        return expresiones;
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        for (Nodo expresion : expresiones) {
            expresion.analizar(ctx);
        }
        return TipoSemantico.de(Tipo.VOID);
    }

    @Override
    public ResultadoC3D generar(ContextoC3D ctx) {
        for (Nodo expresion : expresiones) {
            ResultadoC3D valor = expresion.generar(ctx);
            if (valor == null || valor.getLugar() == null) {
                continue;
            }
            String operacion = "print_d";
            TipoSemantico tipo = valor.getTipo();
            if (tipo != null) {
                switch (tipo.getTipo()) {
                    case DECIMALIS -> operacion = "print_f";
                    case TEXTUM -> operacion = "print_str";
                    case LITTERA -> operacion = "print_c";
                    case BOOL -> operacion = "print_bool";
                    default -> {
                    }
                }
            }
            ctx.emitir(operacion, valor.getLugar(), null, null);
        }
        if (saltoLinea) {
            ctx.emitir("print_c", ctx.literal("10"), null, null);
        }
        return null;
    }
}
