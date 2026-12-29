package cunoc.compi2.c3d_resistance.ast.builders;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.ast.declaracion.Atributo;
import cunoc.compi2.c3d_resistance.ast.declaracion.Clase;
import cunoc.compi2.c3d_resistance.ast.declaracion.ConstructorDecl;
import cunoc.compi2.c3d_resistance.ast.declaracion.Metodo;
import cunoc.compi2.c3d_resistance.ast.declaracion.Parametro;
import cunoc.compi2.c3d_resistance.ast.expresion.Acceso;
import cunoc.compi2.c3d_resistance.ast.expresion.ArregloLiteral;
import cunoc.compi2.c3d_resistance.ast.expresion.Binaria;
import cunoc.compi2.c3d_resistance.ast.expresion.IncrementoPostfijo;
import cunoc.compi2.c3d_resistance.ast.expresion.Literal;
import cunoc.compi2.c3d_resistance.ast.expresion.NuevoArreglo;
import cunoc.compi2.c3d_resistance.ast.expresion.NuevoObjeto;
import cunoc.compi2.c3d_resistance.ast.expresion.SufijoAcceso;
import cunoc.compi2.c3d_resistance.ast.expresion.Ternario;
import cunoc.compi2.c3d_resistance.ast.expresion.Unaria;
import cunoc.compi2.c3d_resistance.ast.programa.Bloque;
import cunoc.compi2.c3d_resistance.ast.programa.Programa;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.FirmaFuncion;
import cunoc.compi2.c3d_resistance.semantico.InfoClase;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;
import cunoc.compi2.c3d_resistance.ast.sentencia.Importacion;
import cunoc.compi2.c3d_resistance.ast.sentencia.Paquete;
import cunoc.compi2.c3d_resistance.ast.sentencia.Asignacion;
import cunoc.compi2.c3d_resistance.ast.sentencia.Caso;
import cunoc.compi2.c3d_resistance.ast.sentencia.Continuar;
import cunoc.compi2.c3d_resistance.ast.sentencia.DeclaracionVariable;
import cunoc.compi2.c3d_resistance.ast.sentencia.Decremento;
import cunoc.compi2.c3d_resistance.ast.sentencia.HacerMientras;
import cunoc.compi2.c3d_resistance.ast.sentencia.Imprimir;
import cunoc.compi2.c3d_resistance.ast.sentencia.Incremento;
import cunoc.compi2.c3d_resistance.ast.sentencia.Leer;
import cunoc.compi2.c3d_resistance.ast.sentencia.Llamada;
import cunoc.compi2.c3d_resistance.ast.sentencia.Mientras;
import cunoc.compi2.c3d_resistance.ast.sentencia.Para;
import cunoc.compi2.c3d_resistance.ast.sentencia.RamaSi;
import cunoc.compi2.c3d_resistance.ast.sentencia.Retorno;
import cunoc.compi2.c3d_resistance.ast.sentencia.Romper;
import cunoc.compi2.c3d_resistance.ast.sentencia.Seleccion;
import cunoc.compi2.c3d_resistance.ast.sentencia.Si;
import cunoc.compi2.lenguajes.zetariano.ZetarianoBaseVisitor;
import cunoc.compi2.lenguajes.zetariano.ZetarianoParser;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;
import org.antlr.v4.runtime.ParserRuleContext;

public class ZetarianoAstBuilder extends ZetarianoBaseVisitor<Nodo> {

    private final ContextoSemantico contexto;

    public ZetarianoAstBuilder() {
        this(null);
    }

    public ZetarianoAstBuilder(ContextoSemantico contexto) {
        this.contexto = contexto;
    }

    @Override
    public Nodo visitPrograma(ZetarianoParser.ProgramaContext ctx) {
        List<Nodo> sentencias = new ArrayList<>();
        if (ctx.paquete() != null) {
            Nodo paquete = visit(ctx.paquete());
            sentencias.add(paquete);
        }
        for (ZetarianoParser.ImportacionContext importacion : ctx.importacion()) {
            Nodo nodoImportacion = visit(importacion);
            sentencias.add(nodoImportacion);
        }
        Nodo clase = visit(ctx.clase());
        sentencias.add(clase);
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Programa(sentencias, linea, columna);
    }

    @Override
    public Nodo visitPaquete(ZetarianoParser.PaqueteContext ctx) {
        String ruta = obtenerNombreCalificado(ctx.nombreCalificado());
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Paquete(ruta, linea, columna);
    }

