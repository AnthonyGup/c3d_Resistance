package cunoc.compi2.c3d_resistance.semantico;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.programa.Bloque;
import cunoc.compi2.c3d_resistance.ast.sentencia.Continuar;
import cunoc.compi2.c3d_resistance.ast.sentencia.HacerMientras;
import cunoc.compi2.c3d_resistance.ast.sentencia.Mientras;
import cunoc.compi2.c3d_resistance.ast.sentencia.Para;
import cunoc.compi2.c3d_resistance.ast.sentencia.RamaSi;
import cunoc.compi2.c3d_resistance.ast.sentencia.Retorno;
import cunoc.compi2.c3d_resistance.ast.sentencia.Romper;
import cunoc.compi2.c3d_resistance.ast.sentencia.Seleccion;
import cunoc.compi2.c3d_resistance.ast.sentencia.Si;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public final class AnalizadorFlujo {

    public enum TipoFlujo {
        NORMAL,
        RETORNO,
        BREAK,
        CONTINUE
    }

    public record ResultadoFlujo(Set<TipoFlujo> salidas) {
        public boolean siempreRetorna() {
            return salidas.equals(EnumSet.of(TipoFlujo.RETORNO));
        }

        public boolean puedeContinuarNormal() {
            return salidas.contains(TipoFlujo.NORMAL);
        }
    }

    private static final ResultadoFlujo NORMAL = new ResultadoFlujo(EnumSet.of(TipoFlujo.NORMAL));
    private static final ResultadoFlujo RETORNO = new ResultadoFlujo(EnumSet.of(TipoFlujo.RETORNO));
    private static final ResultadoFlujo BREAK = new ResultadoFlujo(EnumSet.of(TipoFlujo.BREAK));
    private static final ResultadoFlujo CONTINUE = new ResultadoFlujo(EnumSet.of(TipoFlujo.CONTINUE));

    private AnalizadorFlujo() {
    }

    public static ResultadoFlujo evaluar(Nodo nodo) {
        if (nodo == null) {
            return NORMAL;
        }
        if (nodo instanceof Retorno) {
            return RETORNO;
        }
        if (nodo instanceof Romper) {
            return BREAK;
        }
        if (nodo instanceof Continuar) {
            return CONTINUE;
        }
        if (nodo instanceof Bloque bloque) {
            return evaluarLista(bloque.getSentencias());
        }
        if (nodo instanceof Si si) {
            Set<TipoFlujo> salidas = EnumSet.noneOf(TipoFlujo.class);
            salidas.addAll(evaluar(si.getBloqueSi()).salidas());
            List<RamaSi> ramas = si.getRamas();
            for (RamaSi rama : ramas) {
                salidas.addAll(evaluar(rama.getBloque()).salidas());
            }
            if (ramas.isEmpty() || !ramas.get(ramas.size() - 1).esElse()) {
                salidas.add(TipoFlujo.NORMAL);
            }
            return new ResultadoFlujo(salidas);
        }
        if (nodo instanceof Para || nodo instanceof Mientras || nodo instanceof HacerMientras
                || nodo instanceof Seleccion) {
            return NORMAL;
        }
        return NORMAL;
    }

    public static ResultadoFlujo evaluarLista(List<Nodo> sentencias) {
        if (sentencias == null || sentencias.isEmpty()) {
            return NORMAL;
        }
        Set<TipoFlujo> salidas = EnumSet.of(TipoFlujo.NORMAL);
        boolean alcanzable = true;
        for (Nodo nodo : sentencias) {
            if (!alcanzable) {
                break;
            }
            ResultadoFlujo flujo = evaluar(nodo);
            salidas = EnumSet.copyOf(flujo.salidas());
            if (!flujo.puedeContinuarNormal()) {
                alcanzable = false;
            }
        }
        return new ResultadoFlujo(salidas);
    }

    public static ResultadoFlujo analizarBloque(Bloque bloque, ContextoSemantico ctx) {
        List<Nodo> sentencias = bloque.getSentencias();
        Set<TipoFlujo> salidas = EnumSet.of(TipoFlujo.NORMAL);
        boolean alcanzable = true;
        boolean advertidoTramo = false;
        for (Nodo nodo : sentencias) {
            if (!alcanzable) {
                if (!advertidoTramo) {
                    ctx.advertir("Sentencia inalcanzable: codigo despues de una sentencia de transferencia de control",
                            nodo.getLinea(), nodo.getColumna());
                    advertidoTramo = true;
                }
                continue;
            }
            ResultadoFlujo flujo = evaluar(nodo);
            salidas = EnumSet.copyOf(flujo.salidas());
            if (!flujo.puedeContinuarNormal()) {
                alcanzable = false;
                advertidoTramo = false;
            }
        }
        return new ResultadoFlujo(salidas);
    }
}
