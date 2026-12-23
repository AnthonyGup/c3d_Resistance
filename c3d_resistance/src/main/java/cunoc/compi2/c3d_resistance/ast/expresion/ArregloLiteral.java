package cunoc.compi2.c3d_resistance.ast.expresion;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.c3d.ContextoC3D;
import cunoc.compi2.c3d_resistance.c3d.Operando;
import cunoc.compi2.c3d_resistance.c3d.ResultadoC3D;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;
import cunoc.compi2.c3d_resistance.semantico.helpers.CompatibilidadTipos;
import java.util.ArrayList;
import java.util.List;

public class ArregloLiteral extends Nodo {

    private final List<Nodo> valores;

    public ArregloLiteral(List<Nodo> valores, int linea, int columna) {
        super(linea, columna);
        this.valores = List.copyOf(valores);
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        if (valores.isEmpty()) {
            ctx.reportar("No se puede inferir el tipo de un arreglo vacio", getLinea(), getColumna());
            return null;
        }
        List<TipoSemantico> tipos = new ArrayList<>();
        for (Nodo valor : valores) {
            tipos.add(valor.analizar(ctx));
        }
        boolean hayError = false;
        TipoSemantico tipoComun = null;
        for (TipoSemantico tipo : tipos) {
            if (tipo == null) {
                hayError = true;
                continue;
            }
            if (tipoComun == null) {
                tipoComun = tipo;
                continue;
            }
            tipoComun = combinar(tipoComun, tipo, ctx);
            if (tipoComun == null) {
                hayError = true;
            }
        }
        if (hayError || tipoComun == null) {
            return null;
        }
        return TipoSemantico.arreglo(tipoComun.getTipo(), tipoComun.getNombreTipo(), tipoComun.getDimensiones() + 1);
    }

    private TipoSemantico combinar(TipoSemantico a, TipoSemantico b, ContextoSemantico ctx) {
        if (CompatibilidadTipos.equivalentes(a, b)) {
            return a;
        }
        if (esPromocionNumerica(a, b)) {
            if (a.getTipo() == Tipo.DECIMALIS || b.getTipo() == Tipo.DECIMALIS) {
                return new TipoSemantico(Tipo.DECIMALIS, null, a.getDimensiones());
            }
            return new TipoSemantico(Tipo.NUMERUS, null, a.getDimensiones());
        }
        if (CompatibilidadTipos.esAsignable(a, b, ctx.getTablaTipos())) {
            return a;
        }
        if (CompatibilidadTipos.esAsignable(b, a, ctx.getTablaTipos())) {
            return b;
        }
        ctx.reportar("Todos los elementos del arreglo deben tener tipos compatibles", getLinea(), getColumna());
        return null;
    }

    private boolean esPromocionNumerica(TipoSemantico a, TipoSemantico b) {
        if (a.esArreglo() != b.esArreglo()) {
            return false;
        }
        if (a.getDimensiones() != b.getDimensiones()) {
            return false;
        }
        if (a.getTipo() == Tipo.STRUCT || b.getTipo() == Tipo.STRUCT) {
            return false;
        }
        boolean aNumerico = a.getTipo() == Tipo.NUMERUS || a.getTipo() == Tipo.DECIMALIS;
        boolean bNumerico = b.getTipo() == Tipo.NUMERUS || b.getTipo() == Tipo.DECIMALIS;
        return aNumerico && bNumerico;
    }

    public List<Nodo> getValores() {
        return valores;
    }

    @Override
    public ResultadoC3D generar(ContextoC3D ctx) {
        Operando base = ctx.nuevoTemporal();
        Operando heap = ctx.heap();
        ctx.emitir("=", heap, null, base);
        ctx.emitir("+", heap, ctx.literal(String.valueOf(valores.size())), heap);
        TipoSemantico tipoElemento = null;
        for (int i = 0; i < valores.size(); i++) {
            Nodo valorNodo = valores.get(i);
            ResultadoC3D valor = valorNodo.generar(ctx);
            if (valor == null || valor.getLugar() == null) {
                continue;
            }
            if (tipoElemento == null) {
                tipoElemento = valor.getTipo();
            }
            Operando indice = ctx.nuevoTemporal();
            ctx.emitir("+", base, ctx.literal(String.valueOf(i)), indice);
            ctx.emitir("[]=", valor.getLugar(), indice, base);
        }
        TipoSemantico tipoArreglo = null;
        if (tipoElemento != null) {
            tipoArreglo = TipoSemantico.arreglo(tipoElemento.getTipo(), tipoElemento.getNombreTipo(), tipoElemento.getDimensiones() + 1);
        }
        return new ResultadoC3D(base, tipoArreglo);
    }
}
