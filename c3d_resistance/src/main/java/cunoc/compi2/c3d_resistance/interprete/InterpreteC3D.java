package cunoc.compi2.c3d_resistance.interprete;

import cunoc.compi2.c3d_resistance.c3d.Cuadrupla;
import cunoc.compi2.c3d_resistance.c3d.Operando;
import cunoc.compi2.c3d_resistance.c3d.TipoOperando;
import cunoc.compi2.c3d_resistance.ui.panels.LogPanel;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.SwingUtilities;

public class InterpreteC3D {

    private static final int LIMITE_PASOS = 5_000_000;
    private static final Pattern DIRECCION_STACK = Pattern.compile("stack\\[\\(int\\)P\\s*\\+\\s*(-?\\d+)\\]");

    private final List<Cuadrupla> cuadruplas;
    private final Memoria memoria;
    private final Map<String, Valor> temporales;
    private final EtiquetaResolver etiquetas;
    private final LogPanel consola;
    private final Deque<Valor> parametrosPendientes;
    private final Deque<Llamada> pilaLlamadas;
    private final Map<Integer, Integer> tamanosObjetos;
    private final Map<Integer, Map<String, Integer>> camposPorObjeto;
    private final int strideMarco;
    private final int entradaPrincipal;
    private int pc;
    private int P;
    private int H;
    private int siguienteMarco;
    private int pasos;
    private boolean terminado;
    private String mensajeError;

    public InterpreteC3D(List<Cuadrupla> cuadruplas, LogPanel consola) {
        this.cuadruplas = cuadruplas != null ? cuadruplas : new ArrayList<>();
        this.memoria = new Memoria();
        this.temporales = new HashMap<>();
        this.etiquetas = new EtiquetaResolver(this.cuadruplas);
        this.consola = consola;
        this.parametrosPendientes = new ArrayDeque<>();
        this.pilaLlamadas = new ArrayDeque<>();
        this.tamanosObjetos = new HashMap<>();
        this.camposPorObjeto = new HashMap<>();
        this.strideMarco = calcularStrideMarco();
        this.entradaPrincipal = calcularEntradaPrincipal();
        this.pc = entradaPrincipal;
        this.P = 0;
        this.H = 0;
        this.siguienteMarco = 0;
        this.pasos = 0;
        this.terminado = false;
        this.mensajeError = null;
    }

    public void ejecutar() {
        try {
                while (pc >= 0 && pc < cuadruplas.size() && !terminado) {
                    pasos++;
                    if (pasos > LIMITE_PASOS) {
                        mensajeError = "Se excedio el limite de " + LIMITE_PASOS + " instrucciones (posible ciclo infinito).";
                        terminado = true;
                        return;
                    }
                    Cuadrupla c = cuadruplas.get(pc);
                    int pcAnterior = pc;
                    ejecutarCuadrupla(c);
                    if (!terminado && pc == pcAnterior) {
                        pc++;
                    }
                }
                terminado = true;
        } catch (RuntimeException ex) {
            mensajeError = "Error de ejecucion en la cuadrupla " + (pc + 1) + ": " + ex.getMessage();
            terminado = true;
        }
    }

    private void ejecutarCuadrupla(Cuadrupla c) {
        String op = c.getOperacion();
        if (op == null) {
            return;
        }
        switch (op) {
            case "label":
                break;
            case "goto":
                saltar(c.getResultado());
                break;
            case "if_false":
                if (obtenerValor(c.getArg1()).comoNumero() == 0) {
                    saltar(c.getResultado());
                }
                break;
            case "if_true":
                if (obtenerValor(c.getArg1()).comoNumero() != 0) {
                    saltar(c.getResultado());
                }
                break;
            case "if":
                if (obtenerValor(c.getArg1()).comoNumero() != 0) {
                    saltar(c.getResultado());
                }
                break;
            case "param":
                parametrosPendientes.addLast(obtenerValor(c.getArg1()));
                break;
            case "call":
                ejecutarLlamada(c);
                break;
            case "ret":
                ejecutarRetorno(c);
                break;
            case "get":
                ejecutarGet(c);
                break;
            case "set":
                ejecutarSet(c);
                break;
            default:
                if (op.startsWith("if") && op.length() > 2) {
                    String rel = op.substring(2);
                    Valor a = obtenerValor(c.getArg1());
                    Valor b = obtenerValor(c.getArg2());
                    if (evaluarRelacional(rel, a, b)) {
                        saltar(c.getResultado());
                    }
                } else {
                    registrarAsignacionHeap(c);
                    ejecutarAsignacion(op, c);
                }
                break;
        }
    }

