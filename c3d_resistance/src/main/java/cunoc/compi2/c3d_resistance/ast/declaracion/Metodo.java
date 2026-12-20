package cunoc.compi2.c3d_resistance.ast.declaracion;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.ast.programa.Bloque;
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

    public FirmaFuncion crearFirma(ContextoSemantico ctx, String clase) {
        if (ctx.esNombreReservado(nombre)) {
            ctx.reportar("El nombre '" + nombre + "' es reservado", getLinea(), getColumna());
        }
        TipoSemantico retorno = obtenerTipoRetorno(ctx);
        List<TipoSemantico> tiposParametros = new ArrayList<>();
        List<Boolean> porReferencia = new ArrayList<>();
        for (Parametro parametro : parametros) {
            parametro.analizar(ctx);
            tiposParametros.add(parametro.getTipoSemantico());
            porReferencia.add(parametro.esPorReferencia());
        }
        return new FirmaFuncion(nombre, retorno, tiposParametros, porReferencia, CategoriaSimbolo.METODO, clase);
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        TipoSemantico retorno = new TipoSemantico(tipoRetorno, nombreTipoRetorno, dimensionesRetorno);
        ctx.getTablaSimbolos().abrirAmbito("metodo:" + nombre);
        for (Parametro parametro : parametros) {
            declararParametro(ctx, parametro);
        }
        ctx.entrarFuncion(retorno);
        cuerpo.analizar(ctx);
        if (ctx.faltaRetorno()) {
            ctx.reportar("El metodo '" + nombre + "' debe retornar un valor", getLinea(), getColumna());
        }
        ctx.salirFuncion();
        ctx.getTablaSimbolos().cerrarAmbito();
        return TipoSemantico.de(Tipo.VOID);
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
        Simbolo simbolo = new Simbolo(parametro.getNombre(), parametro.getTipo(), parametro.getNombreTipo(), CategoriaSimbolo.PARAMETRO, dimensiones, parametro.getLinea(), parametro.getColumna());
        if (!ctx.getTablaSimbolos().declarar(simbolo)) {
            ctx.reportar("El parametro '" + parametro.getNombre() + "' ya esta declarado", parametro.getLinea(), parametro.getColumna());
        }
    }
}
