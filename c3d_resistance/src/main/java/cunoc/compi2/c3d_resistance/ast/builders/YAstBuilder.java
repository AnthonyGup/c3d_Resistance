package cunoc.compi2.c3d_resistance.ast.builders;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.ast.declaracion.Estructura;
import cunoc.compi2.c3d_resistance.ast.declaracion.Funcion;
import cunoc.compi2.c3d_resistance.ast.declaracion.Parametro;
import cunoc.compi2.c3d_resistance.ast.expresion.Acceso;
import cunoc.compi2.c3d_resistance.ast.expresion.ArregloLiteral;
import cunoc.compi2.c3d_resistance.ast.expresion.Binaria;
import cunoc.compi2.c3d_resistance.ast.expresion.Literal;
import cunoc.compi2.c3d_resistance.ast.expresion.SufijoAcceso;
import cunoc.compi2.c3d_resistance.ast.expresion.Unaria;
import cunoc.compi2.c3d_resistance.ast.programa.Bloque;
import cunoc.compi2.c3d_resistance.ast.programa.Programa;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.InfoEstructura;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;
import cunoc.compi2.c3d_resistance.ast.sentencia.Asignacion;
import cunoc.compi2.c3d_resistance.ast.sentencia.Caso;
import cunoc.compi2.c3d_resistance.ast.sentencia.Continuar;
import cunoc.compi2.c3d_resistance.ast.sentencia.DeclaracionVariable;
import cunoc.compi2.c3d_resistance.ast.sentencia.Decremento;
import cunoc.compi2.c3d_resistance.ast.sentencia.HacerMientras;
import cunoc.compi2.c3d_resistance.ast.sentencia.Imprimir;
import cunoc.compi2.c3d_resistance.ast.sentencia.Incremento;
import cunoc.compi2.c3d_resistance.ast.sentencia.Leer;
import cunoc.compi2.c3d_resistance.ast.sentencia.Mientras;
import cunoc.compi2.c3d_resistance.ast.sentencia.Para;
import cunoc.compi2.c3d_resistance.ast.sentencia.RamaSi;
import cunoc.compi2.c3d_resistance.ast.sentencia.Retorno;
import cunoc.compi2.c3d_resistance.ast.sentencia.Romper;
import cunoc.compi2.c3d_resistance.ast.sentencia.Seleccion;
import cunoc.compi2.c3d_resistance.ast.sentencia.Si;
import cunoc.compi2.lenguajes.y.YParser;
import cunoc.compi2.lenguajes.y.YParserBaseVisitor;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

import org.antlr.v4.runtime.ParserRuleContext;

public class YAstBuilder extends YParserBaseVisitor<Nodo> {

    private final ContextoSemantico contexto;

    public YAstBuilder() {
        this(null);
    }

    public YAstBuilder(ContextoSemantico contexto) {
        this.contexto = contexto;
    }

    @Override
    public Nodo visitPrograma(YParser.ProgramaContext ctx) {
        registrarDeclaraciones(ctx);
        List<Nodo> sentencias = new ArrayList<>();
        if (ctx.seccionEstructuras() != null) {
            for (YParser.EstructuraContext estructura : ctx.seccionEstructuras().estructura()) {
                Nodo nodo = visit(estructura);
                sentencias.add(nodo);
            }
        }
        if (ctx.seccionFunciones() != null) {
            for (YParser.FuncionContext funcion : ctx.seccionFunciones().funcion()) {
                Nodo nodo = visit(funcion);
                sentencias.add(nodo);
            }
        }
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Programa(sentencias, linea, columna);
    }

    @Override
    public Nodo visitEstructura(YParser.EstructuraContext ctx) {
        String nombre = ctx.IDENTIFICADOR().getText();
        if (contexto != null) {
            registrarEstructura(ctx);
        }
        List<DeclaracionVariable> campos = new ArrayList<>();
        for (YParser.CampoEstructuraContext campo : ctx.campoEstructura()){
            DeclaracionVariable declaracion = (DeclaracionVariable) visitCampoEstructura(campo);
            campos.add(declaracion);
        }
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Estructura(linea, columna, nombre, campos);
    }