    @Override
    public Nodo visitImportacion(ZetarianoParser.ImportacionContext ctx) {
        String ruta = obtenerNombreCalificado(ctx.nombreCalificado());
        if (ctx.POR() != null) {
            ruta = ruta + ".*";
        }
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Importacion(ruta, linea, columna);
    }

    @Override
    public Nodo visitClase(ZetarianoParser.ClaseContext ctx) {
        boolean publica = ctx.PUBLIC() != null;
        String nombre = ctx.IDENTIFICADOR(0).getText();
        String superclase = null;
        if (ctx.EXTENDS() != null) {
            superclase = ctx.IDENTIFICADOR(1).getText();
        }
        registrarClase(ctx, nombre, superclase);
        List<Atributo> atributos = new ArrayList<>();
        List<ConstructorDecl> constructores = new ArrayList<>();
        List<Metodo> metodos = new ArrayList<>();
        for (ZetarianoParser.MiembroClaseContext miembro : ctx.miembroClase()) {
            if (miembro.campoAtributo() != null) {
                Atributo atributo = visitCampoAtributo(miembro.campoAtributo());
                atributos.add(atributo);
            } else if (miembro.constructor() != null) {
                ConstructorDecl constructor = visitConstructor(miembro.constructor());
                constructores.add(constructor);
            } else {
                Metodo metodo = visitMetodo(miembro.metodo());
                metodos.add(metodo);
            }
        }
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Clase(publica, nombre, superclase, atributos, constructores, metodos, linea, columna);
    }

    @Override
    public Atributo visitCampoAtributo(ZetarianoParser.CampoAtributoContext ctx) {
        String visibilidad = obtenerVisibilidad(ctx.visibilidad());
        Tipo tipo = obtenerTipo(ctx.tipo());
        String nombreTipo = obtenerNombreTipo(ctx.tipo());
        int dimensiones = contarDimensiones(ctx.dimenArray());
        String nombre = ctx.IDENTIFICADOR().getText();
        Nodo inicializador = null;
        if (ctx.expresion() != null) {
            inicializador = visit(ctx.expresion());
        }
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Atributo(visibilidad, tipo, nombreTipo, dimensiones, nombre, inicializador, linea, columna);
    }

    @Override
    public ConstructorDecl visitConstructor(ZetarianoParser.ConstructorContext ctx) {
        String visibilidad = obtenerVisibilidad(ctx.visibilidad());
        String nombre = ctx.IDENTIFICADOR().getText();
        List<Parametro> parametros = obtenerParametros(ctx.parametros());
        Bloque cuerpo = (Bloque) visit(ctx.bloque());
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new ConstructorDecl(visibilidad, nombre, parametros, cuerpo, linea, columna);
    }

    @Override
    public Metodo visitMetodo(ZetarianoParser.MetodoContext ctx) {
        boolean override = ctx.OVERRIDE() != null;
        String visibilidad = obtenerVisibilidad(ctx.visibilidad());
        Tipo tipoRetorno = Tipo.VOID;
        String nombreTipoRetorno = null;
        int dimensionesRetorno = 0;
        if (ctx.VOID() == null) {
            tipoRetorno = obtenerTipo(ctx.tipo());
            nombreTipoRetorno = obtenerNombreTipo(ctx.tipo());
            dimensionesRetorno = contarDimensiones(ctx.dimenArray());
        }
        String nombre = ctx.IDENTIFICADOR().getText();
        List<Parametro> parametros = obtenerParametros(ctx.parametros());
        Bloque cuerpo = (Bloque) visit(ctx.bloque());
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Metodo(override, visibilidad, tipoRetorno, nombreTipoRetorno, dimensionesRetorno, nombre, parametros, cuerpo, linea, columna);
    }

    @Override
    public Parametro visitParametro(ZetarianoParser.ParametroContext ctx) {
        Tipo tipo = obtenerTipo(ctx.tipo());
        String nombreTipo = obtenerNombreTipo(ctx.tipo());
        boolean esArreglo = ctx.dimenArray() != null;
        String nombre = ctx.IDENTIFICADOR().getText();
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Parametro(linea, columna, nombre, tipo, nombreTipo, false, esArreglo);
    }