    private void saltar(Operando etiqueta) {
        String nombre = valorEtiqueta(etiqueta);
        Integer idx = nombre == null ? null : etiquetas.obtenerIndice(nombre);
        if (idx != null) {
            pc = idx;
        }
    }

    private void ejecutarLlamada(Cuadrupla c) {
        String nombre = valorEtiqueta(c.getArg1());
        Integer idx = nombre == null ? null : etiquetas.obtenerIndice(nombre);
        int total = 0;
        if (c.getArg2() != null) {
            total = Math.max(0, (int) obtenerValor(c.getArg2()).comoEntero());
        }
        List<Valor> argumentos = new ArrayList<>();
        for (int i = 0; i < total && !parametrosPendientes.isEmpty(); i++) {
            argumentos.add(parametrosPendientes.removeFirst());
        }
        parametrosPendientes.clear();
        if (idx == null) {
            return;
        }
        pilaLlamadas.push(new Llamada(P, pc + 1, c.getResultado(), siguienteMarco));
        siguienteMarco += strideMarco;
        P = siguienteMarco;
        for (int i = 0; i < argumentos.size(); i++) {
            memoria.escribirStack(P + i, argumentos.get(i));
        }
        pc = idx;
    }

    private void ejecutarRetorno(Cuadrupla c) {
        Valor retorno = c.getArg1() == null ? Valor.nulo() : obtenerValor(c.getArg1());
        if (pilaLlamadas.isEmpty()) {
            terminado = true;
            return;
        }
        Llamada llamada = pilaLlamadas.pop();
        P = llamada.p;
        siguienteMarco = llamada.siguienteMarco;
        pc = llamada.pcRetorno;
        escribirDestino(llamada.destino, retorno);
    }

    private void ejecutarAsignacion(String op, Cuadrupla c) {
        Operando res = c.getResultado();
        Operando a1 = c.getArg1();
        Operando a2 = c.getArg2();

        switch (op) {
            case "=":
                escribirDestino(res, obtenerValor(a1));
                break;
            case "uminus":
            case "menos":
                escribirDestino(res, Valor.numerus(-obtenerValor(a1).comoNumero()));
                break;
            case "!":
                escribirDestino(res, obtenerValor(a1).comoBooleano() ? Valor.numerus(0) : Valor.numerus(1));
                break;
            case "+":
                escribirDestino(res, Valor.numerus(obtenerValor(a1).comoNumero() + obtenerValor(a2).comoNumero()));
                break;
            case "-":
                escribirDestino(res, Valor.numerus(obtenerValor(a1).comoNumero() - obtenerValor(a2).comoNumero()));
                break;
            case "*":
                escribirDestino(res, Valor.numerus(obtenerValor(a1).comoNumero() * obtenerValor(a2).comoNumero()));
                break;
            case "/":
                escribirDestino(res, Valor.numerus(obtenerValor(a1).comoNumero() / obtenerValor(a2).comoNumero()));
                break;
            case "%":
                escribirDestino(res, Valor.numerus(obtenerValor(a1).comoEntero() % obtenerValor(a2).comoEntero()));
                break;
            case "==":
                escribirDestino(res, evaluarRelacional("==", obtenerValor(a1), obtenerValor(a2)) ? Valor.numerus(1) : Valor.numerus(0));
                break;
            case "!=":
                escribirDestino(res, evaluarRelacional("!=", obtenerValor(a1), obtenerValor(a2)) ? Valor.numerus(1) : Valor.numerus(0));
                break;
            case "<":
                escribirDestino(res, evaluarRelacional("<", obtenerValor(a1), obtenerValor(a2)) ? Valor.numerus(1) : Valor.numerus(0));
                break;
            case "<=":
                escribirDestino(res, evaluarRelacional("<=", obtenerValor(a1), obtenerValor(a2)) ? Valor.numerus(1) : Valor.numerus(0));
                break;
            case ">":
                escribirDestino(res, evaluarRelacional(">", obtenerValor(a1), obtenerValor(a2)) ? Valor.numerus(1) : Valor.numerus(0));
                break;
            case ">=":
                escribirDestino(res, evaluarRelacional(">=", obtenerValor(a1), obtenerValor(a2)) ? Valor.numerus(1) : Valor.numerus(0));
                break;
            case "&&":
                escribirDestino(res, (obtenerValor(a1).comoBooleano() && obtenerValor(a2).comoBooleano()) ? Valor.numerus(1) : Valor.numerus(0));
                break;
            case "||":
                escribirDestino(res, (obtenerValor(a1).comoBooleano() || obtenerValor(a2).comoBooleano()) ? Valor.numerus(1) : Valor.numerus(0));
                break;
            case "print_d":
            case "print_int":
                imprimir(String.valueOf((long) obtenerValor(a1).comoNumero()));
                break;
            case "print_f":
            case "print_float":
                imprimir(String.format(Locale.US, "%.6f", obtenerValor(a1).comoNumero()));
                break;
            case "print_c":
            case "print_char": {
                Valor v = obtenerValor(a1);
                if (v.getTipo() == Valor.TipoValor.TEXTUM || v.getTipo() == Valor.TipoValor.LITTERA) {
                    imprimir(v.comoTexto());
                } else {
                    imprimir(String.valueOf((char) ((int) v.comoNumero())));
                }
                break;
            }
            case "print_str":
                imprimir(obtenerValor(a1).comoTexto());
                break;
            case "read_int":
            case "read_float":
                escribirDestino(res, Valor.numerus(leerNumero("Ingresa un valor numerico:")));
                break;
            case "read_char": {
                String entrada = leerTexto("Ingresa un caracter:");
                char caracter = entrada != null && !entrada.isEmpty() ? entrada.charAt(0) : ' ';
                escribirDestino(res, Valor.littera(caracter));
                break;
            }
            case "[]=":
                memoria.escribirHeap((int) (obtenerValor(res).comoEntero() + obtenerValor(a2).comoEntero()), obtenerValor(a1));
                break;
            case "=[]":
                escribirDestino(res, memoria.leerHeap((int) (obtenerValor(a1).comoEntero() + obtenerValor(a2).comoEntero())));
                break;
            default:
                break;
        }
    }