    @Override
    public DeclaracionVariable visitCampoEstructura(YParser.CampoEstructuraContext ctx) {
        Tipo tipo = obtenerTipo(ctx.tipo());
        String nombreTipo = obtenerNombreTipo(ctx.tipo());
        String nombre = ctx.IDENTIFICADOR().getText();
        List<Nodo> dimensiones = new ArrayList<>();
        for (int i = 0; i < ctx.CORCHETE_IZQ().size(); i++) {
            Nodo dimension = new Literal(Tipo.NUMERUS, ctx.NUMERO(i).getText(), obtenerLinea(ctx), obtenerColumna(ctx));
            dimensiones.add(dimension);
        }
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new DeclaracionVariable(nombre, tipo, nombreTipo, null, linea, columna, dimensiones);
    }

    @Override
    public Nodo visitFuncion(YParser.FuncionContext ctx) {
        String nombre = ctx.IDENTIFICADOR().getText();
        List<Parametro> parametros = new ArrayList<>();
        if (ctx.parametros() != null) {
            for (YParser.ParametroContext parametro : ctx.parametros().parametro()) {
                Parametro nodoParametro = (Parametro) visitParametro(parametro);
                parametros.add(nodoParametro);
            }
        }
        Tipo tipoRetorno = Tipo.VOID;
        String nombreTipoRetorno = null;
        if (ctx.tipo() != null) {
            tipoRetorno = obtenerTipo(ctx.tipo());
            nombreTipoRetorno = obtenerNombreTipo(ctx.tipo());
        }
        Bloque cuerpo = construirBloque(ctx.sentencia(), ctx);
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Funcion(linea, columna, nombre, parametros, tipoRetorno, nombreTipoRetorno, cuerpo);
    }

    @Override
    public Nodo visitParametro(YParser.ParametroContext ctx) {
        Tipo tipo = obtenerTipo(ctx.tipo());
        String nombreTipo = obtenerNombreTipo(ctx.tipo());
        String nombre = ctx.IDENTIFICADOR().getText();
        boolean porReferencia = ctx.CORCHETES_VACIOS() != null || ctx.LLAVES_VACIAS() != null;
        boolean esArreglo = ctx.CORCHETES_VACIOS() != null;
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Parametro(linea, columna, nombre, tipo, nombreTipo, porReferencia, esArreglo);
    }

    @Override
    public Nodo visitSentencia(YParser.SentenciaContext ctx) {
        if (ctx.estructura() != null) {
            return visit(ctx.estructura());
        }
        if (ctx.declaracionVariable() != null) {
            return visit(ctx.declaracionVariable());
        }
        if (ctx.asignacion() != null) {
            return visit(ctx.asignacion());
        }
        if (ctx.incremento() != null) {
            return visit(ctx.incremento());
        }
        if (ctx.decremento() != null) {
            return visit(ctx.decremento());
        }
        if (ctx.accesoVariable() != null) {
            return visit(ctx.accesoVariable());
        }
        if (ctx.condicional() != null) {
            return visit(ctx.condicional());
        }
        if (ctx.seleccion() != null) {
            return visit(ctx.seleccion());
        }
        if (ctx.paraCiclo() != null) {
            return visit(ctx.paraCiclo());
        }
        if (ctx.mientrasCiclo() != null) {
            return visit(ctx.mientrasCiclo());
        }
        if (ctx.hacerMientrasCiclo() != null) {
            return visit(ctx.hacerMientrasCiclo());
        }
        if (ctx.retornoSentencia() != null) {
            return visit(ctx.retornoSentencia());
        }
        if (ctx.imprimirSentencia() != null) {
            return visit(ctx.imprimirSentencia());
        }
        if (ctx.leerSentencia() != null) {
            return visit(ctx.leerSentencia());
        }
        if (ctx.ROMPER() != null) {
            int linea = obtenerLinea(ctx);
            int columna = obtenerColumna(ctx);
            return new Romper(linea, columna);
        }
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Continuar(linea, columna);
    }

    @Override
    public Nodo visitImprimirSentencia(YParser.ImprimirSentenciaContext ctx) {
        List<Nodo> expresiones = new ArrayList<>();
        expresiones.add(visit(ctx.expresion()));
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Imprimir(expresiones, linea, columna);
    }

