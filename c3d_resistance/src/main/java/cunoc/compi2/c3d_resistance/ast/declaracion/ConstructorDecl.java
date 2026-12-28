package cunoc.compi2.c3d_resistance.ast.declaracion;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.ast.programa.Bloque;
import cunoc.compi2.c3d_resistance.c3d.ContextoC3D;
import cunoc.compi2.c3d_resistance.c3d.ResultadoC3D;
import cunoc.compi2.c3d_resistance.semantico.CategoriaSimbolo;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.FirmaFuncion;
import cunoc.compi2.c3d_resistance.semantico.Simbolo;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;
import java.util.ArrayList;
import java.util.List;

public class ConstructorDecl extends Nodo {

    private final String visibilidad;
    private final String nombre;
    private final List<Parametro> parametros;
    private final Bloque cuerpo;

    public ConstructorDecl(String visibilidad, String nombre, List<Parametro> parametros, Bloque cuerpo, int linea, int columna) {
        super(linea, columna);
        this.visibilidad = visibilidad;
        this.nombre = nombre;
        this.parametros = List.copyOf(parametros);
        this.cuerpo = cuerpo;
    }

    public String getVisibilidad() {
        return visibilidad;
    }

    public String getNombre() {
        return nombre;
    }

    public List<Parametro> getParametros() {
        return parametros;
    }

