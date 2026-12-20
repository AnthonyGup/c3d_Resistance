package cunoc.compi2.c3d_resistance.ast.expresion;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.semantico.CategoriaSimbolo;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.FirmaFuncion;
import cunoc.compi2.c3d_resistance.semantico.InfoClase;
import cunoc.compi2.c3d_resistance.semantico.Simbolo;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;
import cunoc.compi2.c3d_resistance.semantico.helpers.CompatibilidadTipos;
import java.util.ArrayList;
import java.util.List;

public class Acceso extends Nodo {

    private final String nombre;
    private final List<SufijoAcceso> sufijos;

    public Acceso(String nombre, List<SufijoAcceso> sufijos, int linea, int columna) {
        super(linea, columna);
        this.nombre = nombre;
        this.sufijos = List.copyOf(sufijos);
    }

    public String getNombre() {
        return nombre;
    }

    public List<SufijoAcceso> getSufijos() {
        return sufijos;
    }

    public boolean esInvocacion() {
        for (SufijoAcceso sufijo : sufijos) {
            if (sufijo.getTipo() == SufijoAcceso.TipoSufijo.LLAMADA) {
                return true;
            }
        }
        return false;
    }

    public boolean esLValue() {
        if (esInvocacion()) {
            return false;
        }
        if (nombre.equals("this") || nombre.equals("super")) {
            return !sufijos.isEmpty();
        }
        return true;
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        TipoSemantico actual = null;
        boolean llamadaLibre = false;
        if (nombre.equals("this")) {
            actual = resolverThis(ctx);
            if (actual == null) {
                return null;
            }
        } else if (nombre.equals("super")) {
            actual = resolverSuper(ctx);
            if (actual == null) {
                return null;
            }
        } else {
            Simbolo simbolo = ctx.getTablaSimbolos().resolver(nombre);
            if (simbolo != null) {
                if (esCategoriaVariable(simbolo.getCategoria())) {
                    actual = new TipoSemantico(simbolo.getTipo(), simbolo.getNombreTipo(), simbolo.getDimensiones());
                } else if (esCategoriaInvocable(simbolo.getCategoria()) && esBaseLlamada()) {
                    llamadaLibre = true;
                } else if (esCategoriaInvocable(simbolo.getCategoria())) {
                    ctx.reportar("La funcion '" + nombre + "' debe ser invocada", getLinea(), getColumna());
                    return null;
                } else {
                    ctx.reportar("El nombre '" + nombre + "' no es una variable", getLinea(), getColumna());
                    return null;
                }
            } else if (esBaseLlamada()) {
                llamadaLibre = true;
            } else if (ctx.getClaseActual() != null) {
                TipoSemantico implicito = resolverCampoImplicito(ctx, nombre);
                if (implicito != null) {
                    actual = implicito;
                } else if (esBaseLlamada()) {
                    llamadaLibre = true;
                } else {
                    ctx.reportar("La variable '" + nombre + "' no ha sido declarada", getLinea(), getColumna());
                    return null;
                }
            } else {
                ctx.reportar("La variable '" + nombre + "' no ha sido declarada", getLinea(), getColumna());
                return null;
            }
        }
        int indiceSufijo = 0;
        if (llamadaLibre) {
            SufijoAcceso llamada = sufijos.get(0);
            List<TipoSemantico> tiposArgumentos = analizarArgumentos(llamada.getArgumentos(), ctx);
            List<FirmaFuncion> candidatos = candidatosLlamadaLibre(ctx, nombre);
            FirmaFuncion firma = resolverLlamada(candidatos, tiposArgumentos, ctx, "la funcion '" + nombre + "'");
            actual = firma == null ? null : firma.getRetorno();
            indiceSufijo = 1;
        }
        while (indiceSufijo < sufijos.size()) {
            SufijoAcceso sufijo = sufijos.get(indiceSufijo);
            if (sufijo.getTipo() == SufijoAcceso.TipoSufijo.INDICE) {
                actual = analizarIndice(actual, sufijo, ctx);
                indiceSufijo = indiceSufijo + 1;
                continue;
            }
            if (sufijo.getTipo() == SufijoAcceso.TipoSufijo.LLAMADA) {
                if (nombre.equals("this")) {
                    analizarArgumentos(sufijo.getArgumentos(), ctx);
                    ctx.reportar("No se puede invocar 'this' como constructor", getLinea(), getColumna());
                    actual = null;
                    indiceSufijo = indiceSufijo + 1;
                    continue;
                }
                if (nombre.equals("super") && indiceSufijo == 0) {
                    List<TipoSemantico> tiposArgumentos = analizarArgumentos(sufijo.getArgumentos(), ctx);
                    actual = analizarSuperConstructor(actual, tiposArgumentos, ctx);
                    indiceSufijo = indiceSufijo + 1;
                    continue;
                }
                analizarArgumentos(sufijo.getArgumentos(), ctx);
                ctx.reportar("La expresion no es invocable", getLinea(), getColumna());
                actual = null;
                indiceSufijo = indiceSufijo + 1;
                continue;
            }
            boolean siguienteEsLlamada = indiceSufijo + 1 < sufijos.size();
            if (siguienteEsLlamada) {
                siguienteEsLlamada = sufijos.get(indiceSufijo + 1).getTipo() == SufijoAcceso.TipoSufijo.LLAMADA;
            }
            if (siguienteEsLlamada) {
                SufijoAcceso llamada = sufijos.get(indiceSufijo + 1);
                List<TipoSemantico> tiposArgumentos = analizarArgumentos(llamada.getArgumentos(), ctx);
                actual = analizarMetodo(actual, sufijo.getNombreCampo(), tiposArgumentos, ctx);
                indiceSufijo = indiceSufijo + 2;
                continue;
            }
            actual = analizarCampo(actual, sufijo.getNombreCampo(), ctx);
            indiceSufijo = indiceSufijo + 1;
        }
        return actual;
    }

