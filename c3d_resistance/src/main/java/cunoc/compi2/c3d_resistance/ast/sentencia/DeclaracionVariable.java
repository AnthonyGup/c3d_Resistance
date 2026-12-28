package cunoc.compi2.c3d_resistance.ast.sentencia;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.ast.expresion.NuevoArreglo;
import cunoc.compi2.c3d_resistance.c3d.ContextoC3D;
import cunoc.compi2.c3d_resistance.c3d.Operando;
import cunoc.compi2.c3d_resistance.c3d.ResultadoC3D;
import cunoc.compi2.c3d_resistance.semantico.CategoriaSimbolo;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.InfoClase;
import cunoc.compi2.c3d_resistance.semantico.Simbolo;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;
import cunoc.compi2.c3d_resistance.semantico.helpers.CompatibilidadTipos;

import java.util.List;

public class DeclaracionVariable extends Nodo {

    private final String nombre;
    private final Tipo tipo;
    private final String nombreTipo;
    private final Nodo inicializador;
    private final List<Nodo> dimensiones;

    public DeclaracionVariable(String nombre, Tipo tipo, String nombreTipo, Nodo inicializador, int linea, int columna, List<Nodo> dim) {
        super(linea, columna);
        this.nombre = nombre;
        this.tipo = tipo;
        this.nombreTipo = nombreTipo;
        this.inicializador = inicializador;
        this.dimensiones = List.copyOf(dim);
    }

    public DeclaracionVariable(String nombre, Tipo tipo, String nombreTipo, Nodo inicializador, int linea, int columna) {
        super(linea, columna);
        this.nombre = nombre;
        this.tipo = tipo;
        this.nombreTipo = nombreTipo;
        this.inicializador = inicializador;
        dimensiones = List.of();
    }

    public String getNombre() {
        return nombre;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public String getNombreTipo() {
        return nombreTipo;
    }

    public Nodo getInicializador() {
        return inicializador;
    }

    public List<Nodo> getDimensiones() {
        return dimensiones;
    }

    public TipoSemantico obtenerTipo(ContextoSemantico ctx) {
        TipoSemantico tipoVariable = new TipoSemantico(tipo, nombreTipo, dimensiones.size());
        if (tipo == Tipo.STRUCT) {
            if (nombreTipo == null) {
                ctx.reportar("El tipo de la variable '" + nombre + "' no es valido", getLinea(), getColumna());
                return null;
            }
            if (!ctx.getTablaTipos().existeTipo(nombreTipo)) {
                ctx.reportar("El tipo '" + nombreTipo + "' no existe", getLinea(), getColumna());
                return null;
            }
        }
        for (Nodo dimension : dimensiones) {
            TipoSemantico tipoDimension = dimension.analizar(ctx);
            if (tipoDimension != null) {
                if (!CompatibilidadTipos.esNumerico(tipoDimension)) {
                    ctx.reportar("La dimension del arreglo debe ser numerica", getLinea(), getColumna());
                }
            }
        }
        return tipoVariable;
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        TipoSemantico tipoVariable = obtenerTipo(ctx);
        TipoSemantico tipoInicializador = null;
        if (inicializador != null) {
            tipoInicializador = inicializador.analizar(ctx);
        }
        if (tipoVariable != null && tipoInicializador != null) {
            if (!CompatibilidadTipos.esAsignable(tipoVariable, tipoInicializador, ctx.getTablaTipos())) {
                ctx.reportar("No se puede inicializar la variable '" + nombre + "' con un valor de tipo " + tipoInicializador.getTipo(), getLinea(), getColumna());
            }
        }
        if (tipoVariable == null) {
            return TipoSemantico.de(Tipo.VOID);
        }
        Simbolo simbolo = new Simbolo(nombre, tipo, nombreTipo, CategoriaSimbolo.VARIABLE, dimensiones.size(), -1, getLinea(), getColumna());
        if (!ctx.getTablaSimbolos().declarar(simbolo)) {
            ctx.reportar("La variable '" + nombre + "' ya esta declarada en este ambito", getLinea(), getColumna());
        }
        return TipoSemantico.de(Tipo.VOID);
    }

    @Override
    public ResultadoC3D generar(ContextoC3D ctx) {
        Operando direccion = ctx.declararVariable(nombre, new TipoSemantico(tipo, nombreTipo, dimensiones.size()));
        if (inicializador == null) {
            if (!dimensiones.isEmpty()) {
                NuevoArreglo nuevo = new NuevoArreglo(tipo, nombreTipo, dimensiones, getLinea(), getColumna());
                ResultadoC3D arreglo = nuevo.generar(ctx);
                if (arreglo != null && arreglo.getLugar() != null) {
                    ctx.emitir("=", arreglo.getLugar(), null, direccion);
                }
            } else if (tipo == Tipo.STRUCT && nombreTipo != null) {
                InfoClase info = ctx.getTablaTipos().buscarClase(nombreTipo);
                int cantidad = info == null ? 1 : Math.max(1, info.getAtributos().size());
                Operando base = ctx.nuevoTemporal();
                ctx.emitir("=", ctx.heap(), null, base);
                ctx.emitir("+", ctx.heap(), ctx.literal(String.valueOf(cantidad)), ctx.heap());
                ctx.emitir("=", base, null, direccion);
            }
            return null;
        }
        ResultadoC3D valor = inicializador.generar(ctx);
        if (valor == null || valor.getLugar() == null) {
            return null;
        }
        ctx.emitir("=", valor.getLugar(), null, direccion);
        return null;
    }
}
