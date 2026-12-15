package cunoc.compi2.c3d_resistance.ast.expresion;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.FirmaFuncion;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;
import java.util.ArrayList;
import java.util.List;

public class NuevoObjeto extends Nodo {

    private final String nombreClase;
    private final List<Nodo> argumentos;

    public NuevoObjeto(String nombreClase, List<Nodo> argumentos, int linea, int columna) {
        super(linea, columna);
        this.nombreClase = nombreClase;
        this.argumentos = List.copyOf(argumentos);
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
        if (ctx.getTablaTipos().buscarClase(nombreClase) == null) {
            ctx.reportar("La clase '" + nombreClase + "' no existe", getLinea(), getColumna());
            return null;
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