    private TipoSemantico resolverThis(ContextoSemantico ctx) {
        if (ctx.getClaseActual() == null) {
            ctx.reportar("No se puede usar 'this' fuera de una clase", getLinea(), getColumna());
            return null;
        }
        return TipoSemantico.struct(ctx.getClaseActual());
    }

    private TipoSemantico resolverSuper(ContextoSemantico ctx) {
        if (ctx.getClaseActual() == null) {
            ctx.reportar("No se puede usar 'super' fuera de una clase", getLinea(), getColumna());
            return null;
        }
        InfoClase clase = ctx.getTablaTipos().buscarClase(ctx.getClaseActual());
        if (clase == null) {
            ctx.reportar("La clase actual '" + ctx.getClaseActual() + "' no esta registrada", getLinea(), getColumna());
            return null;
        }
        if (clase.getSuperclase() == null) {
            ctx.reportar("La clase actual no tiene superclase", getLinea(), getColumna());
            return null;
        }
        return TipoSemantico.struct(clase.getSuperclase());
    }

    private TipoSemantico analizarIndice(TipoSemantico actual, SufijoAcceso sufijo, ContextoSemantico ctx) {
        TipoSemantico tipoIndice = sufijo.getIndice().analizar(ctx);
        if (tipoIndice != null && !CompatibilidadTipos.esNumerico(tipoIndice)) {
            ctx.reportar("El indice debe ser numerico", getLinea(), getColumna());
        }
        if (actual == null) {
            return null;
        }
        if (!actual.esArreglo()) {
            ctx.reportar("No se puede indexar un valor que no es arreglo", getLinea(), getColumna());
            return null;
        }
        return new TipoSemantico(actual.getTipo(), actual.getNombreTipo(), actual.getDimensiones() - 1);
    }

    private TipoSemantico analizarCampo(TipoSemantico actual, String nombreCampo, ContextoSemantico ctx) {
        if (actual == null) {
            return null;
        }
        if (actual.esArreglo()) {
            ctx.reportar("No se puede acceder a un campo sobre un arreglo sin indexarlo", getLinea(), getColumna());
            return null;
        }
        if (actual.getTipo() != Tipo.STRUCT) {
            ctx.reportar("El valor no tiene campos", getLinea(), getColumna());
            return null;
        }
        TipoSemantico campo = ctx.getTablaTipos().buscarCampo(actual, nombreCampo);
        if (campo == null) {
            ctx.reportar("No existe el campo '" + nombreCampo + "'", getLinea(), getColumna());
            return null;
        }
        return campo;
    }

    private TipoSemantico analizarMetodo(TipoSemantico actual, String nombreMetodo, List<TipoSemantico> tiposArgumentos, ContextoSemantico ctx) {
        if (actual == null) {
            return null;
        }
        if (actual.esArreglo()) {
            ctx.reportar("No se puede llamar un metodo sobre un arreglo sin indexarlo", getLinea(), getColumna());
            return null;
        }
        if (actual.getTipo() != Tipo.STRUCT) {
            ctx.reportar("El valor no tiene metodos", getLinea(), getColumna());
            return null;
        }
        if (actual.getNombreTipo() == null) {
            ctx.reportar("No se puede resolver el tipo del objeto", getLinea(), getColumna());
            return null;
        }
        List<FirmaFuncion> candidatos = ctx.getTablaTipos().buscarMetodos(actual.getNombreTipo(), nombreMetodo);
        FirmaFuncion firma = resolverLlamada(candidatos, tiposArgumentos, ctx, "el metodo '" + nombreMetodo + "'");
        if (firma == null) {
            return null;
        }
        return firma.getRetorno();
    }

