package cunoc.compi2.c3d_resistance.c3d;

import java.util.ArrayList;
import java.util.List;

public class NormalizadorCadenas {

    private final List<Cuadrupla> salida;
    private final Operando H;
    private int contadorTemporal;
    private int contadorEtiqueta;

    public NormalizadorCadenas() {
        this.salida = new ArrayList<>();
        this.H = new Operando(TipoOperando.VARIABLE, "H");
        this.contadorTemporal = 0;
        this.contadorEtiqueta = 0;
    }

    public List<Cuadrupla> normalizar(List<Cuadrupla> cuadruplas) {
        salida.clear();
        contadorTemporal = 0;
        contadorEtiqueta = 0;
        if (cuadruplas == null || cuadruplas.isEmpty()) {
            return List.of();
        }
        for (Cuadrupla cuadrupla : cuadruplas) {
            expandir(cuadrupla);
        }
        return List.copyOf(salida);
    }

    private void expandir(Cuadrupla c) {
        String op = c.getOperacion() == null ? "" : c.getOperacion();
        switch (op) {
            case "print_str" -> expandirPrintStr(c);
            case "concat" -> expandirConcat(c);
            case "streq" -> expandirComparar(c, true);
            case "strne" -> expandirComparar(c, false);
            case "to_str" -> expandirToStr(c);
            case "bool_to_str" -> expandirBoolToStr(c);
            case "print_bool" -> expandirPrintBool(c);
            case "char_to_str" -> expandirCharToStr(c);
            case "float_to_str" -> expandirFloatToStr(c);
            case "read_str" -> expandirReadStr(c);
            default -> salida.add(c);
        }
    }

    private void expandirPrintStr(Cuadrupla c) {
        Operando texto = c.getArg1();
        Operando i = temp();
        Operando bucle = etiqueta();
        Operando fin = etiqueta();
        emitir("=", lit("0"), null, i);
        emitir("label", null, null, bucle);
        Operando indice = sumar(texto, i);
        Operando caracter = temp();
        emitir("=h", indice, null, caracter);
        emitir("if_false", caracter, null, fin);
        emitir("print_c", caracter, null, null);
        emitir("+", i, lit("1"), i);
        emitir("goto", null, null, bucle);
        emitir("label", null, null, fin);
    }

    private void expandirConcat(Cuadrupla c) {
        Operando res = c.getResultado();
        Operando inicio = temp();
        emitir("=", H, null, inicio);
        copiarTexto(c.getArg1());
        copiarTexto(c.getArg2());
        emitir("h=", lit("0"), null, H);
        emitir("+", H, lit("1"), H);
        emitir("=", inicio, null, res);
    }

    private void copiarTexto(Operando texto) {
        Operando i = temp();
        Operando bucle = etiqueta();
        Operando fin = etiqueta();
        emitir("=", lit("0"), null, i);
        emitir("label", null, null, bucle);
        Operando indice = sumar(texto, i);
        Operando caracter = temp();
        emitir("=h", indice, null, caracter);
        emitir("if_false", caracter, null, fin);
        emitir("h=", caracter, null, H);
        emitir("+", H, lit("1"), H);
        emitir("+", i, lit("1"), i);
        emitir("goto", null, null, bucle);
        emitir("label", null, null, fin);
    }

    private void expandirComparar(Cuadrupla c, boolean iguales) {
        Operando a1 = c.getArg1();
        Operando a2 = c.getArg2();
        Operando res = c.getResultado();
        Operando i = temp();
        Operando bucle = etiqueta();
        Operando distinto = etiqueta();
        Operando mismo = etiqueta();
        Operando fin = etiqueta();
        emitir("=", lit("0"), null, i);
        emitir("label", null, null, bucle);
        Operando indiceA = sumar(a1, i);
        Operando indiceB = sumar(a2, i);
        Operando carpetaA = temp();
        Operando carpetaB = temp();
        emitir("=h", indiceA, null, carpetaA);
        emitir("=h", indiceB, null, carpetaB);
        emitir("if!=", carpetaA, carpetaB, distinto);
        emitir("if_false", carpetaA, null, mismo);
        emitir("+", i, lit("1"), i);
        emitir("goto", null, null, bucle);
        emitir("label", null, null, distinto);
        emitir("=", lit(iguales ? "0" : "1"), null, res);
        emitir("goto", null, null, fin);
        emitir("label", null, null, mismo);
        emitir("=", lit(iguales ? "1" : "0"), null, res);
        emitir("label", null, null, fin);
    }

