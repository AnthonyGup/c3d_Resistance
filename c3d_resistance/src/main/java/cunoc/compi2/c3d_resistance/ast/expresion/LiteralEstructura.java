package cunoc.compi2.c3d_resistance.ast.expresion;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.c3d.ContextoC3D;
import cunoc.compi2.c3d_resistance.c3d.Operando;
import cunoc.compi2.c3d_resistance.c3d.ResultadoC3D;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.InfoClase;
import cunoc.compi2.c3d_resistance.semantico.InfoEstructura;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;
import java.util.List;

public class LiteralEstructura extends Nodo {

    private final String nombreTipo;
    private final List<Nodo> valores;

    public LiteralEstructura(List<Nodo> valores, String nombreTipo, int linea, int columna) {
        super(linea, columna);
        this.valores = List.copyOf(valores);
        this.nombreTipo = nombreTipo;
    }

    public String getNombreTipo() {
        return nombreTipo;
    }

    public List<Nodo> getValores() {
        return valores;
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        InfoClase clase = ctx.getTablaTipos().buscarClase(nombreTipo);
        if (clase != null) {
            if (valores.size() > clase.getAtributos().size()) {
                ctx.reportar("La clase '" + nombreTipo + "' tiene mas inicializadores que atributos", getLinea(), getColumna());
            }
            return TipoSemantico.struct(nombreTipo);
        }
        InfoEstructura estructura = ctx.getTablaTipos().buscarEstructura(nombreTipo);
        if (estructura != null) {
            if (valores.size() > estructura.getCampos().size()) {
                ctx.reportar("La estructura '" + nombreTipo + "' tiene mas inicializadores que campos", getLinea(), getColumna());
            }
            return TipoSemantico.struct(nombreTipo);
        }
        ctx.reportar("El tipo '" + nombreTipo + "' no existe", getLinea(), getColumna());
        return null;
    }

    @Override
    public ResultadoC3D generar(ContextoC3D ctx) {
        Operando heap = ctx.heap();
        Operando base = ctx.nuevoTemporal();
        ctx.emitir("=", heap, null, base);

        List<Nodo> campos = ctx.getCamposEstructura(nombreTipo);
        int tamano = Math.max(valores.size(), campos == null ? 1 : campos.size());
        // Un literal de clase deja la celda 0 para el identificador de clase.
        int inicio = ctx.getTablaTipos().buscarClase(nombreTipo) == null ? 0 : 1;
        if (inicio == 1) {
            tamano = ctx.getTablaTipos().tamanoObjeto(nombreTipo);
        }
        ctx.emitir("+", heap, ctx.literal(String.valueOf(tamano)), heap);
        if (inicio == 1) {
            ctx.emitir("[]=", ctx.literal(String.valueOf(ctx.getTablaTipos().idClase(nombreTipo))), ctx.literal("0"), base);
        }

        for (int i = 0; i < valores.size(); i++) {
            Nodo valorNodo = valores.get(i);
            ResultadoC3D valor = valorNodo.generar(ctx);
            if (valor == null || valor.getLugar() == null) {
                continue;
            }
            Operando indice = ctx.literal(String.valueOf(inicio + i));
            ctx.emitir("[]=", valor.getLugar(), indice, base);
        }

        return new ResultadoC3D(base, TipoSemantico.struct(nombreTipo));
    }
}