    private TipoSemantico analizarSuperConstructor(TipoSemantico actual, List<TipoSemantico> tiposArgumentos, ContextoSemantico ctx) {
        if (actual == null || actual.getNombreTipo() == null) {
            return null;
        }
        if (!ctx.estaEnConstructor()) {
            ctx.reportar("La llamada a 'super(...)' solo puede usarse dentro de un constructor", getLinea(), getColumna());
            return null;
        }
        if (ctx.yaLlamoSuperConstructor()) {
            ctx.reportar("La llamada a 'super(...)' debe ser la primera sentencia del constructor", getLinea(), getColumna());
            return null;
        }
        List<FirmaFuncion> candidatos = ctx.getTablaTipos().buscarConstructores(actual.getNombreTipo());
        FirmaFuncion firma = resolverLlamada(candidatos, tiposArgumentos, ctx, "el constructor de '" + actual.getNombreTipo() + "'");
        if (firma == null) {
            return null;
        }
        ctx.marcarSuperConstructor();
        return TipoSemantico.de(Tipo.VOID);
    }

    private TipoSemantico resolverCampoImplicito(ContextoSemantico ctx, String nombreCampo) {
        TipoSemantico tipoThis = resolverThis(ctx);
        if (tipoThis == null) {
            return null;
        }
        return ctx.getTablaTipos().buscarCampo(tipoThis, nombreCampo);
    }

    private List<TipoSemantico> analizarArgumentos(List<Nodo> argumentos, ContextoSemantico ctx) {
        List<TipoSemantico> tipos = new ArrayList<>();
        for (Nodo argumento : argumentos) {
            tipos.add(argumento.analizar(ctx));
        }
        return tipos;
    }

    private List<FirmaFuncion> candidatosLlamadaLibre(ContextoSemantico ctx, String nombre) {
        if (ctx.getClaseActual() != null) {
            List<FirmaFuncion> metodos = ctx.getTablaTipos().buscarMetodos(ctx.getClaseActual(), nombre);
            if (!metodos.isEmpty()) {
                return metodos;
            }
        }
        return ctx.getTablaTipos().buscarFunciones(nombre);
    }

    private FirmaFuncion resolverLlamada(List<FirmaFuncion> candidatos, List<TipoSemantico> tiposArgumentos, ContextoSemantico ctx, String descripcion) {
        if (contieneNulos(tiposArgumentos)) {
            return null;
        }
        if (candidatos.isEmpty()) {
            ctx.reportar("No existe " + descripcion, getLinea(), getColumna());
            return null;
        }
        List<FirmaFuncion> exactas = new ArrayList<>();
        for (FirmaFuncion firma : candidatos) {
            if (firma.coincidenciaExacta(tiposArgumentos)) {
                exactas.add(firma);
            }
        }
        if (exactas.size() == 1) {
            return exactas.get(0);
        }
        if (exactas.size() > 1) {
            ctx.reportar("Llamada ambigua a " + descripcion, getLinea(), getColumna());
            return null;
        }
        List<FirmaFuncion> compatibles = new ArrayList<>();
        for (FirmaFuncion firma : candidatos) {
            if (firma.compatible(tiposArgumentos, ctx.getTablaTipos())) {
                compatibles.add(firma);
            }
        }
        if (compatibles.size() == 1) {
            return compatibles.get(0);
        }
        if (compatibles.size() > 1) {
            ctx.reportar("Llamada ambigua a " + descripcion, getLinea(), getColumna());
            return null;
        }
        ctx.reportar("No existe " + descripcion + " compatible con los argumentos", getLinea(), getColumna());
        return null;
    }

    private boolean contieneNulos(List<TipoSemantico> tipos) {
        for (TipoSemantico tipo : tipos) {
            if (tipo == null) {
                return true;
            }
        }
        return false;
    }

    private boolean esBaseLlamada() {
        if (sufijos.isEmpty()) {
            return false;
        }
        return sufijos.get(0).getTipo() == SufijoAcceso.TipoSufijo.LLAMADA;
    }

    private boolean esCategoriaVariable(CategoriaSimbolo categoria) {
        return categoria == CategoriaSimbolo.VARIABLE || categoria == CategoriaSimbolo.PARAMETRO || categoria == CategoriaSimbolo.ATRIBUTO;
    }

    private boolean esCategoriaInvocable(CategoriaSimbolo categoria) {
        return categoria == CategoriaSimbolo.FUNCION || categoria == CategoriaSimbolo.METODO || categoria == CategoriaSimbolo.CONSTRUCTOR;
    }
}