    private void expandirToStr(Cuadrupla c) {
        Operando origen = c.getArg1();
        Operando res = c.getResultado();
        Operando inicio = temp();
        Operando digitos = temp();
        Operando numero = temp();
        Operando cero = etiqueta();
        Operando negativo = etiqueta();
        Operando positivo = etiqueta();
        Operando bucleDigitos = etiqueta();
        Operando finDigitos = etiqueta();
        Operando bucleReversa = etiqueta();
        Operando finReversa = etiqueta();
        Operando fin = etiqueta();

        emitir("=", H, null, inicio);
        emitir("a_int", origen, null, numero);
        emitir("if_false", numero, null, cero);
        emitir("=", H, null, digitos);
        emitir("if<", numero, lit("0"), negativo);
        emitir("goto", null, null, positivo);
        emitir("label", null, null, negativo);
        emitir("h=", lit("45"), null, H);
        emitir("+", H, lit("1"), H);
        emitir("-", lit("0"), numero, numero);
        emitir("=", H, null, digitos);
        emitir("label", null, null, positivo);

        emitir("label", null, null, bucleDigitos);
        Operando digito = temp();
        Operando caracter = temp();
        Operando cociente = temp();
        emitir("mod", numero, lit("10"), digito);
        emitir("+", digito, lit("48"), caracter);
        emitir("h=", caracter, null, H);
        emitir("+", H, lit("1"), H);
        emitir("/", numero, lit("10"), cociente);
        emitir("a_int", cociente, null, numero);
        emitir("if_false", numero, null, finDigitos);
        emitir("goto", null, null, bucleDigitos);
        emitir("label", null, null, finDigitos);

        Operando izquierda = temp();
        Operando derecha = temp();
        emitir("=", digitos, null, izquierda);
        emitir("-", H, lit("1"), derecha);
        emitir("label", null, null, bucleReversa);
        emitir("if>=", izquierda, derecha, finReversa);
        Operando carIzq = temp();
        Operando carDer = temp();
        emitir("=h", izquierda, null, carIzq);
        emitir("=h", derecha, null, carDer);
        emitir("h=", carDer, null, izquierda);
        emitir("h=", carIzq, null, derecha);
        emitir("+", izquierda, lit("1"), izquierda);
        emitir("-", derecha, lit("1"), derecha);
        emitir("goto", null, null, bucleReversa);
        emitir("label", null, null, finReversa);

        emitir("h=", lit("0"), null, H);
        emitir("+", H, lit("1"), H);
        emitir("=", inicio, null, res);
        emitir("goto", null, null, fin);

        emitir("label", null, null, cero);
        emitir("h=", lit("48"), null, H);
        emitir("+", H, lit("1"), H);
        emitir("h=", lit("0"), null, H);
        emitir("+", H, lit("1"), H);
        emitir("=", inicio, null, res);
        emitir("label", null, null, fin);
    }

    // Misma forma que printf("%f"): parte entera, punto y seis decimales.
    private void expandirFloatToStr(Cuadrupla c) {
        Operando inicio = temp();
        Operando numero = temp();
        Operando redondeado = temp();
        Operando entero = temp();
        Operando fraccion = temp();
        Operando positivo = etiqueta();
        emitir("=", H, null, inicio);
        emitir("=", c.getArg1(), null, numero);
        emitir("if>=", numero, lit("0"), positivo);
        emitir("h=", lit("45"), null, H);
        emitir("+", H, lit("1"), H);
        emitir("-", lit("0"), numero, numero);
        emitir("label", null, null, positivo);
        emitir("+", numero, lit("0.0000005"), redondeado);
        emitir("a_int", redondeado, null, entero);
        emitir("-", redondeado, entero, fraccion);
        expandirToStr(new Cuadrupla("to_str", entero, null, temp()));
        emitir("-", H, lit("1"), H);
        emitir("h=", lit("46"), null, H);
        emitir("+", H, lit("1"), H);
        for (int i = 0; i < 6; i++) {
            Operando digito = temp();
            Operando caracter = temp();
            emitir("*", fraccion, lit("10"), fraccion);
            emitir("a_int", fraccion, null, digito);
            emitir("+", digito, lit("48"), caracter);
            emitir("h=", caracter, null, H);
            emitir("+", H, lit("1"), H);
            emitir("-", fraccion, digito, fraccion);
        }
        emitir("h=", lit("0"), null, H);
        emitir("+", H, lit("1"), H);
        emitir("=", inicio, null, c.getResultado());
    }

