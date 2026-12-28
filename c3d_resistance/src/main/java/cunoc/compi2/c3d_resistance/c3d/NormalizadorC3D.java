package cunoc.compi2.c3d_resistance.c3d;

import cunoc.compi2.c3d_resistance.semantico.InfoClase;
import cunoc.compi2.c3d_resistance.semantico.InfoEstructura;
import cunoc.compi2.c3d_resistance.semantico.TablaTipos;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NormalizadorC3D {

    private static final Pattern ACCESO_MARCO = Pattern.compile("^stack\\[\\(int\\)P \\+ (-?\\d+)\\]$");

    private final TablaTipos tablaTipos;
    private final int strideMaximo;
    private final List<Cuadrupla> salida;
    private final Map<String, Integer> offsetsCampos;
    private final Map<Integer, Integer> idsLlamada;
    private final List<String> etiquetasRetorno;
    private final Operando P;
    private final Operando H;
    private final Operando R;
    private final Operando A0;
    private List<Operando> parametrosPendientes;
    private int contadorTemporal;

    public NormalizadorC3D() {
        this(new TablaTipos(), 64);
    }

    public NormalizadorC3D(TablaTipos tablaTipos, int strideMaximo) {
        this.tablaTipos = tablaTipos == null ? new TablaTipos() : tablaTipos;
        this.strideMaximo = Math.max(4, strideMaximo);
        this.salida = new ArrayList<>();
        this.offsetsCampos = new HashMap<>();
        this.idsLlamada = new HashMap<>();
        this.etiquetasRetorno = new ArrayList<>();
        this.P = new Operando(TipoOperando.VARIABLE, "P");
        this.H = new Operando(TipoOperando.VARIABLE, "H");
        this.R = new Operando(TipoOperando.VARIABLE, "R");
        this.A0 = new Operando(TipoOperando.VARIABLE, "A0");
        this.parametrosPendientes = new ArrayList<>();
        this.contadorTemporal = 0;
    }

    public List<Cuadrupla> normalizar(List<Cuadrupla> cuadruplas) {
        salida.clear();
        offsetsCampos.clear();
        idsLlamada.clear();
        etiquetasRetorno.clear();
        parametrosPendientes = new ArrayList<>();
        contadorTemporal = 0;
        if (cuadruplas == null || cuadruplas.isEmpty()) {
            return List.of();
        }
        asignarIdsLlamadas(cuadruplas);
        for (int i = 0; i < cuadruplas.size(); i++) {
            procesar(cuadruplas.get(i), i);
        }
        return List.copyOf(salida);
    }

    private void asignarIdsLlamadas(List<Cuadrupla> cuadruplas) {
        for (int i = 0; i < cuadruplas.size(); i++) {
            if ("call".equals(cuadruplas.get(i).getOperacion())) {
                String etiqueta = "Lret_" + (etiquetasRetorno.size() + 1);
                idsLlamada.put(i, etiquetasRetorno.size() + 1);
                etiquetasRetorno.add(etiqueta);
            }
        }
    }

    private void procesar(Cuadrupla c, int indice) {
        String op = c.getOperacion() == null ? "" : c.getOperacion();
        if (op.isBlank()) {
            return;
        }
        switch (op) {
            case "label" -> procesarEtiqueta(c);
            case "param" -> parametrosPendientes.add(leer(c.getArg1()));
            case "call" -> procesarLlamada(c, indice);
            case "ret" -> procesarRetorno(c);
            case "get" -> procesarGet(c);
            case "set" -> procesarSet(c);
            case "=[]" -> procesarLeerArreglo(c);
            case "[]=" -> procesarEscribirArreglo(c);
            case "read_int", "read_float", "read_char" -> procesarLectura(c, op);
            default -> procesarOperacionGeneral(c, op);
        }
    }

    private void procesarEtiqueta(Cuadrupla c) {
        emitir("label", null, null, c.getResultado());
        if (c.getResultado() != null && "__main__".equals(c.getResultado().getValor())) {
            emitir("=", lit(String.valueOf(strideMaximo)), null, P);
            emitir("=", lit("0"), null, H);
            return;
        }
        if (c.getArg1() != null && c.getArg1().getTipo() == TipoOperando.LITERAL) {
            Operando indiceR = indiceMarco(-3);
            emitir("s=", R, null, indiceR);
        }
    }

    private void procesarLlamada(Cuadrupla c, int indice) {
        int id = idsLlamada.getOrDefault(indice, etiquetasRetorno.size());
        String etiquetaRetorno = "Lret_" + id;
        Operando destino = c.getResultado();
        String offsetDestino = esAccesoMarco(destino) ? String.valueOf(offsetMarco(destino)) : "0";

        Operando nuevoP = temp();
        emitir("+", P, lit(String.valueOf(strideMaximo)), nuevoP);

        Operando guardarP = temp();
        emitir("-", nuevoP, lit("2"), guardarP);
        emitir("s=", P, null, guardarP);

        Operando guardarDestino = temp();
        emitir("-", nuevoP, lit("1"), guardarDestino);
        emitir("s=", lit(offsetDestino), null, guardarDestino);

        int cantidad = 0;
        try {
            cantidad = c.getArg2() == null ? 0 : Integer.parseInt(c.getArg2().getValor());
        } catch (NumberFormatException ignorado) {
            cantidad = parametrosPendientes.size();
        }
        for (int i = 0; i < cantidad; i++) {
            Operando valor = i < parametrosPendientes.size() ? parametrosPendientes.get(i) : lit("0");
            Operando indiceArg = temp();
            emitir("+", nuevoP, lit(String.valueOf(i)), indiceArg);
            emitir("s=", valor, null, indiceArg);
        }
        parametrosPendientes = new ArrayList<>();

        emitir("=", lit(String.valueOf(id)), null, R);
        emitir("=", nuevoP, null, P);
        emitir("goto", null, null, c.getArg1());
        emitir("label", null, null, etq(etiquetaRetorno));

        if (!"0".equals(offsetDestino)) {
            Operando indiceDestino = indiceMarco(strideMaximo - 1);
            Operando offset = temp();
            emitir("=s", indiceDestino, null, offset);
            Operando dirDestino = temp();
            emitir("+", P, offset, dirDestino);
            emitir("s=", A0, null, dirDestino);
        }
    }

    private void procesarRetorno(Cuadrupla c) {
        Operando valor = c.getArg1() == null ? lit("0") : leer(c.getArg1());
        emitir("=", valor, null, A0);

        Operando indiceR = indiceMarco(-3);
        Operando anteriorR = temp();
        emitir("=s", indiceR, null, anteriorR);
        emitir("=", anteriorR, null, R);

        Operando indiceP = indiceMarco(-2);
        Operando anteriorP = temp();
        emitir("=s", indiceP, null, anteriorP);
        emitir("=", anteriorP, null, P);

        for (int i = 0; i < etiquetasRetorno.size(); i++) {
            emitir("ret_if", lit(String.valueOf(i + 1)), null, etq(etiquetasRetorno.get(i)));
        }
    }

    private void procesarGet(Cuadrupla c) {
        Operando base = leer(c.getArg1());
        int offset = resolverCampo(valor(c.getArg2()));
        Operando indice = temp();
        emitir("+", base, lit(String.valueOf(offset)), indice);
        asignar(c.getResultado(), indice, true);
    }

    private void procesarSet(Cuadrupla c) {
        Operando base = leer(c.getArg1());
        Operando valor = leer(c.getResultado());
        int offset = resolverCampo(valor(c.getArg2()));
        Operando indice = temp();
        emitir("+", base, lit(String.valueOf(offset)), indice);
        emitir("h=", valor, null, indice);
    }

    private void procesarLeerArreglo(Cuadrupla c) {
        Operando base = leer(c.getArg1());
        Operando indice = temp();
        emitir("+", base, leer(c.getArg2()), indice);
        asignar(c.getResultado(), indice, true);
    }

    private void procesarEscribirArreglo(Cuadrupla c) {
        Operando valor = leer(c.getArg1());
        Operando base = leer(c.getResultado());
        Operando indice = temp();
        emitir("+", base, leer(c.getArg2()), indice);
        emitir("h=", valor, null, indice);
    }

    private void procesarLectura(Cuadrupla c, String op) {
        if (esAccesoMarco(c.getResultado())) {
            Operando leido = temp();
            emitir(op, null, null, leido);
            escribirMarco(c.getResultado(), leido);
        } else {
            emitir(op, null, null, c.getResultado());
        }
    }

    private void procesarOperacionGeneral(Cuadrupla c, String op) {
        if (op.equals("=")) {
            Operando origen = leer(c.getArg1());
            if (esAccesoMarco(c.getResultado())) {
                escribirMarco(c.getResultado(), origen);
            } else {
                emitir("=", origen, null, c.getResultado());
            }
            return;
        }
        Operando a1 = leer(c.getArg1());
        Operando a2 = c.getArg2() == null ? null : leer(c.getArg2());
        if (esAccesoMarco(c.getResultado())) {
            Operando temporal = temp();
            emitir(op, a1, a2, temporal);
            escribirMarco(c.getResultado(), temporal);
        } else {
            emitir(op, a1, a2, c.getResultado());
        }
    }

    private void asignar(Operando destino, Operando indiceHeap, boolean desdeHeap) {
        if (esAccesoMarco(destino)) {
            Operando valor = temp();
            emitir(desdeHeap ? "=h" : "=", indiceHeap, null, valor);
            escribirMarco(destino, valor);
        } else {
            emitir(desdeHeap ? "=h" : "=", indiceHeap, null, destino);
        }
    }

    private void escribirMarco(Operando destino, Operando valor) {
        Operando indice = indiceMarco(offsetMarco(destino));
        emitir("s=", valor, null, indice);
    }

    private Operando leer(Operando operando) {
        if (!esAccesoMarco(operando)) {
            return operando;
        }
        Operando indice = indiceMarco(offsetMarco(operando));
        Operando valor = temp();
        emitir("=s", indice, null, valor);
        return valor;
    }

    private Operando indiceMarco(int offset) {
        Operando indice = temp();
        if (offset >= 0) {
            emitir("+", P, lit(String.valueOf(offset)), indice);
        } else {
            emitir("-", P, lit(String.valueOf(-offset)), indice);
        }
        return indice;
    }

    private boolean esAccesoMarco(Operando operando) {
        return operando != null
                && operando.getTipo() == TipoOperando.VARIABLE
                && operando.getValor() != null
                && ACCESO_MARCO.matcher(operando.getValor()).matches();
    }

    private int offsetMarco(Operando operando) {
        Matcher matcher = ACCESO_MARCO.matcher(operando.getValor());
        return matcher.find() ? Integer.parseInt(matcher.group(1)) : 0;
    }

    private int resolverCampo(String clave) {
        Integer existente = offsetsCampos.get(clave);
        if (existente != null) {
            return existente;
        }
        int punto = clave.indexOf('.');
        String clase = punto >= 0 ? clave.substring(0, punto) : null;
        String campo = punto >= 0 ? clave.substring(punto + 1) : clave;
        int offset = clase == null ? 0 : calcularOffsetCampo(clase, campo, new HashSet<>());
        offsetsCampos.put(clave, offset);
        return offset;
    }

    private int calcularOffsetCampo(String nombreClase, String campo, Set<String> visitadas) {
        if (!visitadas.add(nombreClase)) {
            return 0;
        }
        InfoClase clase = tablaTipos.buscarClase(nombreClase);
        if (clase != null) {
            int desplazamiento = 0;
            for (String atributo : clase.getAtributos().keySet()) {
                if (atributo.equals(campo)) {
                    return desplazamiento;
                }
                desplazamiento++;
            }
            String superclase = clase.getSuperclase();
            if (superclase != null) {
                return desplazamiento + calcularOffsetCampo(superclase, campo, visitadas);
            }
            return 0;
        }
        InfoEstructura estructura = tablaTipos.buscarEstructura(nombreClase);
        if (estructura != null) {
            int desplazamiento = 0;
            for (String nombreCampo : estructura.getCampos().keySet()) {
                if (nombreCampo.equals(campo)) {
                    return desplazamiento;
                }
                desplazamiento++;
            }
        }
        return 0;
    }

    private Operando temp() {
        return new Operando(TipoOperando.TEMPORAL, "t" + contadorTemporal++);
    }

    private Operando lit(String valor) {
        return new Operando(TipoOperando.LITERAL, valor);
    }

    private Operando etq(String valor) {
        return new Operando(TipoOperando.ETIQUETA, valor);
    }

    private String valor(Operando operando) {
        return operando == null ? "" : operando.getValor();
    }

    private void emitir(String operacion, Operando arg1, Operando arg2, Operando resultado) {
        salida.add(new Cuadrupla(operacion, arg1, arg2, resultado));
    }
}
