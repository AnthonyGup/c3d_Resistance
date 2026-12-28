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
        // Se reserva antes de evaluar los valores para que sus propias reservas no se encimen.
        Operando base = ctx.nuevoTemporal();
        ctx.emitir("=", ctx.heap(), null, base);
        ctx.emitir("+", ctx.heap(), ctx.literal(String.valueOf(valores.size())), ctx.heap());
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
            ctx.emitir("[]=", valor.getLugar(), ctx.literal(String.valueOf(i)), base);
        }
        TipoSemantico tipoArreglo = null;
        if (tipoElemento != null) {
            tipoArreglo = TipoSemantico.arreglo(tipoElemento.getTipo(), tipoElemento.getNombreTipo(), tipoElemento.getDimensiones() + 1);
        }
        return new ResultadoC3D(base, tipoArreglo);
    }

    /** Literal N-D contiguo, con la misma cabecera [dimensiones][strides] que NuevoArreglo. */
    public ResultadoC3D generarPlano(ContextoC3D ctx, int dimensiones) {
        List<Integer> tamanos = new ArrayList<>();
        List<Nodo> nivel = valores;
        List<Nodo> hojas = valores;
        for (int d = 0; d < dimensiones; d++) {
            tamanos.add(nivel.size());
            if (d < dimensiones - 1) {
                List<Nodo> siguientes = new ArrayList<>();
                for (Nodo nodo : hojas) {
                    if (!(nodo instanceof ArregloLiteral literal)) {
                        return generar(ctx);
                    }
                    siguientes.addAll(literal.valores);
                }
                nivel = ((ArregloLiteral) nivel.get(0)).valores;
                hojas = siguientes;
            }
        }
        Operando inicio = ctx.nuevoTemporal();
        ctx.emitir("=", ctx.heap(), null, inicio);
        ctx.emitir("+", ctx.heap(), ctx.literal(String.valueOf(1 + dimensiones + hojas.size())), ctx.heap());
        ctx.emitir("[]=", ctx.literal(String.valueOf(dimensiones)), ctx.literal("0"), inicio);
        int stride = hojas.size();
        for (int d = 0; d < dimensiones; d++) {
            stride /= Math.max(1, tamanos.get(d));
            ctx.emitir("[]=", ctx.literal(String.valueOf(stride)), ctx.literal(String.valueOf(d + 1)), inicio);
        }
        Operando base = ctx.nuevoTemporal();
        ctx.emitir("+", inicio, ctx.literal(String.valueOf(1 + dimensiones)), base);
        TipoSemantico tipoElemento = null;
        for (int i = 0; i < hojas.size(); i++) {
            ResultadoC3D valor = hojas.get(i).generar(ctx);
            if (valor == null || valor.getLugar() == null) {
                continue;
            }
            tipoElemento = valor.getTipo();
            ctx.emitir("[]=", valor.getLugar(), ctx.literal(String.valueOf(i)), base);
        }
        TipoSemantico tipoArreglo = tipoElemento == null ? null
                : TipoSemantico.arreglo(tipoElemento.getTipo(), tipoElemento.getNombreTipo(), dimensiones);
        return new ResultadoC3D(base, tipoArreglo);
    }
}
