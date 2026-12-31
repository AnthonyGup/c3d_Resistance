package cunoc.compi2.c3d_resistance.ast.declaracion;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.ast.programa.Bloque;
import cunoc.compi2.c3d_resistance.c3d.ContextoC3D;
import cunoc.compi2.c3d_resistance.c3d.ResultadoC3D;
import cunoc.compi2.c3d_resistance.semantico.CategoriaSimbolo;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.FirmaFuncion;
import cunoc.compi2.c3d_resistance.semantico.Simbolo;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;
import java.util.ArrayList;
import java.util.List;

public class Metodo extends Nodo {

    private final boolean override;
    private final String visibilidad;
    private final Tipo tipoRetorno;
    private final String nombreTipoRetorno;
    private final int dimensionesRetorno;
    private final String nombre;
    private final List<Parametro> parametros;
    private final Bloque cuerpo;

    public Metodo(boolean override, String visibilidad, Tipo tipoRetorno, String nombreTipoRetorno, int dimensionesRetorno, String nombre, List<Parametro> parametros, Bloque cuerpo, int linea, int columna) {
        super(linea, columna);
        this.override = override;
        this.visibilidad = visibilidad;
        this.tipoRetorno = tipoRetorno;
        this.nombreTipoRetorno = nombreTipoRetorno;
        this.dimensionesRetorno = dimensionesRetorno;
        this.nombre = nombre;
        this.parametros = List.copyOf(parametros);
        this.cuerpo = cuerpo;
    }

    public boolean isOverride() {
        return override;
    }

    public String getVisibilidad() {
        return visibilidad;
    }

    public Tipo getTipoRetorno() {
        return tipoRetorno;
    }

    public String getNombreTipoRetorno() {
        return nombreTipoRetorno;
    }

    public int getDimensionesRetorno() {
        return dimensionesRetorno;
    }

    public String getNombre() {
        return nombre;
    }

    public List<Parametro> getParametros() {
        return parametros;
    }

    public Bloque getCuerpo() {
        return cuerpo;
    }



    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        TipoSemantico retorno = obtenerTipoRetorno(ctx);
        ctx.getTablaSimbolos().abrirAmbito("metodo:" + nombre);
        for (Parametro parametro : parametros) {
            parametro.analizar(ctx);
            declararParametro(ctx, parametro);
        }
        ctx.entrarFuncion(retorno);
        cuerpo.analizar(ctx);
        if (retorno != null && retorno.getTipo() != Tipo.VOID && !cuerpo.getFlujoSalida().siempreRetorna()) {
            ctx.reportar("El metodo '" + nombre + "' debe retornar un valor", getLinea(), getColumna());
        }
        ctx.salirFuncion();
        ctx.getTablaSimbolos().cerrarAmbito();
        return TipoSemantico.de(Tipo.VOID);
    }

    @Override
    public ResultadoC3D generar(ContextoC3D ctx) {
        String clase = ctx.getClaseActual();
        java.util.List<TipoSemantico> tiposParametros = Parametro.tipos(parametros);
        String etiquetaMetodo = ctx.getTablaTipos().buscarMetodos(clase, nombre).stream()
                .filter(firma -> firma.coincidenciaExacta(tiposParametros))
                .map(cunoc.compi2.c3d_resistance.semantico.FirmaFuncion::getNombreInterno)
                .findFirst()
                .orElseGet(() -> ctx.etiquetaMetodo(clase, nombre, parametros.size()));
        ctx.emitir("label", ctx.literal(String.valueOf(parametros.size() + 1)), null, ctx.etiqueta(etiquetaMetodo));
        ctx.entrarFuncion();
        ctx.declararVariable("this", new TipoSemantico(Tipo.STRUCT, clase, 0));
        for (Parametro parametro : parametros) {
            ctx.declararVariable(parametro.getNombre(), new TipoSemantico(parametro.getTipo(), parametro.getNombreTipo(), parametro.esArreglo() ? 1 : 0));
        }
        cuerpo.generar(ctx);
        if (tipoRetorno == Tipo.VOID) {
            ctx.emitir("ret", null, null, null);
        } else {
            ctx.emitir("ret", ctx.literal("0"), null, null);
        }
        ctx.salirFuncion();
        return null;
    }

    private TipoSemantico obtenerTipoRetorno(ContextoSemantico ctx) {
        TipoSemantico retorno = new TipoSemantico(tipoRetorno, nombreTipoRetorno, dimensionesRetorno);
        if (tipoRetorno == Tipo.STRUCT) {
            if (nombreTipoRetorno == null) {
                ctx.reportar("El tipo de retorno del metodo '" + nombre + "' no es valido", getLinea(), getColumna());
                return null;
            }
            if (!ctx.getTablaTipos().existeTipo(nombreTipoRetorno)) {
                ctx.reportar("El tipo '" + nombreTipoRetorno + "' no existe", getLinea(), getColumna());
                return null;
            }
        }
        return retorno;
    }

    private void declararParametro(ContextoSemantico ctx, Parametro parametro) {
        int dimensiones = parametro.esArreglo() ? 1 : 0;
        Simbolo simbolo = new Simbolo(parametro.getNombre(), parametro.getTipo(), parametro.getNombreTipo(), CategoriaSimbolo.PARAMETRO, dimensiones, -1, parametro.getLinea(), parametro.getColumna());
        if (!ctx.getTablaSimbolos().declarar(simbolo)) {
            ctx.reportar("El parametro '" + parametro.getNombre() + "' ya esta declarado", parametro.getLinea(), parametro.getColumna());
        }
    }
}