    private void ejecutarGet(Cuadrupla c) {
        int base = (int) obtenerValor(c.getArg1()).comoEntero();
        String campo = nombreCampo(c.getArg2());
        int direccion = direccionCampo(base, campo);
        escribirDestino(c.getResultado(), memoria.leerHeap(direccion));
    }

    private void ejecutarSet(Cuadrupla c) {
        int base = (int) obtenerValor(c.getArg1()).comoEntero();
        String campo = nombreCampo(c.getArg2());
        int direccion = direccionCampo(base, campo);
        memoria.escribirHeap(direccion, obtenerValor(c.getResultado()));
    }

    private int direccionCampo(int base, String campo) {
        int inicio = encontrarInicioObjeto(base);
        Map<String, Integer> campos = camposPorObjeto.computeIfAbsent(inicio, k -> new HashMap<>());
        int offset = campos.computeIfAbsent(campo, k -> campos.size());
        return inicio + offset;
    }

    private int encontrarInicioObjeto(int base) {
        for (Map.Entry<Integer, Integer> entrada : tamanosObjetos.entrySet()) {
            int inicio = entrada.getKey();
            int fin = inicio + entrada.getValue();
            if (base >= inicio && base < fin) {
                return inicio;
            }
        }
        return base;
    }

    private void registrarAsignacionHeap(Cuadrupla c) {
        if (!"+".equals(c.getOperacion()) || !esRegistroH(c.getResultado()) || !esRegistroH(c.getArg1())) {
            return;
        }
        if (c.getArg2() != null && c.getArg2().getTipo() == TipoOperando.LITERAL) {
            try {
                tamanosObjetos.put(H, Integer.parseInt(c.getArg2().getValor()));
            } catch (NumberFormatException ignored) {
            }
        }
    }

    private boolean esRegistroH(Operando o) {
        return o != null && "H".equals(o.getValor());
    }

    private String nombreCampo(Operando o) {
        if (o == null || o.getValor() == null) {
            return "";
        }
        String v = o.getValor();
        if (v.startsWith("\"") && v.endsWith("\"") && v.length() >= 2) {
            return v.substring(1, v.length() - 1);
        }
        return v;
    }

    private Valor obtenerValor(Operando o) {
        if (o == null || o.getValor() == null) {
            return Valor.nulo();
        }
        String val = o.getValor();
        TipoOperando tipo = o.getTipo();
        if (tipo == TipoOperando.LITERAL) {
            return interpretarLiteral(val);
        }
        if (tipo == TipoOperando.TEMPORAL) {
            return temporales.getOrDefault(val, Valor.nulo());
        }
        if (tipo == TipoOperando.VARIABLE) {
            if ("H".equals(val)) {
                return Valor.numerus(H);
            }
            int offset = parsearOffsetStack(val);
            if (offset >= 0) {
                return memoria.leerStack(P + offset);
            }
        }
        return Valor.nulo();
    }