    @Override
    public Nodo visitLeerSentencia(YParser.LeerSentenciaContext ctx) {
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Leer(null, linea, columna);
    }

    @Override
    public Nodo visitDeclaracionVariable(YParser.DeclaracionVariableContext ctx) {
        Tipo tipo = obtenerTipo(ctx.tipo());
        String nombreTipo = obtenerNombreTipo(ctx.tipo());
        String nombre = ctx.IDENTIFICADOR().getText();
        List<Nodo> dimensiones = new ArrayList<>();
        int cantidadDimensiones = ctx.CORCHETE_IZQ().size();
        for (int i = 0; i < cantidadDimensiones; i++) {
            Nodo dimension = visit(ctx.expresion().get(i));
            dimensiones.add(dimension);
        }
        Nodo inicializador = null;
        if (ctx.ASIGNACION() != null) {
            YParser.ExpresionContext ultima = ctx.expresion(ctx.expresion().size() - 1);
            inicializador = visit(ultima);
        }
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new DeclaracionVariable(nombre, tipo, nombreTipo, inicializador, linea, columna, dimensiones);
    }

    @Override
    public Nodo visitAsignacion(YParser.AsignacionContext ctx) {
        Acceso objetivo = construirAcceso(ctx.accesoVariable());
        Nodo valor = visit(ctx.expresion());
        int linea  = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Asignacion(objetivo, valor, linea, columna);
    }

    @Override
    public Nodo visitIncremento(YParser.IncrementoContext ctx) {
        Acceso objetivo = construirAcceso(ctx.accesoVariable());
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Incremento(objetivo, linea, columna);
    }

    @Override
    public Nodo visitDecremento(YParser.DecrementoContext ctx) {
        Acceso objetivo = construirAcceso(ctx.accesoVariable());
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Decremento(objetivo, linea, columna);
    }

    @Override
    public Nodo visitRetornoSentencia(YParser.RetornoSentenciaContext ctx) {
        Nodo expresion = null;
        if (ctx.expresion() != null) {
            expresion = visit(ctx.expresion());
        }
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Retorno(expresion, linea, columna);
    }

    @Override
    public Nodo visitCondicional(YParser.CondicionalContext ctx) {
        Nodo condicion = visit(ctx.expresion());
        Bloque bloqueSi = construirBloque(ctx.sentencia(), ctx);
        List<RamaSi> ramas = new ArrayList<>();
        for (YParser.RamaSinoContext ramaSino : ctx.ramaSino()) {
            Nodo condicionRama =  visit(ramaSino.expresion());
            Bloque bloqueRama = construirBloque(ramaSino.sentencia(), ramaSino);
            int lineaRama = obtenerLinea(ramaSino);
            int columnaRama = obtenerColumna(ramaSino);
            RamaSi rama = new RamaSi(condicionRama, bloqueRama,  lineaRama, columnaRama);
            ramas.add(rama);
        }
        if(ctx.ramaContrario() != null) {
            Bloque bloqueContrario = construirBloque(ctx.ramaContrario().sentencia(), ctx.ramaContrario());
            int lineaContrario = obtenerLinea(ctx.ramaContrario());
            int columnaContrario = obtenerColumna(ctx.ramaContrario());
            RamaSi rama = new RamaSi(condicion,  bloqueContrario,  lineaContrario, columnaContrario);
            ramas.add(rama);
        }
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Si(condicion, bloqueSi, ramas, linea, columna);
    }

    @Override
    public Nodo visitSeleccion(YParser.SeleccionContext ctx) {
        Nodo expresion = visit(ctx.expresion());
        List<Caso> casos = new ArrayList<>();
        for (YParser.CasoBloqueContext casoBloque : ctx.casoBloque()) {
            Caso caso = (Caso) visitCasoBloque(casoBloque);
            casos.add(caso);
        }
        int linea  = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Seleccion(linea, columna, expresion, casos);
    }

    @Override
    public Caso visitCasoBloque(YParser.CasoBloqueContext ctx) {
        Nodo valor = null;
        if (ctx.CASO() != null) {
            valor = visit(ctx.expresion());
        }
        Bloque bloque = construirBloque(ctx.sentencia(), ctx);
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Caso(valor, bloque, linea, columna);
    }

