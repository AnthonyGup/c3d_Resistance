package cunoc.compi2.c3d_resistance.ast.expresion;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.c3d.ContextoC3D;
import cunoc.compi2.c3d_resistance.c3d.Operando;
import cunoc.compi2.c3d_resistance.c3d.ResultadoC3D;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.FirmaFuncion;
import cunoc.compi2.c3d_resistance.semantico.InfoClase;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;
import java.util.ArrayList;
import java.util.List;

public class NuevoObjeto extends Nodo {

    private final String nombreClase;
    private final List<Nodo> argumentos;
    private int tamanoObjeto;

    public NuevoObjeto(String nombreClase, List<Nodo> argumentos, int linea, int columna) {
        super(linea, columna);
        this.nombreClase = nombreClase;
        this.argumentos = List.copyOf(argumentos);
        this.tamanoObjeto = 1;
    }

    public int getTamanoObjeto() {
        return tamanoObjeto;
    }

    public String getNombreClase() {
        return nombreClase;
    }

    public List<Nodo> getArgumentos() {
        return argumentos;
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        List<TipoSemantico> tiposArgumentos = new ArrayList<>();
        for (Nodo argumento : argumentos) {
            tiposArgumentos.add(argumento.analizar(ctx));
        }
        InfoClase infoClase = ctx.getTablaTipos().buscarClase(nombreClase);
        if (infoClase == null) {
            ctx.reportar("La clase '" + nombreClase + "' no existe", getLinea(), getColumna());
            return null;
        }
        tamanoObjeto = infoClase.getAtributos().size();
        if (tamanoObjeto == 0) {
            tamanoObjeto = 1;
        }
        List<FirmaFuncion> constructores = ctx.getTablaTipos().buscarConstructores(nombreClase);
        if (constructores.isEmpty()) {
            if (!tiposArgumentos.isEmpty()) {
                ctx.reportar("La clase '" + nombreClase + "' no tiene constructores declarados", getLinea(), getColumna());
                return null;
            }
            return TipoSemantico.struct(nombreClase);
        }
        if (contieneNulos(tiposArgumentos)) {
            return null;
        }
        FirmaFuncion constructor = resolverConstructor(constructores, tiposArgumentos, ctx);
        if (constructor == null) {
            return null;
        }
        return TipoSemantico.struct(nombreClase);
    }

    @Override
    public ResultadoC3D generar(ContextoC3D ctx) {
        Operando objeto = ctx.nuevoTemporal();
        ctx.emitir("=", ctx.heap(), null, objeto);
        ctx.emitir("+", ctx.heap(), ctx.literal(String.valueOf(tamanoObjeto)), ctx.heap());
        List<Operando> valores = new ArrayList<>();
        valores.add(objeto);
        for (Nodo argumento : argumentos) {
            ResultadoC3D valor = argumento.generar(ctx);
            if (valor != null && valor.getLugar() != null) {
                valores.add(valor.getLugar());
            }
        }
        for (Operando valor : valores) {
            ctx.emitir("param", valor, null, null);
        }
        int total = argumentos.size() + 1;
        String etiqueta = ctx.etiquetaConstructor(nombreClase, argumentos.size());
        ctx.emitir("call", ctx.etiqueta(etiqueta), ctx.literal(String.valueOf(total)), null);
        return new ResultadoC3D(objeto, TipoSemantico.struct(nombreClase));
    }

    private FirmaFuncion resolverConstructor(List<FirmaFuncion> constructores, List<TipoSemantico> tiposArgumentos, ContextoSemantico ctx) {
        List<FirmaFuncion> exactas = new ArrayList<>();
        for (FirmaFuncion constructor : constructores) {
            if (constructor.coincidenciaExacta(tiposArgumentos)) {
                exactas.add(constructor);
            }
        }
        if (exactas.size() == 1) {
            return exactas.get(0);
        }
        if (exactas.size() > 1) {
            ctx.reportar("Llamada ambigua al constructor de '" + nombreClase + "'", getLinea(), getColumna());
            return null;
        }
        List<FirmaFuncion> compatibles = new ArrayList<>();
        for (FirmaFuncion constructor : constructores) {
            if (constructor.compatible(tiposArgumentos)) {
                compatibles.add(constructor);
            }
        }
        if (compatibles.size() == 1) {
            return compatibles.get(0);
        }
        if (compatibles.size() > 1) {
            ctx.reportar("Llamada ambigua al constructor de '" + nombreClase + "'", getLinea(), getColumna());
            return null;
        }
        ctx.reportar("No existe un constructor de '" + nombreClase + "' compatible con los argumentos", getLinea(), getColumna());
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
}