    @Override
    public Nodo visitBloque(ZetarianoParser.BloqueContext ctx) {
        List<Nodo> sentencias = new ArrayList<>();
        for (ZetarianoParser.SentenciaContext sentencia : ctx.sentencia()) {
            Nodo nodoSentencia = visit(sentencia);
            sentencias.add(nodoSentencia);
        }
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Bloque(sentencias, linea, columna);
    }

    @Override
    public Nodo visitSentencia(ZetarianoParser.SentenciaContext ctx) {
        if (ctx.declaracionVariable() != null) {
            return visit(ctx.declaracionVariable());
        }
        if (ctx.asignacion() != null) {
            return visit(ctx.asignacion());
        }
        if (ctx.asignacionCompuesta() != null) {
            return visit(ctx.asignacionCompuesta());
        }
        if (ctx.incremento() != null) {
            return visit(ctx.incremento());
        }
        if (ctx.decremento() != null) {
            return visit(ctx.decremento());
        }
        if (ctx.llamada() != null) {
            return visit(ctx.llamada());
        }
        if (ctx.imprimirSentencia() != null) {
            return visit(ctx.imprimirSentencia());
        }
        if (ctx.leerSentencia() != null) {
            return visit(ctx.leerSentencia());
        }
        if (ctx.condicional() != null) {
            return visit(ctx.condicional());
        }
        if (ctx.seleccion() != null) {
            return visit(ctx.seleccion());
        }
        if (ctx.for_() != null) {
            return visit(ctx.for_());
        }
        if (ctx.while_() != null) {
            return visit(ctx.while_());
        }
        if (ctx.doWhile() != null) {
            return visit(ctx.doWhile());
        }
        if (ctx.retorno() != null) {
            return visit(ctx.retorno());
        }
        if (ctx.BREAK() != null) {
            int linea = obtenerLinea(ctx);
            int columna = obtenerColumna(ctx);
            return new Romper(linea, columna);
        }
        if (ctx.CONTINUE() != null) {
            int linea = obtenerLinea(ctx);
            int columna = obtenerColumna(ctx);
            return new Continuar(linea, columna);
        }
        return visit(ctx.bloque());
    }

    @Override
    public Nodo visitImprimirSentencia(ZetarianoParser.ImprimirSentenciaContext ctx) {
        List<Nodo> expresiones = new ArrayList<>();
        expresiones.add(visit(ctx.expresion()));
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Imprimir(expresiones, linea, columna, ctx.PRINTLN() != null);
    }

    @Override
    public Nodo visitLeerSentencia(ZetarianoParser.LeerSentenciaContext ctx) {
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Leer(null, linea, columna);
    }

    @Override
    public Nodo visitDeclaracionVariable(ZetarianoParser.DeclaracionVariableContext ctx) {
        Tipo tipo = obtenerTipo(ctx.tipo());
        String nombreTipo = obtenerNombreTipo(ctx.tipo());
        int dimensiones = contarDimensiones(ctx.dimenArray());
        String nombre = ctx.IDENTIFICADOR().getText();
        Nodo inicializador = null;
        if (ctx.expresion() != null) {
            inicializador = visit(ctx.expresion());
        }
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        List<Nodo> dimensionesLista = new ArrayList<>();
        for (int i = 0; i < dimensiones; i++) {
            Nodo dimension = new Literal(Tipo.NUMERUS, "0", linea, columna);
            dimensionesLista.add(dimension);
        }
        return new DeclaracionVariable(nombre, tipo, nombreTipo, inicializador, linea, columna, dimensionesLista);
    }

    @Override
    public Nodo visitAsignacion(ZetarianoParser.AsignacionContext ctx) {
        Acceso objetivo = construirAcceso(ctx.accesoVariable());
        Nodo valor = visit(ctx.expresion());
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Asignacion(objetivo, valor, linea, columna);
    }

    @Override
    public Nodo visitAsignacionCompuesta(ZetarianoParser.AsignacionCompuestaContext ctx) {
        Acceso objetivo = construirAcceso(ctx.accesoVariable());
        Acceso lectura = construirAcceso(ctx.accesoVariable());
        Nodo valorDerecha = visit(ctx.expresion());
        String operador = obtenerOperadorCompuesto(ctx);
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        Nodo valor = new Binaria(lectura, operador, valorDerecha, linea, columna);
        return new Asignacion(objetivo, valor, linea, columna);
    }

    @Override
    public Nodo visitIncremento(ZetarianoParser.IncrementoContext ctx) {
        Acceso objetivo = construirAcceso(ctx.accesoVariable());
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Incremento(objetivo, linea, columna);
    }

