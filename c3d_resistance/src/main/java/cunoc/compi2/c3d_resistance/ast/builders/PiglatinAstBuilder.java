package cunoc.compi2.c3d_resistance.ast.builders;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.ast.expresion.Acceso;
import cunoc.compi2.c3d_resistance.ast.expresion.ArregloLiteral;
import cunoc.compi2.c3d_resistance.ast.expresion.Binaria;
import cunoc.compi2.c3d_resistance.ast.expresion.Literal;
import cunoc.compi2.c3d_resistance.ast.expresion.LiteralEstructura;
import cunoc.compi2.c3d_resistance.ast.expresion.NuevoObjeto;
import cunoc.compi2.c3d_resistance.ast.expresion.SufijoAcceso;
import cunoc.compi2.c3d_resistance.ast.expresion.Ternario;
import cunoc.compi2.c3d_resistance.ast.expresion.Unaria;
import cunoc.compi2.c3d_resistance.ast.programa.Bloque;
import cunoc.compi2.c3d_resistance.ast.programa.Programa;
import cunoc.compi2.c3d_resistance.ast.sentencia.Asignacion;
import cunoc.compi2.c3d_resistance.ast.sentencia.Continuar;
import cunoc.compi2.c3d_resistance.ast.sentencia.DeclaracionArreglo;
import cunoc.compi2.c3d_resistance.ast.sentencia.DeclaracionVariable;
import cunoc.compi2.c3d_resistance.ast.sentencia.Decremento;
import cunoc.compi2.c3d_resistance.ast.sentencia.HacerMientras;
import cunoc.compi2.c3d_resistance.ast.sentencia.Importacion;
import cunoc.compi2.c3d_resistance.ast.sentencia.Imprimir;
import cunoc.compi2.c3d_resistance.ast.sentencia.Incremento;
import cunoc.compi2.c3d_resistance.ast.sentencia.Leer;
import cunoc.compi2.c3d_resistance.ast.sentencia.Llamada;
import cunoc.compi2.c3d_resistance.ast.sentencia.Mientras;
import cunoc.compi2.c3d_resistance.ast.sentencia.Para;
import cunoc.compi2.c3d_resistance.ast.sentencia.RamaSi;
import cunoc.compi2.c3d_resistance.ast.sentencia.Romper;
import cunoc.compi2.c3d_resistance.ast.sentencia.Si;
import cunoc.compi2.lenguajes.piglatin.PiglatinBaseVisitor;
import cunoc.compi2.lenguajes.piglatin.PiglatinParser;
import java.util.ArrayList;
import java.util.List;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.tree.TerminalNode;

public class PiglatinAstBuilder extends PiglatinBaseVisitor<Nodo> {

    @Override
    public Nodo visitPrograma(PiglatinParser.ProgramaContext ctx) {
        List<Nodo> sentencias = new ArrayList<>();
        for (PiglatinParser.ImportacionContext importacion : ctx.importacion()) {
            Nodo nodoImportacion = visit(importacion);
            sentencias.add(nodoImportacion);
        }
        if (ctx.seccionVariables() != null) {
            for (PiglatinParser.DeclaracionContext declaracion : ctx.seccionVariables().declaracion()) {
                Nodo nodoDeclaracion = visit(declaracion);
                sentencias.add(nodoDeclaracion);
            }
        }
        if (ctx.seccionPrincipal() != null) {
            for (PiglatinParser.SentenciaContext sentencia : ctx.seccionPrincipal().sentencia()) {
                Nodo nodoSentencia = visit(sentencia);
                sentencias.add(nodoSentencia);
            }
        }
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Programa(sentencias, linea, columna);
    }

    @Override
    public Nodo visitImportacion(PiglatinParser.ImportacionContext ctx) {
        StringBuilder ruta = new StringBuilder();
        List<TerminalNode> identificadores = ctx.rutaArchivo().IDENTIFICADOR();
        for (int i = 0; i < identificadores.size(); i++) {
            if (i > 0) {
                ruta.append(".");
            }
            ruta.append(identificadores.get(i).getText());
        }
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Importacion(ruta.toString(), linea, columna);
    }

    @Override
    public Nodo visitDeclaracion(PiglatinParser.DeclaracionContext ctx) {
        if (ctx.declaracionVariable() != null) {
            return visit(ctx.declaracionVariable());
        }
        return visit(ctx.declaracionArreglo());
    }