    // Lee una linea completa al heap; salta los saltos de linea que dejo una lectura anterior.
    private void expandirReadStr(Cuadrupla c) {
        Operando inicio = temp();
        Operando caracter = temp();
        Operando saltar = etiqueta();
        Operando guardar = etiqueta();
        Operando fin = etiqueta();
        emitir("=", H, null, inicio);
        emitir("label", null, null, saltar);
        emitir("read_raw", null, null, caracter);
        emitir("if==", caracter, lit("10"), saltar);
        emitir("label", null, null, guardar);
        emitir("if<", caracter, lit("0"), fin);
        emitir("if==", caracter, lit("10"), fin);
        emitir("h=", caracter, null, H);
        emitir("+", H, lit("1"), H);
        emitir("read_raw", null, null, caracter);
        emitir("goto", null, null, guardar);
        emitir("label", null, null, fin);
        emitir("h=", lit("0"), null, H);
        emitir("+", H, lit("1"), H);
        emitir("=", inicio, null, c.getResultado());
    }

    private void expandirPrintBool(Cuadrupla c) {
        Operando falso = etiqueta();
        Operando fin = etiqueta();
        emitir("if_false", c.getArg1(), null, falso);
        emitir("print_c", lit("116"), null, null);
        emitir("print_c", lit("114"), null, null);
        emitir("print_c", lit("117"), null, null);
        emitir("print_c", lit("101"), null, null);
        emitir("goto", null, null, fin);
        emitir("label", null, null, falso);
        emitir("print_c", lit("102"), null, null);
        emitir("print_c", lit("97"), null, null);
        emitir("print_c", lit("108"), null, null);
        emitir("print_c", lit("115"), null, null);
        emitir("print_c", lit("101"), null, null);
        emitir("label", null, null, fin);
    }

    private void expandirBoolToStr(Cuadrupla c) {
        Operando inicio = temp();
        Operando falso = etiqueta();
        Operando fin = etiqueta();
        emitir("=", H, null, inicio);
        emitir("if_false", c.getArg1(), null, falso);
        emitir("h=", lit("116"), null, H);
        emitir("+", H, lit("1"), H);
        emitir("h=", lit("114"), null, H);
        emitir("+", H, lit("1"), H);
        emitir("h=", lit("117"), null, H);
        emitir("+", H, lit("1"), H);
        emitir("h=", lit("101"), null, H);
        emitir("+", H, lit("1"), H);
        emitir("goto", null, null, fin);
        emitir("label", null, null, falso);
        emitir("h=", lit("102"), null, H);
        emitir("+", H, lit("1"), H);
        emitir("h=", lit("97"), null, H);
        emitir("+", H, lit("1"), H);
        emitir("h=", lit("108"), null, H);
        emitir("+", H, lit("1"), H);
        emitir("h=", lit("115"), null, H);
        emitir("+", H, lit("1"), H);
        emitir("h=", lit("101"), null, H);
        emitir("+", H, lit("1"), H);
        emitir("label", null, null, fin);
        emitir("h=", lit("0"), null, H);
        emitir("+", H, lit("1"), H);
        emitir("=", inicio, null, c.getResultado());
    }

    private void expandirCharToStr(Cuadrupla c) {
        Operando inicio = temp();
        emitir("=", H, null, inicio);
        emitir("h=", c.getArg1(), null, H);
        emitir("+", H, lit("1"), H);
        emitir("h=", lit("0"), null, H);
        emitir("+", H, lit("1"), H);
        emitir("=", inicio, null, c.getResultado());
    }

    private Operando sumar(Operando a, Operando b) {
        Operando resultado = temp();
        emitir("+", a, b, resultado);
        return resultado;
    }

    private Operando temp() {
        return new Operando(TipoOperando.TEMPORAL, "sc" + contadorTemporal++);
    }

    private Operando etiqueta() {
        contadorEtiqueta++;
        return new Operando(TipoOperando.ETIQUETA, "scL" + contadorEtiqueta);
    }

    private Operando lit(String valor) {
        return new Operando(TipoOperando.LITERAL, valor);
    }

    private void emitir(String operacion, Operando arg1, Operando arg2, Operando resultado) {
        salida.add(new Cuadrupla(operacion, arg1, arg2, resultado));
    }
}