    @Override
    public Nodo visitDecremento(ZetarianoParser.DecrementoContext ctx) {
        Acceso objetivo = construirAcceso(ctx.accesoVariable());
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Decremento(objetivo, linea, columna);
    }

    @Override
    public Nodo visitLlamada(ZetarianoParser.LlamadaContext ctx) {
        Acceso acceso = construirAcceso(ctx.accesoVariable());
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Llamada(acceso, linea, columna);
    }

    @Override
    public Nodo visitRetorno(ZetarianoParser.RetornoContext ctx) {
        Nodo expresion = null;
        if (ctx.expresion() != null) {
            expresion = visit(ctx.expresion());
        }
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Retorno(expresion, linea, columna);
    }

    @Override
    public Nodo visitCondicional(ZetarianoParser.CondicionalContext ctx) {
        Nodo condicion = visit(ctx.expresion());
        Bloque bloqueSi = construirBloqueDeSentencia(ctx.sentencia(0));
        List<RamaSi> ramas = new ArrayList<>();
        if (ctx.ELSE() != null) {
            ZetarianoParser.SentenciaContext sentenciaElse = ctx.sentencia(1);
            aplanarElse(sentenciaElse, ramas);
        }
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Si(condicion, bloqueSi, ramas, linea, columna);
    }

    @Override
    public Nodo visitSeleccion(ZetarianoParser.SeleccionContext ctx) {
        Nodo expresion = visit(ctx.expresion());
        List<Caso> casos = new ArrayList<>();
        for (ZetarianoParser.CasoBloqueContext casoBloque : ctx.casoBloque()) {
            Caso caso = visitCasoBloque(casoBloque);
            casos.add(caso);
        }
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Seleccion(linea, columna, expresion, casos);
    }

    @Override
    public Caso visitCasoBloque(ZetarianoParser.CasoBloqueContext ctx) {
        Nodo valor = null;
        if (ctx.CASE() != null) {
            valor = visit(ctx.expresionOr());
        }
        List<Nodo> sentencias = new ArrayList<>();
        for (ZetarianoParser.SentenciaContext sentencia : ctx.sentencia()) {
            Nodo nodoSentencia = visit(sentencia);
            sentencias.add(nodoSentencia);
        }
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        Bloque bloque = new Bloque(sentencias, linea, columna);
        return new Caso(valor, bloque, linea, columna);
    }

    @Override
    public Nodo visitFor(ZetarianoParser.ForContext ctx) {
        Nodo inicializador = null;
        if (ctx.forInit() != null) {
            inicializador = visit(ctx.forInit());
        }
        Nodo condicion = null;
        if (ctx.expresion() != null) {
            condicion = visit(ctx.expresion());
        }
        Nodo paso = null;
        if (ctx.forUpdate() != null) {
            paso = visit(ctx.forUpdate());
        }
        Bloque bloque = construirBloqueDeSentencia(ctx.sentencia());
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Para(inicializador, condicion, paso, bloque, linea, columna);
    }

    @Override
    public Nodo visitForInit(ZetarianoParser.ForInitContext ctx) {
        if (ctx.tipo() != null) {
            Tipo tipo = obtenerTipo(ctx.tipo());
            String nombreTipo = obtenerNombreTipo(ctx.tipo());
            int dimensiones = contarDimensiones(ctx.dimenArray());
            String nombre = ctx.IDENTIFICADOR().getText();
            Nodo inicializador = visit(ctx.expresion());
            int linea = obtenerLinea(ctx);
            int columna = obtenerColumna(ctx);
            List<Nodo> dimensionesLista = new ArrayList<>();
            for (int i = 0; i < dimensiones; i++) {
                Nodo dimension = new Literal(Tipo.NUMERUS, "0", linea, columna);
                dimensionesLista.add(dimension);
            }
            return new DeclaracionVariable(nombre, tipo, nombreTipo, inicializador, linea, columna, dimensionesLista);
        }
        Acceso objetivo = construirAcceso(ctx.accesoVariable());
        Nodo valor = visit(ctx.expresion());
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Asignacion(objetivo, valor, linea, columna);
    }