    @Override
    public Nodo visitDeclaracionVariable(PiglatinParser.DeclaracionVariableContext ctx) {
        String nombre = ctx.IDENTIFICADOR(0).getText();
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);

        if (ctx.tipoPrimitivo() != null) {
            Tipo tipo = Tipo.fromPigLatin(ctx.tipoPrimitivo().getText());
            Nodo inicializador = visit(ctx.expresion());
            return new DeclaracionVariable(nombre, tipo, null, inicializador, linea, columna);
        }

        if (ctx.NOVUS() != null) {
            String nombreClase = ctx.IDENTIFICADOR(1).getText();
            String nombreTipo = nombreClase;
            if (ctx.IDENTIFICADOR().size() > 2) {
                nombreTipo = ctx.IDENTIFICADOR(2).getText();
            }
            List<Nodo> argumentos = obtenerArgumentos(ctx.argumentos());
            Nodo inicializador = new NuevoObjeto(nombreClase, argumentos, linea, columna);
            return new DeclaracionVariable(nombre, Tipo.STRUCT, nombreTipo, inicializador, linea, columna);
        }

        if (ctx.NULL() != null) {
            String nombreTipo = ctx.IDENTIFICADOR(1).getText();
            Nodo inicializador = new Literal(Tipo.NULO, "null", linea, columna);
            return new DeclaracionVariable(nombre, Tipo.STRUCT, nombreTipo, inicializador, linea, columna);
        }

        if (ctx.literalLlaves() != null) {
            String nombreTipo = ctx.IDENTIFICADOR(1).getText();
            List<Nodo> valores = obtenerValoresLiteralLlaves(ctx.literalLlaves());
            Nodo inicializador = new LiteralEstructura(valores, nombreTipo, linea, columna);
            return new DeclaracionVariable(nombre, Tipo.STRUCT, nombreTipo, inicializador, linea, columna);
        }