    private void escribirDestino(Operando o, Valor v) {
        if (o == null || o.getValor() == null) {
            return;
        }
        String val = o.getValor();
        TipoOperando tipo = o.getTipo();
        if (tipo == TipoOperando.TEMPORAL) {
            temporales.put(val, v);
        } else if (tipo == TipoOperando.VARIABLE) {
            if ("H".equals(val)) {
                H = (int) v.comoEntero();
                return;
            }
            int offset = parsearOffsetStack(val);
            if (offset >= 0) {
                memoria.escribirStack(P + offset, v);
            }
        }
    }

    private int parsearOffsetStack(String val) {
        Matcher matcher = DIRECCION_STACK.matcher(val);
        return matcher.find() ? Integer.parseInt(matcher.group(1)) : -1;
    }

    private int calcularEntradaPrincipal() {
        int ultimoRet = -1;
        for (int i = 0; i < cuadruplas.size(); i++) {
            if ("ret".equals(cuadruplas.get(i).getOperacion())) {
                ultimoRet = i;
            }
        }
        int entrada = ultimoRet + 1;
        while (entrada < cuadruplas.size() && "label".equals(cuadruplas.get(entrada).getOperacion())) {
            entrada++;
        }
        return entrada;
    }

    private int calcularStrideMarco() {
        int max = 0;
        for (Cuadrupla c : cuadruplas) {
            max = Math.max(max, parsearOffsetStack(texto(c.getArg1())));
            max = Math.max(max, parsearOffsetStack(texto(c.getArg2())));
            max = Math.max(max, parsearOffsetStack(texto(c.getResultado())));
        }
        return max + 2;
    }

    private String texto(Operando o) {
        return o == null || o.getValor() == null ? "" : o.getValor();
    }

    private String valorEtiqueta(Operando o) {
        return texto(o);
    }

    private Valor interpretarLiteral(String val) {
        if (val.startsWith("\"") && val.endsWith("\"")) {
            return Valor.textum(val.substring(1, val.length() - 1));
        }
        if (val.startsWith("'") && val.endsWith("'") && val.length() == 3) {
            return Valor.littera(val.charAt(1));
        }
        if (val.equalsIgnoreCase("verum") || val.equalsIgnoreCase("true")) {
            return Valor.numerus(1);
        }
        if (val.equalsIgnoreCase("falsus") || val.equalsIgnoreCase("false")) {
            return Valor.numerus(0);
        }
        try {
            return Valor.numerus(Double.parseDouble(val));
        } catch (NumberFormatException e) {
            return Valor.textum(val);
        }
    }

    private boolean evaluarRelacional(String rel, Valor a, Valor b) {
        if ("==".equals(rel) || "!=".equals(rel)) {
            boolean iguales;
            if (a.esNulo() && b.esNulo()) {
                iguales = true;
            } else if (a.esNulo() || b.esNulo()) {
                iguales = false;
            } else if (a.esNumero() && b.esNumero()) {
                iguales = Math.abs(a.comoNumero() - b.comoNumero()) < 0.0001;
            } else {
                iguales = a.comoTexto().equals(b.comoTexto());
            }
            return "==".equals(rel) ? iguales : !iguales;
        }
        double na = a.comoNumero();
        double nb = b.comoNumero();
        switch (rel) {
            case "<": return na < nb;
            case "<=": return na <= nb;
            case ">": return na > nb;
            case ">=": return na >= nb;
            default: return false;
        }
    }

    private void imprimir(String texto) {
        if (consola == null) {
            return;
        }
        ejecutarEnEdt(() -> consola.print(texto));
    }

    private double leerNumero(String prompt) {
        String entrada = leerTexto(prompt);
        if (entrada == null) {
            return 0;
        }
        try {
            return Double.parseDouble(entrada.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String leerTexto(String prompt) {
        if (consola == null) {
            return null;
        }
        final String[] resultado = new String[1];
        ejecutarEnEdt(() -> resultado[0] = consola.input(prompt));
        return resultado[0];
    }

    private void ejecutarEnEdt(Runnable tarea) {
        if (SwingUtilities.isEventDispatchThread()) {
            tarea.run();
            return;
        }
        try {
            SwingUtilities.invokeAndWait(tarea);
        } catch (Exception ex) {
            Thread.currentThread().interrupt();
        }
    }

    public boolean estaTerminado() {
        return terminado;
    }

    public String getMensajeError() {
        return mensajeError;
    }

    public void detener() {
        terminado = true;
    }

    public int getPc() {
        return pc;
    }

    private record Llamada(int p, int pcRetorno, Operando destino, int siguienteMarco) {
    }
}