    @Override
    public Nodo visitForUpdate(ZetarianoParser.ForUpdateContext ctx) {
        Acceso objetivo = construirAcceso(ctx.accesoVariable());
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        if (ctx.INCREMENTO() != null) {
            return new Incremento(objetivo, linea, columna);
        }
        if (ctx.DECREMENTO() != null) {
            return new Decremento(objetivo, linea, columna);
        }
        if (ctx.ASIGNACION() != null) {
            Nodo valor = visit(ctx.expresion());
            return new Asignacion(objetivo, valor, linea, columna);
        }
        Acceso lectura = construirAcceso(ctx.accesoVariable());
        Nodo valorDerecha = visit(ctx.expresion());
        String operador = obtenerOperadorCompuestoFor(ctx);
        Nodo valor = new Binaria(lectura, operador, valorDerecha, linea, columna);
        return new Asignacion(objetivo, valor, linea, columna);
    }

    @Override
    public Nodo visitWhile(ZetarianoParser.WhileContext ctx) {
        Nodo condicion = visit(ctx.expresion());
        Bloque bloque = construirBloqueDeSentencia(ctx.sentencia());
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Mientras(condicion, bloque, linea, columna);
    }

    @Override
    public Nodo visitDoWhile(ZetarianoParser.DoWhileContext ctx) {
        Bloque bloque = construirBloqueDeSentencia(ctx.sentencia());
        Nodo condicion = visit(ctx.expresion());
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new HacerMientras(bloque, condicion, linea, columna);
    }

    @Override
    public Nodo visitExpresion(ZetarianoParser.ExpresionContext ctx) {
        Nodo base = visit(ctx.expresionOr());
        if (ctx.INTERROGACION() != null) {
            Nodo verdadero = visit(ctx.expresion(0));
            Nodo falso = visit(ctx.expresion(1));
            int linea = obtenerLinea(ctx);
            int columna = obtenerColumna(ctx);
            return new Ternario(base, verdadero, falso, linea, columna);
        }
        return base;
    }

    @Override
    public Nodo visitExpresionOr(ZetarianoParser.ExpresionOrContext ctx) {
        return construirOperacionBinaria(ctx.expresionAnd(), i -> ctx.OR(i - 1).getText(), ctx);
    }

    @Override
    public Nodo visitExpresionAnd(ZetarianoParser.ExpresionAndContext ctx) {
        return construirOperacionBinaria(ctx.expresionIgualdad(), i -> ctx.AND(i - 1).getText(), ctx);
    }

    @Override
    public Nodo visitExpresionIgualdad(ZetarianoParser.ExpresionIgualdadContext ctx) {
        return construirOperacionBinaria(ctx.expresionRelacional(), i -> ctx.getChild(2 * i - 1).getText(), ctx);
    }

    @Override
    public Nodo visitExpresionRelacional(ZetarianoParser.ExpresionRelacionalContext ctx) {
        return construirOperacionBinaria(ctx.expresionAditiva(), i -> ctx.getChild(2 * i - 1).getText(), ctx);
    }

    @Override
    public Nodo visitExpresionAditiva(ZetarianoParser.ExpresionAditivaContext ctx) {
        return construirOperacionBinaria(ctx.expresionMultiplicativa(), i -> ctx.getChild(2 * i - 1).getText(), ctx);
    }

    @Override
    public Nodo visitExpresionMultiplicativa(ZetarianoParser.ExpresionMultiplicativaContext ctx) {
        return construirOperacionBinaria(ctx.expresionUnaria(), i -> ctx.getChild(2 * i - 1).getText(), ctx);
    }

