package cunoc.compi2.c3d_resistance.ast.declaracion;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.c3d.ContextoC3D;
import cunoc.compi2.c3d_resistance.c3d.ResultadoC3D;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.FirmaFuncion;
import cunoc.compi2.c3d_resistance.semantico.InfoClase;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Clase extends Nodo {

    private final boolean publica;
    private final String nombre;
    private final String superclase;
    private final List<Atributo> atributos;
    private final List<ConstructorDecl> constructores;
    private final List<Metodo> metodos;

    public Clase(boolean publica, String nombre, String superclase, List<Atributo> atributos, List<ConstructorDecl> constructores, List<Metodo> metodos, int linea, int columna) {
        super(linea, columna);
        this.publica = publica;
        this.nombre = nombre;
        this.superclase = superclase;
        this.atributos = List.copyOf(atributos);
        this.constructores = List.copyOf(constructores);
        this.metodos = List.copyOf(metodos);
    }

    public boolean isPublica() {
        return publica;
    }

    public String getNombre() {
        return nombre;
    }

    public String getSuperclase() {
        return superclase;
    }

    public List<Atributo> getAtributos() {
        return atributos;
    }

    public List<ConstructorDecl> getConstructores() {
        return constructores;
    }

    public List<Metodo> getMetodos() {
        return metodos;
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        validarSuperclase(ctx);
        validarConstructorPorDefecto(ctx);
        String claseAnterior = ctx.getClaseActual();
        ctx.setClaseActual(nombre);
        for (Atributo atributo : atributos) {
            atributo.analizar(ctx);
        }
        for (Metodo metodo : metodos) {
            validarSobrescritura(ctx, metodo);
            metodo.analizar(ctx);
        }
        for (ConstructorDecl constructor : constructores) {
            if (!constructor.getNombre().equals(nombre)) {
                ctx.reportar("El constructor debe tener el nombre de la clase '" + nombre + "'", constructor.getLinea(), constructor.getColumna());
                continue;
            }
            constructor.analizar(ctx);
        }
        ctx.setClaseActual(claseAnterior);
        return TipoSemantico.de(Tipo.VOID);
    }

    @Override
    public ResultadoC3D generar(ContextoC3D ctx) {
        ctx.entrarClase(nombre, superclase);
        if (constructores.isEmpty()) {
            ConstructorDecl.generarConstructor(ctx, ctx.etiquetaConstructor(nombre, 0), List.of(), List.of(), atributos);
        }
        for (ConstructorDecl constructor : constructores) {
            constructor.generar(ctx, atributos);
        }
        for (Metodo metodo : metodos) {
            metodo.generar(ctx);
        }
        ctx.salirClase();
        return null;
    }

    private void validarSobrescritura(ContextoSemantico ctx, Metodo metodo) {
        List<TipoSemantico> tipos = Parametro.tipos(metodo.getParametros());
        boolean heredado = superclase != null && ctx.getTablaTipos().buscarMetodos(superclase, metodo.getNombre())
                .stream().anyMatch(firma -> firma.coincidenciaExacta(tipos));
        if (heredado && !metodo.isOverride()) {
            ctx.reportar("El metodo '" + metodo.getNombre() + "' sobrescribe uno heredado y requiere @Override",
                    metodo.getLinea(), metodo.getColumna());
        } else if (!heredado && metodo.isOverride()) {
            ctx.reportar("El metodo '" + metodo.getNombre() + "' tiene @Override pero no sobrescribe ninguno",
                    metodo.getLinea(), metodo.getColumna());
        }
    }

    private void validarSuperclase(ContextoSemantico ctx) {
        if (superclase == null) {
            return;
        }
        if (ctx.getTablaTipos().buscarClase(superclase) == null) {
            ctx.reportar("La superclase '" + superclase + "' no existe", getLinea(), getColumna());
            return;
        }
        if (hayCicloHerencia(ctx)) {
            ctx.reportar("Herencia ciclica detectada en la clase '" + nombre + "'", getLinea(), getColumna());
        }
    }

    private boolean hayCicloHerencia(ContextoSemantico ctx) {
        Set<String> visitadas = new HashSet<>();
        String actual = superclase;
        while (actual != null && visitadas.add(actual)) {
            if (actual.equals(nombre)) {
                return true;
            }
            InfoClase info = ctx.getTablaTipos().buscarClase(actual);
            if (info == null) {
                return false;
            }
            actual = info.getSuperclase();
        }
        return actual != null;
    }

    private void validarConstructorPorDefecto(ContextoSemantico ctx) {
        if (!constructores.isEmpty()) {
            return;
        }
        if (superclase == null) {
            registrarConstructorPorDefecto(ctx);
            return;
        }
        if (ctx.getTablaTipos().buscarClase(superclase) == null) {
            return;
        }
        if (!tieneConstructorSinParametros(ctx, superclase)) {
            ctx.reportar("La clase '" + nombre + "' debe definir un constructor porque la superclase '" + superclase + "' no tiene constructor sin parametros", getLinea(), getColumna());
            return;
        }
        registrarConstructorPorDefecto(ctx);
    }

    private void registrarConstructorPorDefecto(ContextoSemantico ctx) {
        InfoClase info = ctx.getTablaTipos().buscarClase(nombre);
        if (info == null) {
            return;
        }
        if (!info.buscarConstructores().isEmpty()) {
            return;
        }
        FirmaFuncion firma = new FirmaFuncion(nombre, TipoSemantico.de(Tipo.VOID), List.of(), List.of(), cunoc.compi2.c3d_resistance.semantico.CategoriaSimbolo.CONSTRUCTOR, nombre);
        info.agregarConstructor(firma);
    }

    private boolean tieneConstructorSinParametros(ContextoSemantico ctx, String nombreClase) {
        List<FirmaFuncion> candidatos = ctx.getTablaTipos().buscarConstructores(nombreClase);
        if (candidatos.isEmpty()) {
            return true;
        }
        for (FirmaFuncion firma : candidatos) {
            if (firma.getParametros().isEmpty()) {
                return true;
            }
        }
        return false;
    }
}