    @Override
    public Nodo visitParaCiclo(YParser.ParaCicloContext ctx) {
        Nodo inicializador = visit(ctx.inicializadorPara());
        Nodo condicion = visit(ctx.expresion());
        Nodo paso = visit(ctx.pasoPara());
        Bloque bloque = construirBloque(ctx.sentencia(), ctx);
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Para(inicializador, condicion, paso, bloque, linea, columna);
    }

    @Override
    public Nodo visitInicializadorPara(YParser.InicializadorParaContext ctx) {
        Tipo tipo = Tipo.fromY(ctx.tipoPrimitivo().getText());
        String nombre =  ctx.IDENTIFICADOR().getText();
        Nodo inicializador = visit(ctx.expresion());
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new DeclaracionVariable(nombre, tipo, null,  inicializador, linea, columna);
    }

    @Override
    public Nodo visitPasoPara(YParser.PasoParaContext ctx) {
        String nombre = ctx.IDENTIFICADOR().getText();
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        List<SufijoAcceso> sufijos = new ArrayList<>();
        Acceso objetivo = new Acceso(nombre, sufijos, linea, columna);
        if (ctx.INCREMENTO() != null) {
            return new Incremento(objetivo, linea, columna);
        }
        return new Decremento(objetivo, linea, columna);
    }

    @Override
    public Nodo visitMientrasCiclo(YParser.MientrasCicloContext ctx) {
        Nodo condicion = visit(ctx.expresion());
        Bloque bloque = construirBloque(ctx.sentencia(), ctx);
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Mientras(condicion, bloque, linea, columna);
    }

    @Override
    public Nodo visitHacerMientrasCiclo(YParser.HacerMientrasCicloContext ctx) {
        Bloque bloque  = construirBloque(ctx.sentencia(), ctx);
        Nodo condicon = visit(ctx.expresion());
        int  linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new HacerMientras(bloque,  condicon, linea, columna);
    }

    @Override
    public Nodo visitExpresion(YParser.ExpresionContext ctx) {
        return visit(ctx.expresionOr());
    }

    @Override
    public Nodo visitExpresionOr(YParser.ExpresionOrContext ctx) {
        return construirOperacionBinaria(ctx.expresionAnd(), i -> ctx.OR(i - 1).getText(), ctx);
    }

    @Override
    public Nodo visitExpresionAnd(YParser.ExpresionAndContext ctx) {
        return construirOperacionBinaria(ctx.expresionIgualdad(), i -> ctx.AND(i - 1).getText(), ctx);
    }

    @Override
    public Nodo visitExpresionIgualdad(YParser.ExpresionIgualdadContext ctx) {
        return construirOperacionBinaria(ctx.expresionRelacional(), i -> ctx.getChild(2 * i - 1).getText(), ctx);
    }

    @Override
    public Nodo visitExpresionRelacional(YParser.ExpresionRelacionalContext ctx) {
        return construirOperacionBinaria(ctx.expresionAditiva(), i -> ctx.getChild(2 * i - 1).getText(), ctx);
    }

    @Override
    public Nodo visitExpresionAditiva(YParser.ExpresionAditivaContext ctx) {
        return construirOperacionBinaria(ctx.expresionMultiplicativa(), i -> ctx.getChild(2 * i - 1).getText(), ctx);
    }

    @Override
    public Nodo visitExpresionMultiplicativa(YParser.ExpresionMultiplicativaContext ctx) {
        return construirOperacionBinaria(ctx.expresionUnaria(), i -> ctx.getChild(2 * i - 1).getText(), ctx);
    }

    @Override
    public Nodo visitExpresionUnaria(YParser.ExpresionUnariaContext ctx) {
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        if(ctx.NEGACION() != null) {
            Nodo expresion = visit(ctx.expresionUnaria());
            return new Unaria(ctx.NEGACION().getText(), expresion, linea, columna);
        }
        if (ctx.MENOS() != null) {
            Nodo expresion = visit(ctx.expresionUnaria());
            return new Unaria("-", expresion, linea, columna);
        }
        return visit(ctx.factor());
    }

