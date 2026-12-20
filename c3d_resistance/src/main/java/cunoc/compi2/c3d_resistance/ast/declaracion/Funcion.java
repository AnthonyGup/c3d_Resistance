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

public class Funcion extends Nodo {

    private final String nombre;
    private final List<Parametro> parametros;
    private final Tipo tipoRetorno;
    private final String nombreTipoRetorno;
    private final Bloque cuerpo;

    public Funcion(int linea, int columna, String nombre, List<Parametro> parametros, Tipo tipoRetorno, String nombreTipoRetorno, Bloque cuerpo) {
        super(linea, columna);
        this.nombre = nombre;
        this.parametros = parametros;
        this.tipoRetorno = tipoRetorno;
        this.nombreTipoRetorno = nombreTipoRetorno;
        this.cuerpo = cuerpo;
    }

    public String getNombre() {
        return nombre;
    }

    public List<Parametro> getParametros() {
        return parametros;
    }

    public Tipo getTipoRetorno() {
        return tipoRetorno;
    }

    public String getNombreTipoRetorno() {
        return nombreTipoRetorno;
    }

    public Bloque getCuerpo() {
        return cuerpo;
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        if (ctx.esNombreReservado(nombre)) {
            ctx.reportar("El nombre '" + nombre + "' es reservado", getLinea(), getColumna());
            return TipoSemantico.de(Tipo.VOID);
        }
        TipoSemantico retorno = obtenerTipoRetorno(ctx);
        FirmaFuncion firma = crearFirma(ctx, retorno);
        if (ctx.getTablaTipos().registrarFuncion(firma) == null) {
            ctx.reportar("La funcion '" + nombre + "' ya esta declarada con la misma firma", getLinea(), getColumna());
        }
        ctx.getTablaSimbolos().abrirAmbito("funcion:" + nombre);
        for (Parametro parametro : parametros) {
            declararParametro(ctx, parametro);
        }
        ctx.entrarFuncion(retorno);
        cuerpo.analizar(ctx);
        if (ctx.faltaRetorno()) {
            ctx.reportar("La funcion '" + nombre + "' debe retornar un valor", getLinea(), getColumna());
        }
        ctx.salirFuncion();
        ctx.getTablaSimbolos().cerrarAmbito();
        return TipoSemantico.de(Tipo.VOID);
    }

    private TipoSemantico obtenerTipoRetorno(ContextoSemantico ctx) {
        TipoSemantico retorno = new TipoSemantico(tipoRetorno, nombreTipoRetorno, 0);
        if (tipoRetorno == Tipo.STRUCT) {
            if (nombreTipoRetorno == null) {
                ctx.reportar("El tipo de retorno de la funcion '" + nombre + "' no es valido", getLinea(), getColumna());
                return null;
            }
            if (!ctx.getTablaTipos().existeTipo(nombreTipoRetorno)) {
                ctx.reportar("El tipo '" + nombreTipoRetorno + "' no existe", getLinea(), getColumna());
                return null;
            }
        }
        return retorno;
    }

    private FirmaFuncion crearFirma(ContextoSemantico ctx, TipoSemantico retorno) {
        List<TipoSemantico> tiposParametros = new ArrayList<>();
        List<Boolean> porReferencia = new ArrayList<>();
        for (Parametro parametro : parametros) {
            parametro.analizar(ctx);
            tiposParametros.add(parametro.getTipoSemantico());
            porReferencia.add(parametro.esPorReferencia());
        }
        return new FirmaFuncion(nombre, retorno, tiposParametros, porReferencia, CategoriaSimbolo.FUNCION, null);
    }

    private void declararParametro(ContextoSemantico ctx, Parametro parametro) {
        int dimensiones = parametro.esArreglo() ? 1 : 0;
        Simbolo simbolo = new Simbolo(parametro.getNombre(), parametro.getTipo(), parametro.getNombreTipo(), CategoriaSimbolo.PARAMETRO, dimensiones, parametro.getLinea(), parametro.getColumna());
        if (!ctx.getTablaSimbolos().declarar(simbolo)) {
            ctx.reportar("El parametro '" + parametro.getNombre() + "' ya esta declarado", parametro.getLinea(), parametro.getColumna());
        }
    }
}
