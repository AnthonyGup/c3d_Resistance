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

public class ConstructorDecl extends Nodo {

    private final String visibilidad;
    private final String nombre;
    private final List<Parametro> parametros;
    private final Bloque cuerpo;

    public ConstructorDecl(String visibilidad, String nombre, List<Parametro> parametros, Bloque cuerpo, int linea, int columna) {
        super(linea, columna);
        this.visibilidad = visibilidad;
        this.nombre = nombre;
        this.parametros = List.copyOf(parametros);
        this.cuerpo = cuerpo;
    }

    public String getVisibilidad() {
        return visibilidad;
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
        List<TipoSemantico> tiposParametros = new ArrayList<>();
        List<Boolean> porReferencia = new ArrayList<>();
        for (Parametro parametro : parametros) {
            parametro.analizar(ctx);
            tiposParametros.add(parametro.getTipoSemantico());
            porReferencia.add(parametro.esPorReferencia());
        }
        TipoSemantico retorno = TipoSemantico.struct(clase);
        return new FirmaFuncion(clase, retorno, tiposParametros, porReferencia, CategoriaSimbolo.CONSTRUCTOR, clase);
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        if (ctx.getClaseActual() == null) {
            ctx.reportar("Un constructor solo puede declararse dentro de una clase", getLinea(), getColumna());
            return TipoSemantico.de(Tipo.VOID);
        }
        if (!nombre.equals(ctx.getClaseActual())) {
            ctx.reportar("El constructor debe tener el nombre de la clase '" + ctx.getClaseActual() + "'", getLinea(), getColumna());
            return TipoSemantico.de(Tipo.VOID);
        }
        ctx.getTablaSimbolos().abrirAmbito("constructor:" + nombre);
        for (Parametro parametro : parametros) {
            declararParametro(ctx, parametro);
        }
        ctx.entrarFuncion(TipoSemantico.de(Tipo.VOID));
        cuerpo.analizar(ctx);
        ctx.salirFuncion();
        ctx.getTablaSimbolos().cerrarAmbito();
        return TipoSemantico.de(Tipo.VOID);
    }

    private void declararParametro(ContextoSemantico ctx, Parametro parametro) {
        int dimensiones = parametro.esArreglo() ? 1 : 0;
        Simbolo simbolo = new Simbolo(parametro.getNombre(), parametro.getTipo(), parametro.getNombreTipo(), CategoriaSimbolo.PARAMETRO, dimensiones, parametro.getLinea(), parametro.getColumna());
        if (!ctx.getTablaSimbolos().declarar(simbolo)) {
            ctx.reportar("El parametro '" + parametro.getNombre() + "' ya esta declarado", parametro.getLinea(), parametro.getColumna());
        }
    }
}