    @Override
    public Nodo visitAccesoVariable(YParser.AccesoVariableContext ctx) {
        String nombre = ctx.IDENTIFICADOR().getText();
        List<SufijoAcceso> sufijos = new ArrayList<>();
        for (YParser.SufijoAccesoContext sufijo : ctx.sufijoAcceso()) {
            if (sufijo.PAREN_IZQ() != null) {
                List<Nodo> argumentos = obtenerArgumentos(sufijo.argumentos());
                SufijoAcceso sufijoAcceso = SufijoAcceso.llamada(argumentos);
                sufijos.add(sufijoAcceso);
            } else if (sufijo.CORCHETE_IZQ() != null) {
                Nodo indice = visit(sufijo.expresion());
                SufijoAcceso sufijoAcceso = SufijoAcceso.indice(indice);
                sufijos.add(sufijoAcceso);
            } else {
                String nombreCampo = sufijo.IDENTIFICADOR().getText();
                SufijoAcceso sufijoAcceso = SufijoAcceso.campo(nombreCampo);
                sufijos.add(sufijoAcceso);
            }
        }
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Acceso(nombre, sufijos, linea, columna);
    }

    @Override
    public Nodo visitFactor(YParser.FactorContext ctx) {
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        if (ctx.NUMERO() != null) {
            return new Literal(Tipo.NUMERUS, ctx.NUMERO().getText(), linea, columna);
        }
        if (ctx.DECIMAL() != null) {
            return new Literal(Tipo.DECIMALIS, ctx.DECIMAL().getText(), linea, columna);
        }
        if (ctx.CADENA() != null) {
            return new Literal(Tipo.TEXTUM, ctx.CADENA().getText(), linea, columna);
        }
        if (ctx.CARACTER() != null) {
            return new Literal(Tipo.LITTERA, ctx.CARACTER().getText(), linea, columna);
        }
        if (ctx.VERDADERO() != null) {
            return new Literal(Tipo.BOOL, "true", linea, columna);
        }
        if (ctx.FALSO() != null) {
            return new Literal(Tipo.BOOL, "false", linea, columna);
        }
        if (ctx.LEER() != null) {
            return new Leer(null, linea, columna);
        }
        if (ctx.accesoVariable() != null) {
            return visit(ctx.accesoVariable());
        }
        if (ctx.literal() != null) {
            return visit(ctx.literal());
        }
        return visit(ctx.expresion());
    }

    @Override
    public Nodo visitLiteral(YParser.LiteralContext ctx) {
        List<Nodo> valores = new ArrayList<>();
        for (YParser.ExpresionContext expresion : ctx.expresion()) {
            Nodo valor = visit(expresion);
            valores.add(valor);
        }
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new ArregloLiteral(valores, linea, columna);
    }

    private Bloque construirBloque(List<YParser.SentenciaContext> sentenciasCtx, ParserRuleContext ctx) {
        List<Nodo> sentencias = new ArrayList<>();
        for (YParser.SentenciaContext sentencia : sentenciasCtx) {
            Nodo nodoSentencia = visit(sentencia);
            sentencias.add(nodoSentencia);
        }
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Bloque(sentencias, linea, columna);
    }

    private Tipo obtenerTipo(YParser.TipoContext ctx) {
        if (ctx.tipoPrimitivo() != null) {
            return Tipo.fromY(ctx.tipoPrimitivo().getText());
        }
        return Tipo.STRUCT;
    }

    private String obtenerNombreTipo(YParser.TipoContext ctx) {
        if (ctx.tipoPrimitivo() != null) {
            return null;
        }
        return ctx.IDENTIFICADOR().getText();
    }

    private Acceso construirAcceso(YParser.AccesoVariableContext ctx) {
        return (Acceso) visit(ctx);
    }

    private Nodo construirOperacionBinaria(List<? extends ParserRuleContext> operandos, IntFunction<String> operadorEn, ParserRuleContext ctx) {
        Nodo izquierda = visit(operandos.getFirst());
        for (int i = 1 ; i < operandos.size(); i++) {
            String operador = operadorEn.apply(i);
            Nodo derecha = visit(operandos.get(i));
            int linea = obtenerLinea(ctx);
            int columna = obtenerColumna(ctx);
            izquierda = new Binaria(izquierda, operador, derecha, linea, columna);
        }
        return izquierda;
    }

