package cunoc.compi2.c3d_resistance.ast.sentencia;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.ast.expresion.ArregloLiteral;
import cunoc.compi2.c3d_resistance.ast.expresion.Literal;
import cunoc.compi2.c3d_resistance.ast.expresion.NuevoArreglo;
import cunoc.compi2.c3d_resistance.c3d.ContextoC3D;
import cunoc.compi2.c3d_resistance.c3d.Operando;
import cunoc.compi2.c3d_resistance.c3d.ResultadoC3D;
import cunoc.compi2.c3d_resistance.semantico.CategoriaSimbolo;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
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
        if (inicializador instanceof Leer lectura) {
            lectura.esperar(tipoVariable);
        }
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
            Operando valor = valorPorDefecto(ctx);
            if (valor != null) {
                ctx.emitir("=", valor, null, direccion);
            }
            return null;
        }
        ResultadoC3D valor = dimensiones.size() > 1 && inicializador instanceof ArregloLiteral literal
                ? literal.generarPlano(ctx, dimensiones.size())
                : inicializador.generar(ctx);
        if (valor == null || valor.getLugar() == null) {
            return null;
        }
        ctx.emitir("=", valor.getLugar(), null, direccion);
        return null;
    }

    private Operando valorPorDefecto(ContextoC3D ctx) {
        boolean esEstructura = tipo == Tipo.STRUCT && ctx.getCamposEstructura(nombreTipo) != null;
        if (dimensiones.isEmpty()) {
            return esEstructura ? reservarEstructura(ctx, nombreTipo) : null;
        }
        int total = 1;
        for (Nodo dimension : dimensiones) {
            total *= dimension instanceof Literal literal ? Integer.parseInt(literal.getValor()) : -1;
        }
        // Zetariano declara "int[] x;" con tamano 0: todavia no hay arreglo que reservar.
        if (total == 0) {
            return null;
        }
        ResultadoC3D arreglo = new NuevoArreglo(tipo, nombreTipo, dimensiones, getLinea(), getColumna()).generar(ctx);
        if (arreglo == null) {
            return null;
        }
        if (esEstructura) {
            for (int i = 0; i < total; i++) {
                Operando elemento = reservarEstructura(ctx, nombreTipo);
                ctx.emitir("[]=", elemento, ctx.literal(String.valueOf(i)), arreglo.getLugar());
            }
        }
        return arreglo.getLugar();
    }

    public static Operando reservarEstructura(ContextoC3D ctx, String nombreTipo) {
        List<Nodo> campos = ctx.getCamposEstructura(nombreTipo);
        Operando base = ctx.nuevoTemporal();
        ctx.emitir("=", ctx.heap(), null, base);
        ctx.emitir("+", ctx.heap(), ctx.literal(String.valueOf(Math.max(1, campos.size()))), ctx.heap());
        for (int i = 0; i < campos.size(); i++) {
            Operando valor = ((DeclaracionVariable) campos.get(i)).valorPorDefecto(ctx);
            if (valor != null) {
                ctx.emitir("[]=", valor, ctx.literal(String.valueOf(i)), base);
            }
        }
        return base;
    }
}
