package cunoc.compi2.c3d_resistance.ast.declaracion;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.c3d.ContextoC3D;
import cunoc.compi2.c3d_resistance.c3d.ResultadoC3D;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;
import cunoc.compi2.c3d_resistance.semantico.helpers.CompatibilidadTipos;

public class Atributo extends Nodo {

    private final String visibilidad;
    private final Tipo tipo;
    private final String nombreTipo;
    private final int dimensiones;
    private final String nombre;
    private final Nodo inicializador;

    public Atributo(String visibilidad, Tipo tipo, String nombreTipo, int dimensiones, String nombre, Nodo inicializador, int linea, int columna) {
        super(linea, columna);
        this.visibilidad = visibilidad;
        this.tipo = tipo;
        this.nombreTipo = nombreTipo;
        this.dimensiones = dimensiones;
        this.nombre = nombre;
        this.inicializador = inicializador;
    }

    public String getVisibilidad() {
        return visibilidad;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public String getNombreTipo() {
        return nombreTipo;
    }

    public int getDimensiones() {
        return dimensiones;
    }

    public String getNombre() {
        return nombre;
    }

    public Nodo getInicializador() {
        return inicializador;
    }

    public TipoSemantico getTipoSemantico() {
        return new TipoSemantico(tipo, nombreTipo, dimensiones);
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        TipoSemantico tipoAtributo = getTipoSemantico();
        if (tipo == Tipo.STRUCT) {
            if (nombreTipo == null) {
                ctx.reportar("El tipo del atributo '" + nombre + "' no es valido", getLinea(), getColumna());
                return TipoSemantico.de(Tipo.VOID);
            }
            if (!ctx.getTablaTipos().existeTipo(nombreTipo)) {
                ctx.reportar("El tipo '" + nombreTipo + "' no existe", getLinea(), getColumna());
                return TipoSemantico.de(Tipo.VOID);
            }
        }
        if (inicializador != null) {
            TipoSemantico tipoInicializador = inicializador.analizar(ctx);
            if (tipoInicializador != null) {
                if (!CompatibilidadTipos.esAsignable(tipoAtributo, tipoInicializador, ctx.getTablaTipos())) {
                    ctx.reportar("No se puede inicializar el atributo '" + nombre + "' con un valor de tipo " + tipoInicializador.getTipo(), getLinea(), getColumna());
                }
            }
        }
        return TipoSemantico.de(Tipo.VOID);
    }

    @Override
    public ResultadoC3D generar(ContextoC3D ctx) {
        return null;
    }
}
