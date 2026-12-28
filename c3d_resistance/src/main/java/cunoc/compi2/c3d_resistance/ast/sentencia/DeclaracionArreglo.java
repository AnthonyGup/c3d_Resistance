package cunoc.compi2.c3d_resistance.ast.sentencia;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.c3d.ContextoC3D;
import cunoc.compi2.c3d_resistance.c3d.Operando;
import cunoc.compi2.c3d_resistance.c3d.ResultadoC3D;
import cunoc.compi2.c3d_resistance.semantico.CategoriaSimbolo;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.Simbolo;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;
import cunoc.compi2.c3d_resistance.semantico.helpers.CompatibilidadTipos;
import java.util.List;

public class DeclaracionArreglo extends Nodo {

    private final String nombre;
    private final int tamano;
    private final Tipo tipoElemento;
    private final String nombreTipo;
    private final List<Nodo> inicializadores;

    public DeclaracionArreglo(String nombre, int tamano, Tipo tipoElemento, String nombreTipo, List<Nodo> inicializadores, int linea, int columna) {
        super(linea, columna);
        this.nombre = nombre;
        this.tamano = tamano;
        this.tipoElemento = tipoElemento;
        this.nombreTipo = nombreTipo;
        this.inicializadores = List.copyOf(inicializadores);
    }

    public String getNombre() {
        return nombre;
    }

    public int getTamano() {
        return tamano;
    }

    public Tipo getTipoElemento() {
        return tipoElemento;
    }

    public String getNombreTipo() {
        return nombreTipo;
    }

    public List<Nodo> getInicializadores() {
        return inicializadores;
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        boolean tipoValido = true;
        if (tipoElemento == Tipo.STRUCT) {
            if (nombreTipo == null) {
                ctx.reportar("El tipo del arreglo '" + nombre + "' no es valido", getLinea(), getColumna());
                tipoValido = false;
            } else if (!ctx.getTablaTipos().existeTipo(nombreTipo)) {
                ctx.reportar("El tipo '" + nombreTipo + "' no existe", getLinea(), getColumna());
                tipoValido = false;
            }
        }
        if (tamano <= 0) {
            ctx.reportar("El tamano del arreglo '" + nombre + "' debe ser mayor que cero", getLinea(), getColumna());
            tipoValido = false;
        }
        if (inicializadores.size() > tamano) {
            ctx.reportar("El arreglo '" + nombre + "' tiene mas inicializadores que su tamano", getLinea(), getColumna());
        }
        TipoSemantico tipoElementoSemantico = new TipoSemantico(tipoElemento, nombreTipo, 0);
        int indice = 0;
        for (Nodo inicializador : inicializadores) {
            TipoSemantico tipoInicializador = inicializador.analizar(ctx);
            if (tipoInicializador != null && tipoValido) {
                if (!CompatibilidadTipos.esAsignable(tipoElementoSemantico, tipoInicializador, ctx.getTablaTipos())) {
                    ctx.reportar("El inicializador " + (indice + 1) + " no es compatible con el tipo del arreglo", getLinea(), getColumna());
                }
            }
            indice = indice + 1;
        }
        if (!tipoValido) {
            return TipoSemantico.de(Tipo.VOID);
        }
        Simbolo simbolo = new Simbolo(nombre, tipoElemento, nombreTipo, CategoriaSimbolo.VARIABLE, 1, tamano, getLinea(), getColumna());
        if (!ctx.getTablaSimbolos().declarar(simbolo)) {
            ctx.reportar("La variable '" + nombre + "' ya esta declarada en este ambito", getLinea(), getColumna());
        }
        return TipoSemantico.de(Tipo.VOID);
    }

    @Override
    public ResultadoC3D generar(ContextoC3D ctx) {
        Operando direccion = ctx.declararVariable(nombre, new TipoSemantico(tipoElemento, nombreTipo, 1));
        Operando base = ctx.nuevoTemporal();
        Operando heap = ctx.heap();
        ctx.emitir("=", heap, null, base);
        ctx.emitir("=", base, null, direccion);
        ctx.emitir("+", heap, ctx.literal(String.valueOf(tamano)), heap);
        for (int i = 0; i < inicializadores.size(); i++) {
            Nodo inicializador = inicializadores.get(i);
            ResultadoC3D valor = inicializador.generar(ctx);
            if (valor == null || valor.getLugar() == null) {
                continue;
            }
            ctx.emitir("[]=", valor.getLugar(), ctx.literal(String.valueOf(i)), base);
        }
        if (tipoElemento == Tipo.STRUCT && ctx.getCamposEstructura(nombreTipo) != null) {
            for (int i = inicializadores.size(); i < tamano; i++) {
                Operando elemento = DeclaracionVariable.reservarEstructura(ctx, nombreTipo);
                ctx.emitir("[]=", elemento, ctx.literal(String.valueOf(i)), base);
            }
        }
        return null;
    }
}
