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
            if (ctx.getClaseActual() != null && !ctx.tieneVariable(nombre)) {
                TipoSemantico tipoCampo = ctx.getTablaTipos().buscarCampo(
                        new TipoSemantico(Tipo.STRUCT, ctx.getClaseActual(), 0),
                        nombre);
                if (tipoCampo != null) {
                    Operando temporal = ctx.nuevoTemporal();
                    ctx.emitir("get", ctx.direccionVariable("this"),
                            ctx.literal(ctx.etiquetaCampo("this", nombre)), temporal);
                    return new ResultadoC3D(temporal, tipoCampo);
                }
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
        if (esCampoIndice()) {
            return generarCampoIndice(ctx);
        }
        if (esCampoEncadenado()) {
            return generarCampoEncadenado(ctx);
        }
        if (esCampoSimple()) {
            return generarCampoSimple(ctx);
        }
        return null;
    }

    private ResultadoC3D generarIndiceSimple(ContextoC3D ctx) {
        Operando baseHeap;
        TipoSemantico tipoBase;
        if (ctx.getClaseActual() != null && !ctx.tieneVariable(nombre)) {
            tipoBase = ctx.getTablaTipos().buscarCampo(
                    new TipoSemantico(Tipo.STRUCT, ctx.getClaseActual(), 0), nombre);
            if (tipoBase != null) {
                baseHeap = ctx.nuevoTemporal();
                ctx.emitir("get", ctx.direccionVariable("this"),
                        ctx.literal(ctx.etiquetaCampo("this", nombre)), baseHeap);
            } else {
                baseHeap = ctx.direccionVariable(nombre);
                tipoBase = ctx.tipoVariable(nombre);
            }
        } else {
            baseHeap = ctx.direccionVariable(nombre);
            tipoBase = ctx.tipoVariable(nombre);
        }
        ResultadoC3D base = new ResultadoC3D(baseHeap, tipoBase);
        ResultadoC3D indice = getIndiceSimple().generar(ctx);
        if (indice == null || indice.getLugar() == null) {
            return null;
        }
        int dimensiones = base.getTipo() == null ? 1 : base.getTipo().getDimensiones();
        Operando direccionDato;
        if (dimensiones > 1) {
            return generarIndiceEncadenado(ctx);
        }
        Operando desplazamiento = indice.getLugar();
        if (tipoBase != null && tipoBase.getTipo() == Tipo.STRUCT) {
            int tamanoElemento = 1;
            if (tipoBase.getNombreTipo() != null) {
                var info = ctx.getTablaTipos().buscarClase(tipoBase.getNombreTipo());
                if (info != null) {
                    tamanoElemento = Math.max(1, info.getAtributos().size());
                }
            }
            Operando producto = ctx.nuevoTemporal();
            ctx.emitir("*", indice.getLugar(), ctx.literal(String.valueOf(tamanoElemento)), producto);
            desplazamiento = producto;
        }
        direccionDato = ctx.nuevoTemporal();
        ctx.emitir("+", base.getLugar(), desplazamiento, direccionDato);
        Operando temporal = ctx.nuevoTemporal();
        ctx.emitir("=[]", direccionDato, ctx.literal("0"), temporal);
        TipoSemantico tipoBaseResultado = base.getTipo();
        TipoSemantico tipoElemento = null;
        if (tipoBaseResultado != null) {
            tipoElemento = new TipoSemantico(tipoBaseResultado.getTipo(), tipoBaseResultado.getNombreTipo(), Math.max(0, tipoBaseResultado.getDimensiones() - 1));
        }
        return new ResultadoC3D(temporal, tipoElemento);
    }

    private ResultadoC3D generarIndiceEncadenado(ContextoC3D ctx) {
        List<Nodo> indices = getIndices();
        Operando direccionBase = ctx.direccionVariable(nombre);
        ResultadoC3D base = new ResultadoC3D(direccionBase, ctx.tipoVariable(nombre));
        int dimensiones = base.getTipo() == null ? indices.size() : base.getTipo().getDimensiones();
        Operando desplazamientoTotal = ctx.nuevoTemporal();
        ctx.emitir("=", ctx.literal("0"), null, desplazamientoTotal);
        for (int i = 0; i < indices.size(); i++) {
            ResultadoC3D indice = indices.get(i).generar(ctx);
            if (indice == null || indice.getLugar() == null) {
                return null;
            }
            Operando posicionStride = ctx.nuevoTemporal();
            ctx.emitir("-", direccionBase, ctx.literal(String.valueOf(dimensiones)), posicionStride);
            Operando posicionDim = ctx.nuevoTemporal();
            ctx.emitir("+", posicionStride, ctx.literal(String.valueOf(i)), posicionDim);
            Operando stride = ctx.nuevoTemporal();
            ctx.emitir("=[]", posicionDim, ctx.literal("0"), stride);
            Operando desplazamiento = ctx.nuevoTemporal();
            ctx.emitir("*", indice.getLugar(), stride, desplazamiento);
            Operando siguienteDesplazamiento = ctx.nuevoTemporal();
            ctx.emitir("+", desplazamientoTotal, desplazamiento, siguienteDesplazamiento);
            desplazamientoTotal = siguienteDesplazamiento;
        }
        Operando direccionDato = ctx.nuevoTemporal();
        ctx.emitir("+", direccionBase, desplazamientoTotal, direccionDato);
        Operando temporal = ctx.nuevoTemporal();
        ctx.emitir("=[]", direccionDato, ctx.literal("0"), temporal);
        TipoSemantico tipoElemento = null;
        if (base.getTipo() != null) {
            tipoElemento = new TipoSemantico(base.getTipo().getTipo(), base.getTipo().getNombreTipo(),
                    Math.max(0, dimensiones - indices.size()));
        }
        return new ResultadoC3D(temporal, tipoElemento);
    }

    public ResultadoC3D generarDireccionBaseEncadenado(ContextoC3D ctx) {
        List<Nodo> indices = getIndices();
        Operando direccionBase = ctx.direccionVariable(nombre);
        TipoSemantico tipoBase = ctx.tipoVariable(nombre);
        int dimensiones = tipoBase == null ? indices.size() : tipoBase.getDimensiones();
        Operando desplazamientoTotal = ctx.nuevoTemporal();
        ctx.emitir("=", ctx.literal("0"), null, desplazamientoTotal);
        for (int i = 0; i < indices.size(); i++) {
            ResultadoC3D indice = indices.get(i).generar(ctx);
            if (indice == null || indice.getLugar() == null) {
                return null;
            }
            Operando posicionStride = ctx.nuevoTemporal();
            ctx.emitir("-", direccionBase, ctx.literal(String.valueOf(dimensiones)), posicionStride);
            Operando posicionDim = ctx.nuevoTemporal();
            ctx.emitir("+", posicionStride, ctx.literal(String.valueOf(i)), posicionDim);
            Operando stride = ctx.nuevoTemporal();
            ctx.emitir("=[]", posicionDim, ctx.literal("0"), stride);
            Operando desplazamiento = ctx.nuevoTemporal();
            ctx.emitir("*", indice.getLugar(), stride, desplazamiento);
            Operando siguiente = ctx.nuevoTemporal();
            ctx.emitir("+", desplazamientoTotal, desplazamiento, siguiente);
            desplazamientoTotal = siguiente;
        }
        Operando actual = direccionBase;
        Operando direccionDato = ctx.nuevoTemporal();
        ctx.emitir("+", actual, desplazamientoTotal, direccionDato);
        return new ResultadoC3D(direccionDato, tipoBase);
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

    public boolean esCampoEncadenado() {
        if (sufijos.size() < 2) {
            return false;
        }
        for (SufijoAcceso sufijo : sufijos) {
            if (sufijo.getTipo() != SufijoAcceso.TipoSufijo.CAMPO) {
                return false;
            }
        }
        return true;
    }

    public boolean esCampoIndice() {
        if (sufijos.isEmpty() || sufijos.get(0).getTipo() != SufijoAcceso.TipoSufijo.CAMPO) {
            return false;
        }
        for (int i = 1; i < sufijos.size(); i++) {
            if (sufijos.get(i).getTipo() != SufijoAcceso.TipoSufijo.INDICE) {
                return false;
            }
        }
        return sufijos.size() > 1;
    }

    private ResultadoC3D generarLlamadaSimple(ContextoC3D ctx) {
        boolean metodoImplicito = ctx.getClaseActual() != null && !ctx.esFuncionGlobal(nombre);
        if (metodoImplicito) {
            ctx.emitir("param", ctx.direccionVariable("this"), null, null);
        }
        List<Nodo> argumentos = sufijos.get(0).getArgumentos();
        for (Nodo argumento : argumentos) {
            ResultadoC3D valor = argumento.generar(ctx);
            if (valor != null && valor.getLugar() != null) {
                ctx.emitir("param", valor.getLugar(), null, null);
            }
        }
        Operando destino = ctx.nuevoTemporal();
        String etiqueta = metodoImplicito
                ? ctx.etiquetaMetodo(ctx.getClaseActual(), nombre, argumentos.size())
                : ctx.etiquetaFuncion(nombre, argumentos.size());
        ctx.emitir("call", ctx.etiqueta(etiqueta), ctx.literal(String.valueOf(argumentos.size() + (metodoImplicito ? 1 : 0))), destino);
        return new ResultadoC3D(destino, null);
    }

    private ResultadoC3D generarLlamadaMetodoSimple(ContextoC3D ctx) {
        String metodo = sufijos.get(0).getNombreCampo();
        Operando receptor = null;
        if (nombre.equals("super")) {
            ctx.emitir("param", ctx.direccionVariable("this"), null, null);
        } else {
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
        String clase = null;
        if (nombre.equals("super")) {
            clase = ctx.getSuperclaseActual();
        } else {
            clase = ctx.claseDe(nombre);
        }
        String etiqueta = clase == null
                ? metodo
                : ctx.etiquetaMetodo(clase, metodo, argumentos.size());
        Operando destino = ctx.nuevoTemporal();
        ctx.emitir("call", ctx.etiqueta(etiqueta), ctx.literal(String.valueOf(argumentos.size() + 1)), destino);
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
        String superclase = ctx.getSuperclaseActual();
        String etiqueta = superclase == null
                ? "super_ctor"
                : ctx.etiquetaConstructor(superclase, argumentos.size());
        ctx.emitir("call", ctx.etiqueta(etiqueta), ctx.literal(String.valueOf(total)), null);
        return null;
    }

    private ResultadoC3D generarCampoSimple(ContextoC3D ctx) {
        String nombreBase = nombre;
        if (nombreBase.equals("this") || !ctx.tieneVariable(nombreBase)) {
            nombreBase = "this";
        }
        Operando base = ctx.direccionVariable(nombreBase);
        Operando temporal = ctx.nuevoTemporal();
        ctx.emitir("get", base, ctx.literal(ctx.etiquetaCampo(nombreBase, sufijos.get(0).getNombreCampo())), temporal);
        TipoSemantico tipoCampo = ctx.getTablaTipos().buscarCampo(new TipoSemantico(cunoc.compi2.c3d_resistance.ast.Tipo.STRUCT, ctx.claseDe(nombreBase), 0), sufijos.get(0).getNombreCampo());
        return new ResultadoC3D(temporal, tipoCampo);
    }

    private ResultadoC3D generarCampoEncadenado(ContextoC3D ctx) {
        Operando actual;
        TipoSemantico tipoActual;
        if (nombre.equals("this")) {
            actual = ctx.direccionVariable("this");
            tipoActual = ctx.tipoVariable("this");
            if (tipoActual == null) {
                tipoActual = TipoSemantico.struct(ctx.getClaseActual());
            }
        } else if (!ctx.tieneVariable(nombre)) {
            actual = ctx.direccionVariable("this");
            tipoActual = TipoSemantico.struct(ctx.getClaseActual());
        } else {
            actual = ctx.direccionVariable(nombre);
            tipoActual = ctx.tipoVariable(nombre);
        }
        for (SufijoAcceso sufijo : sufijos) {
            if (tipoActual == null || tipoActual.getTipo() != Tipo.STRUCT || tipoActual.getNombreTipo() == null) {
                return null;
            }
            String campo = sufijo.getNombreCampo();
            TipoSemantico tipoCampo = ctx.getTablaTipos().buscarCampo(tipoActual, campo);
            if (tipoCampo == null) {
                return null;
            }
            Operando temporal = ctx.nuevoTemporal();
            ctx.emitir("get", actual,
                    ctx.literal(tipoActual.getNombreTipo() + "." + campo), temporal);
            actual = temporal;
            tipoActual = tipoCampo;
        }
        return new ResultadoC3D(actual, tipoActual);
    }

    private ResultadoC3D generarCampoIndice(ContextoC3D ctx) {
        String nombreBase = nombre;
        if (nombreBase.equals("this") || !ctx.tieneVariable(nombreBase)) {
            nombreBase = "this";
        }
        Operando baseObjeto = ctx.direccionVariable(nombreBase);
        String nombreCampo = sufijos.get(0).getNombreCampo();
        Operando baseArreglo = ctx.nuevoTemporal();
        ctx.emitir("get", baseObjeto,
                ctx.literal(ctx.etiquetaCampo(nombreBase, nombreCampo)), baseArreglo);

        int dimensiones = sufijos.size() - 1;
        Operando desplazamientoTotal = ctx.nuevoTemporal();
        ctx.emitir("=", ctx.literal("0"), null, desplazamientoTotal);
        TipoSemantico tipoElemento = ctx.getTablaTipos().buscarCampo(
                new TipoSemantico(Tipo.STRUCT, ctx.claseDe(nombreBase), 0),
                nombreCampo);
        for (int i = 1; i < sufijos.size(); i++) {
            ResultadoC3D indice = sufijos.get(i).getIndice().generar(ctx);
            if (indice == null || indice.getLugar() == null) {
                return null;
            }
            Operando desplazamiento = ctx.nuevoTemporal();
            ctx.emitir("+", desplazamientoTotal, indice.getLugar(), desplazamiento);
            Operando siguiente = ctx.nuevoTemporal();
            ctx.emitir("+", desplazamientoTotal, desplazamiento, siguiente);
            desplazamientoTotal = siguiente;
        }
        Operando direccionDato = ctx.nuevoTemporal();
        ctx.emitir("+", baseArreglo, desplazamientoTotal, direccionDato);
        Operando resultado = ctx.nuevoTemporal();
        ctx.emitir("=[]", direccionDato, ctx.literal("0"), resultado);
        if (tipoElemento != null && tipoElemento.esArreglo()) {
            tipoElemento = new TipoSemantico(tipoElemento.getTipo(), tipoElemento.getNombreTipo(),
                    Math.max(0, tipoElemento.getDimensiones() - dimensiones));
        }
        return new ResultadoC3D(resultado, tipoElemento);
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