    private List<Nodo> obtenerArgumentos(YParser.ArgumentosContext ctx) {
        List<Nodo> argumentos = new ArrayList<>();
        if (ctx != null) {
            for (YParser.ExpresionContext expresion : ctx.expresion()) {
                Nodo nodoExpresion = visit(expresion);
                argumentos.add(nodoExpresion);
            }
        }
        return argumentos;
    }

    private void registrarDeclaraciones(YParser.ProgramaContext ctx) {
        if (contexto == null) {
            return;
        }
        if (ctx.seccionFunciones() != null) {
            for (YParser.FuncionContext funcion : ctx.seccionFunciones().funcion()) {
                registrarFuncion(funcion);
            }
        }
    }

    private void registrarEstructura(YParser.EstructuraContext ctx) {
        String nombre = ctx.IDENTIFICADOR().getText();
        InfoEstructura info = new InfoEstructura(nombre);
        if (!contexto.getTablaTipos().registrarEstructura(info)) {
            contexto.reportar("La estructura '" + nombre + "' ya esta declarada", obtenerLinea(ctx), obtenerColumna(ctx));
            return;
        }
        for (YParser.CampoEstructuraContext campo : ctx.campoEstructura()) {
            String nombreCampo = campo.IDENTIFICADOR().getText();
            Tipo tipo = obtenerTipo(campo.tipo());
            String nombreTipo = obtenerNombreTipo(campo.tipo());
            int dimensiones = campo.CORCHETE_IZQ().size();
            TipoSemantico tipoCampo = new TipoSemantico(tipo, nombreTipo, dimensiones);
            if (!info.agregarCampo(nombreCampo, tipoCampo)) {
                contexto.reportar("El campo '" + nombreCampo + "' ya existe en la estructura '" + nombre + "'", obtenerLinea(campo), obtenerColumna(campo));
            }
        }
    }

    private void registrarFuncion(YParser.FuncionContext ctx) {
        String nombre = ctx.IDENTIFICADOR().getText();
        if (contexto.esNombreReservado(nombre)) {
            contexto.reportar("El nombre '" + nombre + "' es reservado", obtenerLinea(ctx), obtenerColumna(ctx));
            return;
        }
        Tipo tipoRetorno = Tipo.VOID;
        String nombreTipoRetorno = null;
        if (ctx.tipo() != null) {
            tipoRetorno = obtenerTipo(ctx.tipo());
            nombreTipoRetorno = obtenerNombreTipo(ctx.tipo());
        }
        TipoSemantico retorno = new TipoSemantico(tipoRetorno, nombreTipoRetorno, 0);
        List<TipoSemantico> tiposParametros = new ArrayList<>();
        List<Boolean> porReferencia = new ArrayList<>();
        if (ctx.parametros() != null) {
            for (YParser.ParametroContext parametro : ctx.parametros().parametro()) {
                Tipo tipo = obtenerTipo(parametro.tipo());
                String nombreTipo = obtenerNombreTipo(parametro.tipo());
                boolean arreglo = parametro.CORCHETES_VACIOS() != null;
                boolean ref = parametro.CORCHETES_VACIOS() != null || parametro.LLAVES_VACIAS() != null;
                tiposParametros.add(new TipoSemantico(tipo, nombreTipo, arreglo ? 1 : 0));
                porReferencia.add(ref);
            }
        }
        cunoc.compi2.c3d_resistance.semantico.FirmaFuncion firma = new cunoc.compi2.c3d_resistance.semantico.FirmaFuncion(nombre, retorno, tiposParametros, porReferencia, cunoc.compi2.c3d_resistance.semantico.CategoriaSimbolo.FUNCION, null);
        if (contexto.getTablaTipos().registrarFuncion(firma) == null) {
            contexto.reportar("La funcion '" + nombre + "' ya esta declarada con la misma firma", obtenerLinea(ctx), obtenerColumna(ctx));
        }
    }

    private int obtenerLinea(ParserRuleContext ctx) {
        return ctx.start.getLine();
    }

    private int obtenerColumna(ParserRuleContext ctx) {
        return ctx.start.getCharPositionInLine() + 1;
    }

}