    @Override
    public Nodo visitExpresionUnaria(ZetarianoParser.ExpresionUnariaContext ctx) {
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        if (ctx.NEGACION() != null) {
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
    public Nodo visitAccesoVariable(ZetarianoParser.AccesoVariableContext ctx) {
        String nombre = obtenerNombreBase(ctx.baseAcceso());
        List<SufijoAcceso> sufijos = new ArrayList<>();
        for (ZetarianoParser.SufijoAccesoContext sufijo : ctx.sufijoAcceso()) {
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
    public Nodo visitFactor(ZetarianoParser.FactorContext ctx) {
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        if (ctx.NEW() != null) {
            return construirNew(ctx, linea, columna);
        }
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
        if (ctx.TRUE() != null) {
            return new Literal(Tipo.BOOL, "true", linea, columna);
        }
        if (ctx.FALSE() != null) {
            return new Literal(Tipo.BOOL, "false", linea, columna);
        }
        if (ctx.NULL() != null) {
            return new Literal(Tipo.NULO, "null", linea, columna);
        }
        if (ctx.accesoVariable() != null) {
            if (ctx.INCREMENTO() != null) {
                Acceso objetivo = construirAcceso(ctx.accesoVariable());
                return new IncrementoPostfijo(objetivo, true, linea, columna);
            }
            if (ctx.DECREMENTO() != null) {
                Acceso objetivo = construirAcceso(ctx.accesoVariable());
                return new IncrementoPostfijo(objetivo, false, linea, columna);
            }
            return visit(ctx.accesoVariable());
        }
        if (ctx.READLN() != null) {
            return new Leer(null, linea, columna);
        }
        if (ctx.literalArreglo() != null) {
            return visit(ctx.literalArreglo());
        }
        return visit(ctx.expresion(0));
    }

    @Override
    public Nodo visitLiteralArreglo(ZetarianoParser.LiteralArregloContext ctx) {
        List<Nodo> valores = new ArrayList<>();
        for (ZetarianoParser.ExpresionContext expresion : ctx.expresion()) {
            Nodo valor = visit(expresion);
            valores.add(valor);
        }
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new ArregloLiteral(valores, linea, columna);
    }

    private Nodo construirNew(ZetarianoParser.FactorContext ctx, int linea, int columna) {
        if (ctx.PAREN_IZQ() != null) {
            String nombreClase = ctx.IDENTIFICADOR().getText();
            List<Nodo> argumentos = obtenerArgumentos(ctx.argumentos());
            return new NuevoObjeto(nombreClase, argumentos, linea, columna);
        }
        Tipo tipoElemento;
        String nombreTipo = null;
        if (ctx.tipoPrimitivo() != null) {
            tipoElemento = Tipo.fromZetariano(ctx.tipoPrimitivo().getText());
        } else {
            tipoElemento = Tipo.STRUCT;
            nombreTipo = ctx.IDENTIFICADOR().getText();
        }
        List<Nodo> dimensiones = new ArrayList<>();
        for (ZetarianoParser.ExpresionContext expresion : ctx.expresion()) {
            Nodo dimension = visit(expresion);
            dimensiones.add(dimension);
        }
        return new NuevoArreglo(tipoElemento, nombreTipo, dimensiones, linea, columna);
    }

    private void aplanarElse(ZetarianoParser.SentenciaContext sentenciaElse, List<RamaSi> ramas) {
        if (sentenciaElse.condicional() != null) {
            ZetarianoParser.CondicionalContext condicionalAnidado = sentenciaElse.condicional();
            Nodo condicionRama = visit(condicionalAnidado.expresion());
            Bloque bloqueRama = construirBloqueDeSentencia(condicionalAnidado.sentencia(0));
            int lineaRama = obtenerLinea(condicionalAnidado);
            int columnaRama = obtenerColumna(condicionalAnidado);
            RamaSi rama = new RamaSi(condicionRama, bloqueRama, lineaRama, columnaRama);
            ramas.add(rama);
            if (condicionalAnidado.ELSE() != null) {
                ZetarianoParser.SentenciaContext siguiente = condicionalAnidado.sentencia(1);
                aplanarElse(siguiente, ramas);
            }
            return;
        }
        Bloque bloqueContrario = construirBloqueDeSentencia(sentenciaElse);
        int lineaContrario = obtenerLinea(sentenciaElse);
        int columnaContrario = obtenerColumna(sentenciaElse);
        RamaSi rama = new RamaSi(null, bloqueContrario, lineaContrario, columnaContrario);
        ramas.add(rama);
    }

    private Bloque construirBloqueDeSentencia(ZetarianoParser.SentenciaContext sentenciaCtx) {
        if (sentenciaCtx.bloque() != null) {
            return (Bloque) visit(sentenciaCtx.bloque());
        }
        List<Nodo> sentencias = new ArrayList<>();
        Nodo nodoSentencia = visit(sentenciaCtx);
        sentencias.add(nodoSentencia);
        int linea = obtenerLinea(sentenciaCtx);
        int columna = obtenerColumna(sentenciaCtx);
        return new Bloque(sentencias, linea, columna);
    }

    private String obtenerNombreCalificado(ZetarianoParser.NombreCalificadoContext ctx) {
        StringBuilder ruta = new StringBuilder();
        for (int i = 0; i < ctx.IDENTIFICADOR().size(); i++) {
            if (i > 0) {
                ruta.append(".");
            }
            ruta.append(ctx.IDENTIFICADOR(i).getText());
        }
        return ruta.toString();
    }

    private String obtenerVisibilidad(ZetarianoParser.VisibilidadContext ctx) {
        if (ctx == null) {
            return "default";
        }
        if (ctx.PUBLIC() != null) {
            return "public";
        }
        if (ctx.PRIVATE() != null) {
            return "private";
        }
        return "protected";
    }

    private List<Parametro> obtenerParametros(ZetarianoParser.ParametrosContext ctx) {
        List<Parametro> parametros = new ArrayList<>();
        if (ctx != null) {
            for (ZetarianoParser.ParametroContext parametro : ctx.parametro()) {
                Parametro nodoParametro = visitParametro(parametro);
                parametros.add(nodoParametro);
            }
        }
        return parametros;
    }

    private int contarDimensiones(ZetarianoParser.DimenArrayContext ctx) {
        if (ctx == null) {
            return 0;
        }
        return ctx.CORCHETE_IZQ().size();
    }

    private Tipo obtenerTipo(ZetarianoParser.TipoContext ctx) {
        if (ctx.tipoPrimitivo() != null) {
            return Tipo.fromZetariano(ctx.tipoPrimitivo().getText());
        }
        return Tipo.STRUCT;
    }

    private String obtenerNombreTipo(ZetarianoParser.TipoContext ctx) {
        if (ctx.tipoPrimitivo() != null) {
            return null;
        }
        return ctx.IDENTIFICADOR().getText();
    }

    private String obtenerNombreBase(ZetarianoParser.BaseAccesoContext ctx) {
        if (ctx.THIS() != null) {
            return "this";
        }
        if (ctx.SUPER() != null) {
            return "super";
        }
        return ctx.IDENTIFICADOR().getText();
    }

    private Acceso construirAcceso(ZetarianoParser.AccesoVariableContext ctx) {
        return (Acceso) visit(ctx);
    }

    private String obtenerOperadorCompuesto(ZetarianoParser.AsignacionCompuestaContext ctx) {
        if (ctx.MAS_ASIGNA() != null) {
            return "+";
        }
        if (ctx.MENOS_ASIGNA() != null) {
            return "-";
        }
        return "*";
    }

    private String obtenerOperadorCompuestoFor(ZetarianoParser.ForUpdateContext ctx) {
        if (ctx.MAS_ASIGNA() != null) {
            return "+";
        }
        if (ctx.MENOS_ASIGNA() != null) {
            return "-";
        }
        return "*";
    }

    private Nodo construirOperacionBinaria(List<? extends ParserRuleContext> operandos, IntFunction<String> operadorEn, ParserRuleContext ctx) {
        Nodo izquierda = visit(operandos.get(0));
        for (int i = 1; i < operandos.size(); i++) {
            String operador = operadorEn.apply(i);
            Nodo derecha = visit(operandos.get(i));
            int linea = obtenerLinea(ctx);
            int columna = obtenerColumna(ctx);
            izquierda = new Binaria(izquierda, operador, derecha, linea, columna);
        }
        return izquierda;
    }

    private List<Nodo> obtenerArgumentos(ZetarianoParser.ArgumentosContext ctx) {
        List<Nodo> argumentos = new ArrayList<>();
        if (ctx != null) {
            for (ZetarianoParser.ExpresionContext expresion : ctx.expresion()) {
                Nodo nodoExpresion = visit(expresion);
                argumentos.add(nodoExpresion);
            }
        }
        return argumentos;
    }

    private void registrarClase(ZetarianoParser.ClaseContext ctx, String nombre, String superclase) {
        if (contexto == null) {
            return;
        }
        InfoClase info = new InfoClase(nombre, superclase);
        if (!contexto.getTablaTipos().registrarClase(info)) {
            contexto.reportar("La clase '" + nombre + "' ya esta declarada", obtenerLinea(ctx), obtenerColumna(ctx));
            return;
        }
        for (ZetarianoParser.MiembroClaseContext miembro : ctx.miembroClase()) {
            if (miembro.campoAtributo() != null) {
                registrarAtributo(miembro.campoAtributo(), info);
            } else if (miembro.constructor() != null) {
                registrarConstructor(miembro.constructor(), info);
            } else if (miembro.metodo() != null) {
                registrarMetodo(miembro.metodo(), info);
            }
        }
    }

    private void registrarAtributo(ZetarianoParser.CampoAtributoContext ctx, InfoClase info) {
        String nombreAtributo = ctx.IDENTIFICADOR().getText();
        Tipo tipo = obtenerTipo(ctx.tipo());
        String nombreTipo = obtenerNombreTipo(ctx.tipo());
        int dimensiones = contarDimensiones(ctx.dimenArray());
        TipoSemantico tipoAtributo = new TipoSemantico(tipo, nombreTipo, dimensiones);
        if (!info.agregarAtributo(nombreAtributo, tipoAtributo)) {
            contexto.reportar("El atributo '" + nombreAtributo + "' ya existe en la clase '" + info.getNombre() + "'", obtenerLinea(ctx), obtenerColumna(ctx));
        }
    }

    private void registrarMetodo(ZetarianoParser.MetodoContext ctx, InfoClase info) {
        String nombreMetodo = ctx.IDENTIFICADOR().getText();
        if (contexto.esNombreReservado(nombreMetodo)) {
            contexto.reportar("El nombre '" + nombreMetodo + "' es reservado", obtenerLinea(ctx), obtenerColumna(ctx));
            return;
        }
        Tipo tipoRetorno = Tipo.VOID;
        String nombreTipoRetorno = null;
        int dimensionesRetorno = 0;
        if (ctx.VOID() == null) {
            tipoRetorno = obtenerTipo(ctx.tipo());
            nombreTipoRetorno = obtenerNombreTipo(ctx.tipo());
            dimensionesRetorno = contarDimensiones(ctx.dimenArray());
        }
        List<TipoSemantico> tiposParametros = new ArrayList<>();
        List<Boolean> porReferencia = new ArrayList<>();
        if (ctx.parametros() != null) {
            for (ZetarianoParser.ParametroContext parametro : ctx.parametros().parametro()) {
                Tipo tipo = obtenerTipo(parametro.tipo());
                String nombreTipo = obtenerNombreTipo(parametro.tipo());
                boolean arreglo = parametro.dimenArray() != null;
                tiposParametros.add(new TipoSemantico(tipo, nombreTipo, arreglo ? 1 : 0));
                porReferencia.add(false);
            }
        }
        FirmaFuncion firma = new FirmaFuncion(nombreMetodo, new TipoSemantico(tipoRetorno, nombreTipoRetorno, dimensionesRetorno), tiposParametros, porReferencia, cunoc.compi2.c3d_resistance.semantico.CategoriaSimbolo.METODO, info.getNombre());
        if (info.agregarMetodo(firma) == null) {
            contexto.reportar("El metodo '" + nombreMetodo + "' ya esta declarado con la misma firma", obtenerLinea(ctx), obtenerColumna(ctx));
        }
    }

    private void registrarConstructor(ZetarianoParser.ConstructorContext ctx, InfoClase info) {
        String nombreConstructor = ctx.IDENTIFICADOR().getText();
        if (!nombreConstructor.equals(info.getNombre())) {
            contexto.reportar("El constructor debe tener el nombre de la clase '" + info.getNombre() + "'", obtenerLinea(ctx), obtenerColumna(ctx));
            return;
        }
        List<TipoSemantico> tiposParametros = new ArrayList<>();
        List<Boolean> porReferencia = new ArrayList<>();
        if (ctx.parametros() != null) {
            for (ZetarianoParser.ParametroContext parametro : ctx.parametros().parametro()) {
                Tipo tipo = obtenerTipo(parametro.tipo());
                String nombreTipo = obtenerNombreTipo(parametro.tipo());
                boolean arreglo = parametro.dimenArray() != null;
                tiposParametros.add(new TipoSemantico(tipo, nombreTipo, arreglo ? 1 : 0));
                porReferencia.add(false);
            }
        }
        FirmaFuncion firma = new FirmaFuncion(info.getNombre(), TipoSemantico.struct(info.getNombre()), tiposParametros, porReferencia, cunoc.compi2.c3d_resistance.semantico.CategoriaSimbolo.CONSTRUCTOR, info.getNombre());
        if (info.agregarConstructor(firma) == null) {
            contexto.reportar("El constructor ya esta declarado con la misma firma", obtenerLinea(ctx), obtenerColumna(ctx));
        }
    }

    private int obtenerLinea(ParserRuleContext ctx) {
        return ctx.getStart().getLine();
    }

    private int obtenerColumna(ParserRuleContext ctx) {
        return ctx.getStart().getCharPositionInLine() + 1;
    }
}