        String nombreTipo = ctx.IDENTIFICADOR(1).getText();
        return new DeclaracionVariable(nombre, Tipo.STRUCT, nombreTipo, null, linea, columna);
    }

    @Override
    public Nodo visitDeclaracionArreglo(PiglatinParser.DeclaracionArregloContext ctx) {
        String nombre = ctx.IDENTIFICADOR().getText();
        int tamano = Integer.parseInt(ctx.NUMERO().getText());
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);

        Tipo tipoElemento;
        String nombreTipo = null;
        if (ctx.tipo().tipoPrimitivo() != null) {
            tipoElemento = Tipo.fromPigLatin(ctx.tipo().tipoPrimitivo().getText());
        } else {
            tipoElemento = Tipo.STRUCT;
            nombreTipo = ctx.tipo().IDENTIFICADOR().getText();
        }

        List<Nodo> inicializadores = new ArrayList<>();
        if (ctx.literalLlaves() != null) {
            inicializadores = obtenerValoresLiteralLlaves(ctx.literalLlaves());
        }

        return new DeclaracionArreglo(nombre, tamano, tipoElemento, nombreTipo, inicializadores, linea, columna);
    }

    @Override
    public Nodo visitLiteralLlaves(PiglatinParser.LiteralLlavesContext ctx) {
        List<Nodo> valores = obtenerValoresLiteralLlaves(ctx);
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new ArregloLiteral(valores, linea, columna);
    }

    @Override
    public Nodo visitSentencia(PiglatinParser.SentenciaContext ctx) {
        if (ctx.declaracion() != null) {
            return visit(ctx.declaracion());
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
        if (ctx.condicional() != null) {
            return visit(ctx.condicional());
        }
        if (ctx.ciclo() != null) {
            return visit(ctx.ciclo());
        }
        if (ctx.perge() != null) {
            return visit(ctx.perge());
        }
        if (ctx.interrumpe() != null) {
            return visit(ctx.interrumpe());
        }
        if (ctx.llamada() != null) {
            return visit(ctx.llamada());
        }
        if (ctx.leer() != null) {
            return visit(ctx.leer());
        }
        return visit(ctx.imprimir());
    }

    @Override
    public Nodo visitAsignacion(PiglatinParser.AsignacionContext ctx) {
        Acceso objetivo = (Acceso) visit(ctx.accesoVariable());
        Nodo valor = visit(ctx.expresion());
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Asignacion(objetivo, valor, linea, columna);
    }

    @Override
    public Nodo visitAsignacionCompuesta(PiglatinParser.AsignacionCompuestaContext ctx) {
        Acceso objetivo = (Acceso) visit(ctx.accesoVariable());
        Acceso lectura = (Acceso) visit(ctx.accesoVariable());
        Nodo valorDerecha = visit(ctx.expresion());
        String operador = obtenerOperadorCompuesto(ctx);
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        Nodo valor = new Binaria(lectura, operador, valorDerecha, linea, columna);
        return new Asignacion(objetivo, valor, linea, columna);
    }

    @Override
    public Nodo visitIncremento(PiglatinParser.IncrementoContext ctx) {
        Acceso objetivo = (Acceso) visit(ctx.accesoVariable());
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Incremento(objetivo, linea, columna);
    }

    @Override
    public Nodo visitDecremento(PiglatinParser.DecrementoContext ctx) {
        Acceso objetivo = (Acceso) visit(ctx.accesoVariable());
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Decremento(objetivo, linea, columna);
    }

    @Override
    public Nodo visitLlamada(PiglatinParser.LlamadaContext ctx) {
        Acceso acceso = (Acceso) visit(ctx.accesoVariable());
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Llamada(acceso, linea, columna);
    }

    @Override
    public Nodo visitLeer(PiglatinParser.LeerContext ctx) {
        Acceso objetivo = null;
        if (ctx.accesoVariable() != null) {
            objetivo = (Acceso) visit(ctx.accesoVariable());
        }
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Leer(objetivo, linea, columna);
    }

    @Override
    public Nodo visitImprimir(PiglatinParser.ImprimirContext ctx) {
        List<Nodo> expresiones = new ArrayList<>();
        for (PiglatinParser.ExpresionContext expresion : ctx.expresion()) {
            Nodo nodoExpresion = visit(expresion);
            expresiones.add(nodoExpresion);
        }
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Imprimir(expresiones, linea, columna);
    }

    @Override
    public Nodo visitPerge(PiglatinParser.PergeContext ctx) {
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Continuar(linea, columna);
    }

    @Override
    public Nodo visitInterrumpe(PiglatinParser.InterrumpeContext ctx) {
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Romper(linea, columna);
    }

    @Override
    public Nodo visitCondicional(PiglatinParser.CondicionalContext ctx) {
        List<PiglatinParser.ExpresionContext> condiciones = ctx.expresion();
        List<PiglatinParser.CuerpoBloqueContext> bloques = ctx.cuerpoBloque();
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);

        Nodo condicionSi = visit(condiciones.getFirst());
        Bloque bloqueSi = (Bloque) visit(bloques.getFirst());

        List<RamaSi> ramas = new ArrayList<>();
        for (int i = 1; i < bloques.size(); i++) {
            Bloque bloqueRama = (Bloque) visit(bloques.get(i));
            Nodo condicionRama = null;
            if (i < condiciones.size()) {
                condicionRama = visit(condiciones.get(i));
            }
            RamaSi rama = new RamaSi(condicionRama, bloqueRama, linea, columna);
            ramas.add(rama);
        }

        return new Si(condicionSi, bloqueSi, ramas, linea, columna);
    }

    @Override
    public Nodo visitCuerpoBloque(PiglatinParser.CuerpoBloqueContext ctx) {
        List<Nodo> sentencias = new ArrayList<>();
        for (PiglatinParser.SentenciaContext sentencia : ctx.sentencia()) {
            Nodo nodoSentencia = visit(sentencia);
            sentencias.add(nodoSentencia);
        }
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Bloque(sentencias, linea, columna);
    }

    @Override
    public Nodo visitCiclo(PiglatinParser.CicloContext ctx) {
        if (ctx.dum() != null) {
            return visit(ctx.dum());
        }
        if (ctx.facere() != null) {
            return visit(ctx.facere());
        }
        return visit(ctx.per());
    }

    @Override
    public Nodo visitDum(PiglatinParser.DumContext ctx) {
        Nodo condicion = visit(ctx.expresion());
        Bloque bloque = (Bloque) visit(ctx.cuerpoBloque());
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Mientras(condicion, bloque, linea, columna);
    }

    @Override
    public Nodo visitFacere(PiglatinParser.FacereContext ctx) {
        Bloque bloque = (Bloque) visit(ctx.cuerpoBloque());
        Nodo condicion = visit(ctx.expresion());
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new HacerMientras(bloque, condicion, linea, columna);
    }

    @Override
    public Nodo visitPer(PiglatinParser.PerContext ctx) {
        Nodo inicializador = visit(ctx.inicializadorCiclo());
        Nodo condicion = visit(ctx.expresion());
        Nodo paso = visit(ctx.pasoCiclo());
        Bloque bloque = (Bloque) visit(ctx.cuerpoBloque());
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Para(inicializador, condicion, paso, bloque, linea, columna);
    }

    @Override
    public Nodo visitInicializadorCiclo(PiglatinParser.InicializadorCicloContext ctx) {
        String nombre = ctx.IDENTIFICADOR().getText();
        Tipo tipo = Tipo.fromPigLatin(ctx.tipoPrimitivo().getText());
        Nodo inicializador = visit(ctx.expresion());
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new DeclaracionVariable(nombre, tipo, null, inicializador, linea, columna);
    }

    @Override
    public Nodo visitPasoCiclo(PiglatinParser.PasoCicloContext ctx) {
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
    public Nodo visitExpresion(PiglatinParser.ExpresionContext ctx) {
        Nodo base = visit(ctx.expresionOr());
        if (ctx.INTERROGACION() == null) {
            return base;
        }
        Nodo verdadero = visit(ctx.expresion(0));
        Nodo falso = visit(ctx.expresion(1));
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        return new Ternario(base, verdadero, falso, linea, columna);
    }

    @Override
    public Nodo visitExpresionOr(PiglatinParser.ExpresionOrContext ctx) {
        Nodo izquierda = visit(ctx.expresionAnd(0));
        for (int i = 1; i < ctx.expresionAnd().size(); i++) {
            String operador = ctx.OR(i - 1).getText();
            Nodo derecha = visit(ctx.expresionAnd(i));
            int linea = obtenerLinea(ctx);
            int columna = obtenerColumna(ctx);
            izquierda = new Binaria(izquierda, operador, derecha, linea, columna);
        }
        return izquierda;
    }

    @Override
    public Nodo visitExpresionAnd(PiglatinParser.ExpresionAndContext ctx) {
        Nodo izquierda = visit(ctx.expresionIgualdad(0));
        for (int i = 1; i < ctx.expresionIgualdad().size(); i++) {
            String operador = ctx.AND(i - 1).getText();
            Nodo derecha = visit(ctx.expresionIgualdad(i));
            int linea = obtenerLinea(ctx);
            int columna = obtenerColumna(ctx);
            izquierda = new Binaria(izquierda, operador, derecha, linea, columna);
        }
        return izquierda;
    }

    @Override
    public Nodo visitExpresionIgualdad(PiglatinParser.ExpresionIgualdadContext ctx) {
        Nodo izquierda = visit(ctx.expresionRelacional(0));
        for (int i = 1; i < ctx.expresionRelacional().size(); i++) {
            String operador = ctx.getChild(2 * i - 1).getText();
            Nodo derecha = visit(ctx.expresionRelacional(i));
            int linea = obtenerLinea(ctx);
            int columna = obtenerColumna(ctx);
            izquierda = new Binaria(izquierda, operador, derecha, linea, columna);
        }
        return izquierda;
    }

    @Override
    public Nodo visitExpresionRelacional(PiglatinParser.ExpresionRelacionalContext ctx) {
        Nodo izquierda = visit(ctx.expresionAditiva(0));
        for (int i = 1; i < ctx.expresionAditiva().size(); i++) {
            String operador = ctx.getChild(2 * i - 1).getText();
            Nodo derecha = visit(ctx.expresionAditiva(i));
            int linea = obtenerLinea(ctx);
            int columna = obtenerColumna(ctx);
            izquierda = new Binaria(izquierda, operador, derecha, linea, columna);
        }
        return izquierda;
    }

    @Override
    public Nodo visitExpresionAditiva(PiglatinParser.ExpresionAditivaContext ctx) {
        Nodo izquierda = visit(ctx.expresionMultiplicativa(0));
        for (int i = 1; i < ctx.expresionMultiplicativa().size(); i++) {
            String operador = ctx.getChild(2 * i - 1).getText();
            Nodo derecha = visit(ctx.expresionMultiplicativa(i));
            int linea = obtenerLinea(ctx);
            int columna = obtenerColumna(ctx);
            izquierda = new Binaria(izquierda, operador, derecha, linea, columna);
        }
        return izquierda;
    }

    @Override
    public Nodo visitExpresionMultiplicativa(PiglatinParser.ExpresionMultiplicativaContext ctx) {
        Nodo izquierda = visit(ctx.expresionUnaria(0));
        for (int i = 1; i < ctx.expresionUnaria().size(); i++) {
            String operador = ctx.getChild(2 * i - 1).getText();
            Nodo derecha = visit(ctx.expresionUnaria(i));
            int linea = obtenerLinea(ctx);
            int columna = obtenerColumna(ctx);
            izquierda = new Binaria(izquierda, operador, derecha, linea, columna);
        }
        return izquierda;
    }

    @Override
    public Nodo visitExpresionUnaria(PiglatinParser.ExpresionUnariaContext ctx) {
        int linea = obtenerLinea(ctx);
        int columna = obtenerColumna(ctx);
        if (ctx.NON() != null) {
            Nodo expresion = visit(ctx.expresionUnaria());
            return new Unaria("non", expresion, linea, columna);
        }
        if (ctx.NEGACION() != null) {
            Nodo expresion = visit(ctx.expresionUnaria());
            return new Unaria("!", expresion, linea, columna);
        }
        if (ctx.MENOS() != null) {
            Nodo expresion = visit(ctx.expresionUnaria());
            return new Unaria("-", expresion, linea, columna);
        }
        return visit(ctx.factor());
    }

    @Override
    public Nodo visitAccesoVariable(PiglatinParser.AccesoVariableContext ctx) {
        String nombre = ctx.IDENTIFICADOR().getText();
        List<SufijoAcceso> sufijos = new ArrayList<>();
        for (PiglatinParser.SufijoAccesoContext sufijo : ctx.sufijoAcceso()) {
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
    public Nodo visitFactor(PiglatinParser.FactorContext ctx) {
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
        if (ctx.VERUM() != null) {
            return new Literal(Tipo.BOOL, "true", linea, columna);
        }
        if (ctx.FALSUS() != null) {
            return new Literal(Tipo.BOOL, "false", linea, columna);
        }
        if (ctx.NULL() != null) {
            return new Literal(Tipo.NULO, "null", linea, columna);
        }
        if (ctx.NOVUS() != null) {
            String nombreClase = ctx.IDENTIFICADOR().getText();
            List<Nodo> argumentos = obtenerArgumentos(ctx.argumentos());
            return new NuevoObjeto(nombreClase, argumentos, linea, columna);
        }
        if (ctx.accesoVariable() != null) {
            return visit(ctx.accesoVariable());
        }
        if (ctx.literalLlaves() != null) {
            return visit(ctx.literalLlaves());
        }
        return visit(ctx.expresion());
    }

    private List<Nodo> obtenerArgumentos(PiglatinParser.ArgumentosContext ctx) {
        List<Nodo> argumentos = new ArrayList<>();
        if (ctx != null) {
            for (PiglatinParser.ExpresionContext expresion : ctx.expresion()) {
                Nodo nodoExpresion = visit(expresion);
                argumentos.add(nodoExpresion);
            }
        }
        return argumentos;
    }

    private List<Nodo> obtenerValoresLiteralLlaves(PiglatinParser.LiteralLlavesContext ctx) {
        List<Nodo> valores = new ArrayList<>();
        for (PiglatinParser.ExpresionContext expresion : ctx.expresion()) {
            Nodo nodoExpresion = visit(expresion);
            valores.add(nodoExpresion);
        }
        return valores;
    }

    private String obtenerOperadorCompuesto(PiglatinParser.AsignacionCompuestaContext ctx) {
        if (ctx.MAS_ASIGNA() != null) {
            return "+";
        }
        if (ctx.MENOS_ASIGNA() != null) {
            return "-";
        }
        return "*";
    }

    private int obtenerLinea(ParserRuleContext ctx) {
        return ctx.getStart().getLine();
    }

    private int obtenerColumna(ParserRuleContext ctx) {
        return ctx.getStart().getCharPositionInLine() + 1;
    }
}