    public Bloque getCuerpo() {
        return cuerpo;
    }



    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        if (ctx.getClaseActual() == null) {
            ctx.reportar("Un constructor solo puede declararse dentro de una clase", getLinea(), getColumna());
            return TipoSemantico.de(Tipo.VOID);
        }
        if (!nombre.equals(ctx.getClaseActual())) {
            ctx.reportar("El constructor debe tener el nombre de la clase '" + ctx.getClaseActual() + "'", getLinea(), getColumna());
            return TipoSemantico.de(Tipo.VOID);
        }
        ctx.getTablaSimbolos().abrirAmbito("constructor:" + nombre);
        for (Parametro parametro : parametros) {
            parametro.analizar(ctx);
            declararParametro(ctx, parametro);
        }
        ctx.entrarConstructor();
        validarSuperConstructor(ctx);
        cuerpo.analizar(ctx);
        ctx.salirConstructor();
        ctx.getTablaSimbolos().cerrarAmbito();
        return TipoSemantico.de(Tipo.VOID);
    }

    public ResultadoC3D generar(ContextoC3D ctx, List<Atributo> atributos) {
        String clase = ctx.getClaseActual();
        List<TipoSemantico> tipos = Parametro.tipos(parametros);
        String etiqueta = ctx.getTablaTipos().buscarConstructores(clase).stream()
                .filter(firma -> firma.coincidenciaExacta(tipos))
                .map(FirmaFuncion::getNombreInterno)
                .findFirst()
                .orElseGet(() -> ctx.etiquetaConstructor(clase, parametros.size()));
        generarConstructor(ctx, etiqueta, parametros, cuerpo.getSentencias(), atributos);
        return null;
    }

    // Orden de Java: constructor del padre, valores iniciales de atributos y luego el cuerpo.
    static void generarConstructor(ContextoC3D ctx, String etiqueta, List<Parametro> parametros,
            List<Nodo> sentencias, List<Atributo> atributos) {
        String clase = ctx.getClaseActual();
        ctx.emitir("label", ctx.literal(String.valueOf(parametros.size() + 1)), null, ctx.etiqueta(etiqueta));
        ctx.entrarFuncion();
        ctx.declararVariable("this", new TipoSemantico(Tipo.STRUCT, clase, 0));
        for (Parametro parametro : parametros) {
            ctx.declararVariable(parametro.getNombre(), new TipoSemantico(parametro.getTipo(), parametro.getNombreTipo(), parametro.esArreglo() ? 1 : 0));
        }
        int inicio = 0;
        if (!sentencias.isEmpty() && esSuperConstructor(sentencias.get(0))) {
            sentencias.get(0).generar(ctx);
            inicio = 1;
        } else if (ctx.getSuperclaseActual() != null) {
            ctx.emitir("param", ctx.direccionVariable("this"), null, null);
            ctx.emitir("call", ctx.etiqueta(ctx.etiquetaConstructor(ctx.getSuperclaseActual(), 0)), ctx.literal("1"), null);
        }
        for (Atributo atributo : atributos) {
            atributo.generar(ctx);
        }
        for (int i = inicio; i < sentencias.size(); i++) {
            sentencias.get(i).generar(ctx);
        }
        ctx.emitir("ret", null, null, null);
        ctx.salirFuncion();
    }

    private static boolean esSuperConstructor(Nodo sentencia) {
        return sentencia instanceof cunoc.compi2.c3d_resistance.ast.sentencia.Llamada llamada
                && llamada.getAcceso().getNombre().equals("super")
                && !llamada.getAcceso().getSufijos().isEmpty()
                && llamada.getAcceso().getSufijos().get(0).getTipo()
                        == cunoc.compi2.c3d_resistance.ast.expresion.SufijoAcceso.TipoSufijo.LLAMADA;
    }

    @Override
    public ResultadoC3D generar(ContextoC3D ctx) {
        return generar(ctx, List.of());
    }

    private void validarSuperConstructor(ContextoSemantico ctx) {
        if (cuerpo.getSentencias().isEmpty()) {
            validarSuperImplicito(ctx);
            return;
        }
        Nodo primera = cuerpo.getSentencias().get(0);
        if (primera instanceof cunoc.compi2.c3d_resistance.ast.sentencia.Llamada llamada) {
            cunoc.compi2.c3d_resistance.ast.expresion.Acceso acceso = llamada.getAcceso();
            if (acceso.getNombre().equals("super") && !acceso.getSufijos().isEmpty()
                    && acceso.getSufijos().get(0).getTipo() == cunoc.compi2.c3d_resistance.ast.expresion.SufijoAcceso.TipoSufijo.LLAMADA) {
                for (int i = 1; i < cuerpo.getSentencias().size(); i++) {
                    if (contieneSuperConstructor(cuerpo.getSentencias().get(i))) {
                        ctx.reportar("La llamada a 'super(...)' debe ser la primera sentencia del constructor", getLinea(), getColumna());
                        return;
                    }
                }
                return;
            }
        }
        for (int i = 1; i < cuerpo.getSentencias().size(); i++) {
            if (contieneSuperConstructor(cuerpo.getSentencias().get(i))) {
                ctx.reportar("La llamada a 'super(...)' debe ser la primera sentencia del constructor", getLinea(), getColumna());
                return;
            }
        }
        validarSuperImplicito(ctx);
    }

    private void validarSuperImplicito(ContextoSemantico ctx) {
        String claseActual = ctx.getClaseActual();
        if (claseActual == null) {
            return;
        }
        cunoc.compi2.c3d_resistance.semantico.InfoClase info = ctx.getTablaTipos().buscarClase(claseActual);
        if (info == null) {
            return;
        }
        String superclase = info.getSuperclase();
        if (superclase == null) {
            return;
        }
        if (ctx.getTablaTipos().buscarClase(superclase) == null) {
            return;
        }
        java.util.List<cunoc.compi2.c3d_resistance.semantico.FirmaFuncion> candidatos = ctx.getTablaTipos().buscarConstructores(superclase);
        if (candidatos.isEmpty()) {
            return;
        }
        for (cunoc.compi2.c3d_resistance.semantico.FirmaFuncion firma : candidatos) {
            if (firma.getParametros().isEmpty()) {
                return;
            }
        }
        ctx.reportar("La superclase '" + superclase + "' no tiene constructor sin parametros; debe invocar 'super(...)' explicitamente", getLinea(), getColumna());
    }

    private boolean contieneSuperConstructor(Nodo nodo) {
        if (nodo instanceof cunoc.compi2.c3d_resistance.ast.sentencia.Llamada llamada) {
            cunoc.compi2.c3d_resistance.ast.expresion.Acceso acceso = llamada.getAcceso();
            if (acceso.getNombre().equals("super") && !acceso.getSufijos().isEmpty()
                    && acceso.getSufijos().get(0).getTipo() == cunoc.compi2.c3d_resistance.ast.expresion.SufijoAcceso.TipoSufijo.LLAMADA) {
                return true;
            }
        }
        if (nodo instanceof cunoc.compi2.c3d_resistance.ast.programa.Bloque bloque) {
            for (Nodo sentencia : bloque.getSentencias()) {
                if (contieneSuperConstructor(sentencia)) {
                    return true;
                }
            }
        }
        return false;
    }

    private void declararParametro(ContextoSemantico ctx, Parametro parametro) {
        int dimensiones = parametro.esArreglo() ? 1 : 0;
        Simbolo simbolo = new Simbolo(parametro.getNombre(), parametro.getTipo(), parametro.getNombreTipo(), CategoriaSimbolo.PARAMETRO, dimensiones, -1, parametro.getLinea(), parametro.getColumna());
        if (!ctx.getTablaSimbolos().declarar(simbolo)) {
            ctx.reportar("El parametro '" + parametro.getNombre() + "' ya esta declarado", parametro.getLinea(), parametro.getColumna());
        }
    }
}
