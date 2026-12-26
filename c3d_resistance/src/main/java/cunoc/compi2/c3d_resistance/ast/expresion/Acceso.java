package cunoc.compi2.c3d_resistance.ast.expresion;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.c3d.ContextoC3D;
import cunoc.compi2.c3d_resistance.c3d.Operando;
import cunoc.compi2.c3d_resistance.c3d.ResultadoC3D;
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

    public boolean esIndiceSimple() {
        if (nombre.equals("this") || nombre.equals("super")) {
            return false;
        }
        if (sufijos.size() != 1) {
            return false;
        }
        return sufijos.get(0).getTipo() == SufijoAcceso.TipoSufijo.INDICE;
    }

    public Nodo getIndiceSimple() {
        if (!esIndiceSimple()) {
            return null;
        }
        return sufijos.get(0).getIndice();
    }

    public boolean esIndiceEncadenado() {
        if (sufijos.isEmpty()) {
            return false;
        }
        for (SufijoAcceso sufijo : sufijos) {
            if (sufijo.getTipo() != SufijoAcceso.TipoSufijo.INDICE) {
                return false;
            }
        }
        return true;
    }

    public List<Nodo> getIndices() {
        List<Nodo> indices = new ArrayList<>();
        for (SufijoAcceso sufijo : sufijos) {
            if (sufijo.getTipo() == SufijoAcceso.TipoSufijo.INDICE) {
                indices.add(sufijo.getIndice());
            }
        }
        return indices;
    }

    public Nodo getUltimoIndice() {
        if (sufijos.isEmpty()) {
            return null;
        }
        SufijoAcceso ultimo = sufijos.get(sufijos.size() - 1);
        if (ultimo.getTipo() != SufijoAcceso.TipoSufijo.INDICE) {
            return null;
        }
        return ultimo.getIndice();
    }

    @Override
    public ResultadoC3D generar(ContextoC3D ctx) {
        if (sufijos.isEmpty()) {
            if (nombre.equals("this")) {
                return new ResultadoC3D(ctx.direccionVariable("this"), ctx.tipoVariable("this"));
            }
            if (nombre.equals("super")) {
                return null;
            }
            Operando direccion = ctx.direccionVariable(nombre);
            return new ResultadoC3D(direccion, ctx.tipoVariable(nombre));
        }
        if (esSuperConstructor()) {
            return generarSuperConstructor(ctx);
        }
        if (esIndiceSimple()) {
            return generarIndiceSimple(ctx);
        }
        if (esIndiceEncadenado()) {
            return generarIndiceEncadenado(ctx);
        }
        if (esLlamadaSimple()) {
            return generarLlamadaSimple(ctx);
        }
        if (esLlamadaMetodoSimple()) {
            return generarLlamadaMetodoSimple(ctx);
        }
        if (esCampoSimple()) {
            return generarCampoSimple(ctx);
        }
        return null;
    }

    private ResultadoC3D generarIndiceSimple(ContextoC3D ctx) {
        ResultadoC3D base = new ResultadoC3D(ctx.direccionVariable(nombre), ctx.tipoVariable(nombre));
        ResultadoC3D indice = getIndiceSimple().generar(ctx);
        if (indice == null || indice.getLugar() == null) {
            return null;
        }
        Operando direccionBase = ctx.nuevoTemporal();
        ctx.emitir("=", base.getLugar(), null, direccionBase);
        Operando temporal = ctx.nuevoTemporal();
        ctx.emitir("=[]", direccionBase, indice.getLugar(), temporal);
        TipoSemantico tipoBase = base.getTipo();
        TipoSemantico tipoElemento = null;
        if (tipoBase != null) {
            tipoElemento = new TipoSemantico(tipoBase.getTipo(), tipoBase.getNombreTipo(), Math.max(0, tipoBase.getDimensiones() - 1));
        }
        return new ResultadoC3D(temporal, tipoElemento);
    }

    private ResultadoC3D generarIndiceEncadenado(ContextoC3D ctx) {
        List<Nodo> indices = getIndices();
        Operando direccionBase = ctx.direccionVariable(nombre);
        ResultadoC3D base = new ResultadoC3D(direccionBase, ctx.tipoVariable(nombre));
        Operando actual = base.getLugar();
        for (int i = 0; i < indices.size() - 1; i++) {
            ResultadoC3D indice = indices.get(i).generar(ctx);
            if (indice == null || indice.getLugar() == null) {
                return null;
            }
            Operando temporal = ctx.nuevoTemporal();
            ctx.emitir("=[]", actual, indice.getLugar(), temporal);
            actual = temporal;
        }
        ResultadoC3D indiceUltimo = indices.get(indices.size() - 1).generar(ctx);
        if (indiceUltimo == null || indiceUltimo.getLugar() == null) {
            return null;
        }
        Operando temporal = ctx.nuevoTemporal();
        ctx.emitir("=[]", actual, indiceUltimo.getLugar(), temporal);
        return new ResultadoC3D(temporal, null);
    }

    public ResultadoC3D generarDireccionBaseEncadenado(ContextoC3D ctx) {
        List<Nodo> indices = getIndices();
        Operando direccionBase = ctx.direccionVariable(nombre);
        Operando actual = direccionBase;
        for (int i = 0; i < indices.size() - 1; i++) {
            ResultadoC3D indice = indices.get(i).generar(ctx);
            if (indice == null || indice.getLugar() == null) {
                return null;
            }
            Operando temporal = ctx.nuevoTemporal();
            ctx.emitir("=[]", actual, indice.getLugar(), temporal);
            actual = temporal;
        }
        return new ResultadoC3D(actual, null);
    }

    private boolean esLlamadaSimple() {
        if (nombre.equals("this") || nombre.equals("super")) {
            return false;
        }
        if (sufijos.size() != 1) {
            return false;
        }
        return sufijos.get(0).getTipo() == SufijoAcceso.TipoSufijo.LLAMADA;
    }

    private boolean esSuperConstructor() {
        if (!nombre.equals("super")) {
            return false;
        }
        if (sufijos.size() != 1) {
            return false;
        }
        return sufijos.get(0).getTipo() == SufijoAcceso.TipoSufijo.LLAMADA;
    }

    private boolean esLlamadaMetodoSimple() {
        if (sufijos.size() != 2) {
            return false;
        }
        if (sufijos.get(0).getTipo() != SufijoAcceso.TipoSufijo.CAMPO) {
            return false;
        }
        return sufijos.get(1).getTipo() == SufijoAcceso.TipoSufijo.LLAMADA;
    }

    public boolean esCampoSimple() {
        if (sufijos.size() != 1) {
            return false;
        }
        return sufijos.get(0).getTipo() == SufijoAcceso.TipoSufijo.CAMPO;
    }

    private ResultadoC3D generarLlamadaSimple(ContextoC3D ctx) {
        List<Nodo> argumentos = sufijos.get(0).getArgumentos();
        for (Nodo argumento : argumentos) {
            ResultadoC3D valor = argumento.generar(ctx);
            if (valor != null && valor.getLugar() != null) {
                ctx.emitir("param", valor.getLugar(), null, null);
            }
        }
        Operando destino = ctx.nuevoTemporal();
        String etiqueta = nombre;
        if (ctx.getClaseActual() != null && !ctx.esFuncionGlobal(nombre)) {
            etiqueta = ctx.getClaseActual() + "_" + nombre;
        }
        ctx.emitir("call", ctx.etiqueta(etiqueta), ctx.literal(String.valueOf(argumentos.size())), destino);
        return new ResultadoC3D(destino, null);
    }

    private ResultadoC3D generarLlamadaMetodoSimple(ContextoC3D ctx) {
        String metodo = sufijos.get(0).getNombreCampo();
        Operando receptor = null;
        if (!nombre.equals("super")) {
            if (nombre.equals("this")) {
                receptor = ctx.direccionVariable("this");
            } else {
                Operando direccion = ctx.direccionVariable(nombre);
                if (direccion != null) {
                    receptor = direccion;
                } else {
                    receptor = ctx.variable(nombre);
                }
            }
            ctx.emitir("param", receptor, null, null);
        }
        List<Nodo> argumentos = sufijos.get(1).getArgumentos();
        for (Nodo argumento : argumentos) {
            ResultadoC3D valor = argumento.generar(ctx);
            if (valor != null && valor.getLugar() != null) {
                ctx.emitir("param", valor.getLugar(), null, null);
            }
        }
        int total = argumentos.size();
        if (!nombre.equals("super")) {
            total = total + 1;
        }
        String etiqueta = metodo;
        if (nombre.equals("super")) {
            String superclase = ctx.getSuperclaseActual();
            if (superclase != null) {
                etiqueta = superclase + "_" + metodo;
            }
        } else {
            String clase = null;
            if (nombre.equals("this")) {
                clase = ctx.getClaseActual();
            } else {
                TipoSemantico tipo = ctx.tipoVariable(nombre);
                if (tipo != null && tipo.getNombreTipo() != null) {
                    clase = tipo.getNombreTipo();
                }
            }
            if (clase != null) {
                etiqueta = clase + "_" + metodo;
            }
        }
        Operando destino = ctx.nuevoTemporal();
        ctx.emitir("call", ctx.etiqueta(etiqueta), ctx.literal(String.valueOf(total)), destino);
        return new ResultadoC3D(destino, null);
    }

    private ResultadoC3D generarSuperConstructor(ContextoC3D ctx) {
        ctx.emitir("param", ctx.direccionVariable("this"), null, null);
        List<Nodo> argumentos = sufijos.get(0).getArgumentos();
        for (Nodo argumento : argumentos) {
            ResultadoC3D valor = argumento.generar(ctx);
            if (valor != null && valor.getLugar() != null) {
                ctx.emitir("param", valor.getLugar(), null, null);
            }
        }
        int total = argumentos.size() + 1;
        String etiqueta = "super_ctor";
        String superclase = ctx.getSuperclaseActual();
        if (superclase != null) {
            etiqueta = superclase + "_ctor";
        }
        ctx.emitir("call", ctx.etiqueta(etiqueta), ctx.literal(String.valueOf(total)), null);
        return null;
    }

    private ResultadoC3D generarCampoSimple(ContextoC3D ctx) {
        Operando base = null;
        if (nombre.equals("this")) {
            base = ctx.direccionVariable("this");
        } else {
            Operando direccion = ctx.direccionVariable(nombre);
            if (direccion != null) {
                base = direccion;
            } else {
                base = ctx.variable(nombre);
            }
        }
        Operando temporal = ctx.nuevoTemporal();
        ctx.emitir("get", base, ctx.literal(sufijos.get(0).getNombreCampo()), temporal);
        return new ResultadoC3D(temporal, null);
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
        Nodo indiceNodo = sufijo.getIndice();
        TipoSemantico tipoIndice = indiceNodo.analizar(ctx);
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
        if (indiceNodo instanceof Literal) {
            Literal lit = (Literal) indiceNodo;
            if (lit.getTipo() == Tipo.NUMERUS) {
                try {
                    int valor = Integer.parseInt(lit.getValor());
                    Simbolo simbolo = ctx.getTablaSimbolos().resolver(nombre);
                    if (simbolo != null && simbolo.getTamanoArreglo() > 0 && (valor < 0 || valor >= simbolo.getTamanoArreglo())) {
                        ctx.reportar("Indice fuera de rango: " + valor + " en arreglo de tamano " + simbolo.getTamanoArreglo(), getLinea(), getColumna());
                    }
                } catch (NumberFormatException e) {
                }
            }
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
