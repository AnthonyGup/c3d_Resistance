package cunoc.compi2.c3d_resistance.compilador;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.ast.declaracion.Atributo;
import cunoc.compi2.c3d_resistance.ast.declaracion.Clase;
import cunoc.compi2.c3d_resistance.ast.declaracion.Metodo;
import cunoc.compi2.c3d_resistance.ast.declaracion.Parametro;
import cunoc.compi2.c3d_resistance.ast.builders.PiglatinAstBuilder;
import cunoc.compi2.c3d_resistance.c3d.ContextoC3D;
import cunoc.compi2.c3d_resistance.c3d.Cuadrupla;
import cunoc.compi2.c3d_resistance.c3d.NormalizadorC3D;
import cunoc.compi2.c3d_resistance.c3d.NormalizadorCadenas;
import cunoc.compi2.c3d_resistance.c3d.Operando;
import cunoc.compi2.c3d_resistance.c3d.TipoOperando;
import cunoc.compi2.c3d_resistance.generador.GeneradorC;
import cunoc.compi2.c3d_resistance.riscv.generacion.GeneradorRiscV;
import cunoc.compi2.c3d_resistance.ast.builders.YAstBuilder;
import cunoc.compi2.c3d_resistance.ast.builders.ZetarianoAstBuilder;
import cunoc.compi2.c3d_resistance.ast.programa.Programa;
import cunoc.compi2.c3d_resistance.ast.sentencia.Importacion;
import cunoc.compi2.c3d_resistance.ast.sentencia.Paquete;
import cunoc.compi2.c3d_resistance.errores.ErrorCompilacion;
import cunoc.compi2.c3d_resistance.errores.ErrorSintaxisListener;
import cunoc.compi2.c3d_resistance.errores.GestorErrores;
import cunoc.compi2.c3d_resistance.errores.TipoError;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.ErrorSemantico;
import cunoc.compi2.c3d_resistance.semantico.FirmaFuncion;
import cunoc.compi2.c3d_resistance.semantico.InfoClase;
import cunoc.compi2.c3d_resistance.semantico.InfoEstructura;
import cunoc.compi2.c3d_resistance.semantico.RegistroSimbolo;
import cunoc.compi2.c3d_resistance.semantico.Simbolo;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;
import cunoc.compi2.lenguajes.piglatin.PiglatinLexer;
import cunoc.compi2.lenguajes.piglatin.PiglatinParser;
import cunoc.compi2.lenguajes.y.YLexer;
import cunoc.compi2.lenguajes.y.YParser;
import cunoc.compi2.lenguajes.zetariano.ZetarianoLexer;
import cunoc.compi2.lenguajes.zetariano.ZetarianoParser;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

public class ServicioCompilacion {

    private Path baseCompilacion;

    public ResultadoCompilacion compilar(Path archivo, String codigo) {
        GestorErrores gestorErrores = new GestorErrores();
        ContextoSemantico contexto = new ContextoSemantico();
        Set<Path> visitados = new HashSet<>();
        List<ProgramaImportado> programas = new ArrayList<>();
        this.baseCompilacion = null;
        if (archivo != null) {
            Path normalizado = archivo.toAbsolutePath().normalize();
            visitados.add(normalizado);
            this.baseCompilacion = normalizado.getParent();
        }

        Programa programa = parsearArchivo(archivo, codigo, gestorErrores, contexto);
        if (programa == null) {
            return new ResultadoCompilacion(gestorErrores.getErrores(), List.of(), List.of(), List.of(), "");
        }

        recolectarImports(programa, archivo, contexto, gestorErrores, visitados, programas);
        programas.add(new ProgramaImportado(programa, archivo));
        validarPaquetes(programas, gestorErrores);
        for (ProgramaImportado programaImportado : programas) {
            analizarPrograma(programaImportado.programa(), programaImportado.archivo(), contexto);
        }
        return construirResultado(gestorErrores, contexto, programas);
    }

    private void recolectarImports(Programa programa, Path archivoActual, ContextoSemantico contexto,
            GestorErrores gestorErrores, Set<Path> visitados, List<ProgramaImportado> programas) {
        Path base = archivoActual == null ? null : archivoActual.toAbsolutePath().normalize().getParent();
        String extOrigen = archivoActual == null ? null : obtenerExtension(archivoActual.toString());
        boolean soloZ = "z".equals(extOrigen);
        for (Nodo nodo : programa.getSentencias()) {
            if (!(nodo instanceof Importacion importacion)) {
                continue;
            }
            String ruta = importacion.getRuta();
            if (ruta != null && ruta.endsWith(".*")) {
                String paquete = ruta.substring(0, ruta.length() - 2);
                String dirRelativo = paquete.replace('.', java.io.File.separatorChar);
                Path dir = buscarDirectorioEnRuta(base, Paths.get(dirRelativo));
                if (dir != null && Files.isDirectory(dir)) {
                    try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir, "*.z")) {
                        List<Path> archivos = new ArrayList<>();
                        for (Path f : stream) {
                            archivos.add(f);
                        }
                        archivos.sort(Comparator.naturalOrder());
                        for (Path f : archivos) {
                            Path canonica = f.toAbsolutePath().normalize();
                            if (!visitados.add(canonica)) {
                                continue;
                            }
                            Programa importado = parsearArchivo(canonica, null, gestorErrores, contexto);
                            if (importado == null) {
                                continue;
                            }
                            recolectarImports(importado, canonica, contexto, gestorErrores, visitados, programas);
                            programas.add(new ProgramaImportado(importado, canonica));
                        }
                    } catch (IOException e) {
                        gestorErrores.agregar(new ErrorCompilacion(TipoError.SINTACTICO,
                                "No se pudo leer el directorio de importación: " + dirRelativo,
                                importacion.getLinea(), importacion.getColumna(), nombreArchivo(archivoActual)));
                    }
                } else {
                    gestorErrores.agregar(new ErrorCompilacion(TipoError.SINTACTICO,
                            "No se encontro el directorio de importación: " + dirRelativo,
                            importacion.getLinea(), importacion.getColumna(), nombreArchivo(archivoActual)));
                }
                continue;
            }
            List<Path> candidatos = resolverRuta(base, ruta, soloZ);
            if (candidatos.isEmpty()) {
                if (soloZ && ruta != null && !ruta.endsWith(".z")) {
                    gestorErrores.agregar(new ErrorCompilacion(TipoError.SINTACTICO,
                            "No se puede importar '" + ruta + "' desde un archivo .z (solo archivos .z)",
                            importacion.getLinea(), importacion.getColumna(), nombreArchivo(archivoActual)));
                } else {
                    gestorErrores.agregar(new ErrorCompilacion(TipoError.SINTACTICO,
                            "No se encontro el archivo importado: " + ruta,
                            importacion.getLinea(), importacion.getColumna(), nombreArchivo(archivoActual)));
                }
                continue;
            }
            if (candidatos.size() > 1) {
                gestorErrores.agregar(new ErrorCompilacion(TipoError.SINTACTICO,
                        "Importación ambigua '" + ruta + "': se encontraron múltiples archivos: " + candidatos,
                        importacion.getLinea(), importacion.getColumna(), nombreArchivo(archivoActual)));
                continue;
            }
            Path canonica = candidatos.get(0).toAbsolutePath().normalize();
            if (!visitados.add(canonica)) {
                continue;
            }
            Programa importado = parsearArchivo(canonica, null, gestorErrores, contexto);
            if (importado == null) {
                continue;
            }
            recolectarImports(importado, canonica, contexto, gestorErrores, visitados, programas);
            programas.add(new ProgramaImportado(importado, canonica));
        }
    }

    private List<Path> resolverRuta(Path base, String rutaImportada, boolean soloZ) {
        List<Path> encontrados = new ArrayList<>();
        try {
            if (rutaImportada == null || rutaImportada.isBlank()) {
                return encontrados;
            }
            String extension = obtenerExtension(rutaImportada);
            List<String> relativas = new ArrayList<>();
            if (soloZ) {
                if (extension.equals("y") || extension.equals("pig")) {
                    return encontrados;
                }
                if (extension.equals("z")) {
                    int punto = rutaImportada.lastIndexOf('.');
                    String relativa = rutaImportada.substring(0, punto).replace('.', java.io.File.separatorChar)
                            + rutaImportada.substring(punto);
                    relativas.add(relativa);
                } else {
                    String baseRelativa = rutaImportada.replace('.', java.io.File.separatorChar);
                    relativas.add(baseRelativa + ".z");
                }
            } else if (extension.equals("pig") || extension.equals("y") || extension.equals("z")) {
                int punto = rutaImportada.lastIndexOf('.');
                String relativa = rutaImportada.substring(0, punto).replace('.', java.io.File.separatorChar)
                        + rutaImportada.substring(punto);
                relativas.add(relativa);
            } else {
                String baseRelativa = rutaImportada.replace('.', java.io.File.separatorChar);
                relativas.add(baseRelativa + ".z");
                relativas.add(baseRelativa + ".y");
                relativas.add(baseRelativa + ".pig");
            }
            for (String relativa : relativas) {
                Path candidata = Paths.get(relativa);
                Path encontrado = buscarEnRuta(base, candidata);
                if (encontrado != null) {
                    encontrados.add(encontrado);
                }
            }
        } catch (RuntimeException e) {
        }
        return encontrados;
    }

    private Path buscarEnRuta(Path base, Path candidata) {
        if (base != null) {
            Path actual = base;
            while (actual != null) {
                Path resuelta = actual.resolve(candidata);
                if (Files.isRegularFile(resuelta)) {
                    return resuelta;
                }
                if (baseCompilacion != null && actual.equals(baseCompilacion)) {
                    break;
                }
                actual = actual.getParent();
            }
        }
        if (Files.isRegularFile(candidata)) {
            return candidata;
        }
        return null;
    }

    private Path buscarDirectorioEnRuta(Path base, Path dirRelativo) {
        if (base != null) {
            Path actual = base;
            while (actual != null) {
                Path resuelta = actual.resolve(dirRelativo);
                if (Files.isDirectory(resuelta)) {
                    return resuelta;
                }
                if (baseCompilacion != null && actual.equals(baseCompilacion)) {
                    break;
                }
                actual = actual.getParent();
            }
        }
        if (Files.isDirectory(dirRelativo)) {
            return dirRelativo;
        }
        return null;
    }

    private void validarPaquetes(List<ProgramaImportado> programas, GestorErrores gestorErrores) {
        if (baseCompilacion == null) {
            return;
        }
        for (ProgramaImportado pi : programas) {
            Path archivo = pi.archivo();
            if (archivo == null) {
                continue;
            }
            Path carpetaReal = archivo.toAbsolutePath().normalize().getParent();
            String rutaEsperada = baseCompilacion.relativize(carpetaReal).toString().replace('\\', '/');
            for (Nodo nodo : pi.programa().getSentencias()) {
                if (!(nodo instanceof Paquete paquete)) {
                    continue;
                }
                String rutaPaquete = paquete.getRuta();
                if (rutaPaquete == null || rutaPaquete.isBlank()) {
                    continue;
                }
                if (!rutaPaquete.equals(rutaEsperada)) {
                    gestorErrores.agregar(new ErrorCompilacion(TipoError.SEMANTICO,
                            "La declaracion package '" + rutaPaquete + "' no coincide con la carpeta del archivo '" + rutaEsperada + "'",
                            paquete.getLinea(), paquete.getColumna(), nombreArchivo(archivo)));
                }
            }
        }
    }
    private Programa parsearArchivo(Path archivo, String codigo, GestorErrores gestorErrores, ContextoSemantico contexto) {
        try {
            String nombre = nombreArchivo(archivo);
            String fuente = codigo;
            if (fuente == null) {
                fuente = Files.readString(archivo, StandardCharsets.UTF_8);
            }
            String archivoAnterior = contexto.getArchivoActual();
            contexto.setArchivoActual(nombre);
            GestorErrores gestorArchivo = new GestorErrores();
            Programa programa = null;
            String extension = obtenerExtension(nombre);
            if (extension.equals("pig")) {
                programa = parsearPiglatin(fuente, gestorArchivo);
            } else if (extension.equals("y")) {
                programa = parsearY(fuente, gestorArchivo, contexto);
            } else if (extension.equals("z")) {
                programa = parsearZetariano(fuente, gestorArchivo, contexto);
            } else {
                gestorArchivo.agregar(new ErrorCompilacion(TipoError.SINTACTICO,
                        "Extension no soportada: " + extension, 1, 1, nombre));
            }
            contexto.setArchivoActual(archivoAnterior);
            if (programa != null) {
                registrarVisibilidad(programa, nombre, contexto);
            }
            for (ErrorCompilacion error : gestorArchivo.getErrores()) {
                gestorErrores.agregar(conArchivo(error, nombre));
            }
            return programa;
        } catch (IOException e) {
            gestorErrores.agregar(new ErrorCompilacion(TipoError.SINTACTICO,
                    "No se pudo leer el archivo: " + e.getMessage(), 1, 1, nombreArchivo(archivo)));
            return null;
        }
    }

    private void registrarVisibilidad(Programa programa, String archivo, ContextoSemantico contexto) {
        for (Nodo nodo : programa.getSentencias()) {
            if (!(nodo instanceof Clase clase)) {
                continue;
            }
            InfoClase info = contexto.getTablaTipos().buscarClase(clase.getNombre());
            if (info == null) {
                continue;
            }
            info.setPaquete(ContextoSemantico.paqueteDe(archivo));
            for (Atributo atributo : clase.getAtributos()) {
                info.setVisibilidad(atributo.getNombre(), atributo.getVisibilidad());
            }
            for (Metodo metodo : clase.getMetodos()) {
                List<TipoSemantico> tipos = Parametro.tipos(metodo.getParametros());
                for (FirmaFuncion firma : info.buscarMetodos(metodo.getNombre())) {
                    if (firma.coincidenciaExacta(tipos)) {
                        info.setVisibilidad(firma.getNombreInterno(), metodo.getVisibilidad());
                    }
                }
            }
        }
    }

    private void analizarPrograma(Programa programa, Path archivo, ContextoSemantico contexto) {
        String anterior = contexto.getArchivoActual();
        contexto.setArchivoActual(nombreArchivo(archivo));
        programa.analizar(contexto);
        contexto.setArchivoActual(anterior);
    }

    private String nombreArchivo(Path archivo) {
        if (archivo == null) {
            return "archivo.pig";
        }
        Path normalizado = archivo.toAbsolutePath().normalize();
        if (baseCompilacion != null) {
            try {
                if (normalizado.startsWith(baseCompilacion)) {
                    return baseCompilacion.relativize(normalizado).toString().replace('\\', '/');
                }
            } catch (RuntimeException e) {
                return normalizado.getFileName().toString();
            }
        }
        return normalizado.getFileName().toString();
    }

    private ErrorCompilacion conArchivo(ErrorCompilacion error, String archivo) {
        if (error.getArchivo() != null && !"-".equals(error.getArchivo())) {
            return error;
        }
        return new ErrorCompilacion(error.getTipo(), error.getMensaje(), error.getLinea(), error.getColumna(), archivo);
    }

    private ResultadoCompilacion construirResultado(GestorErrores gestorErrores, ContextoSemantico contexto, List<ProgramaImportado> programas) {
        List<ErrorCompilacion> errores = new ArrayList<>(gestorErrores.getErrores());
        for (ErrorSemantico error : contexto.getErrores()) {
            errores.add(new ErrorCompilacion(TipoError.SEMANTICO, error.getMensaje(), error.getLinea(), error.getColumna(), error.getArchivo()));
        }
        List<Cuadrupla> cuadruplas = new ArrayList<>();
        String codigoC = "";
        String codigoRiscV = "";
        int strideMaximo = 64;
        List<Cuadrupla> cuadruplasCrudas = List.of();
        if (errores.isEmpty()) {
            ContextoC3D contextoC3D = new ContextoC3D(contexto.getTablaTipos());
            for (ProgramaImportado programaImportado : programas) {
                programaImportado.programa().generarDeclaraciones(contextoC3D);
            }
            contextoC3D.emitir("label", null, null, contextoC3D.etiqueta("__main__"));
            for (ProgramaImportado programaImportado : programas) {
                programaImportado.programa().generarSentencias(contextoC3D);
            }
            contextoC3D.emitir("ret", null, null, null);
            cuadruplasCrudas = contextoC3D.getCuadruplas();
            List<Cuadrupla> pool = new ArrayList<>();
            Operando heap = new Operando(TipoOperando.VARIABLE, "H");
            for (String cadena : contextoC3D.getCadenas()) {
                for (int i = 0; i < cadena.length(); i++) {
                    pool.add(new Cuadrupla("h=", contextoC3D.literal(String.valueOf((int) cadena.charAt(i))), null, heap));
                    pool.add(new Cuadrupla("+", heap, contextoC3D.literal("1"), heap));
                }
                pool.add(new Cuadrupla("h=", contextoC3D.literal("0"), null, heap));
                pool.add(new Cuadrupla("+", heap, contextoC3D.literal("1"), heap));
            }
            pool.add(new Cuadrupla("goto", null, null, contextoC3D.etiqueta("__main__")));
            List<Cuadrupla> conPool = new ArrayList<>(pool);
            conPool.addAll(cuadruplasCrudas);
            cuadruplasCrudas = conPool;
            strideMaximo = contextoC3D.getStrideMaximo();
            List<Cuadrupla> expandidas = new NormalizadorCadenas().normalizar(cuadruplasCrudas);
            cuadruplas = new NormalizadorC3D(contexto.getTablaTipos(), strideMaximo).normalizar(expandidas);
            codigoC = new GeneradorC().generar(cuadruplas);
            codigoRiscV = new GeneradorRiscV().generar(cuadruplas);
        }
        List<ErrorCompilacion> advertencias = new ArrayList<>();
        for (ErrorSemantico advertencia : contexto.getAdvertencias()) {
            advertencias.add(new ErrorCompilacion(TipoError.ADVERTENCIA, advertencia.getMensaje(), advertencia.getLinea(), advertencia.getColumna(), advertencia.getArchivo()));
        }
        return new ResultadoCompilacion(errores, advertencias, construirFilasSimbolos(contexto), construirFilasTipos(contexto), cuadruplas, cuadruplasCrudas, codigoC, codigoRiscV, strideMaximo);
    }

    private Programa parsearPiglatin(String codigo, GestorErrores gestorErrores) {
        PiglatinLexer lexer = new PiglatinLexer(CharStreams.fromString(codigo));
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        PiglatinParser parser = new PiglatinParser(tokens);
        configurarErrores(lexer, parser, gestorErrores);
        PiglatinParser.ProgramaContext contexto = parser.programa();
        // Con errores de sintaxis el arbol queda incompleto y el builder no puede recorrerlo.
        if (contexto == null || !gestorErrores.getErrores().isEmpty()) {
            return null;
        }
        Nodo nodo = new PiglatinAstBuilder().visit(contexto);
        return (Programa) nodo;
    }

    private Programa parsearY(String codigo, GestorErrores gestorErrores, ContextoSemantico contextoSemantico) {
        YLexer lexer = new YLexer(CharStreams.fromString(codigo));
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        YParser parser = new YParser(tokens);
        configurarErrores(lexer, parser, gestorErrores);
        YParser.ProgramaContext contexto = parser.programa();
        if (contexto == null || !gestorErrores.getErrores().isEmpty()) {
            return null;
        }
        Nodo nodo = new YAstBuilder(contextoSemantico).visit(contexto);
        return (Programa) nodo;
    }

    private Programa parsearZetariano(String codigo, GestorErrores gestorErrores, ContextoSemantico contextoSemantico) {
        ZetarianoLexer lexer = new ZetarianoLexer(CharStreams.fromString(codigo));
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        ZetarianoParser parser = new ZetarianoParser(tokens);
        configurarErrores(lexer, parser, gestorErrores);
        ZetarianoParser.ProgramaContext contexto = parser.programa();
        if (contexto == null || !gestorErrores.getErrores().isEmpty()) {
            return null;
        }
        Nodo nodo = new ZetarianoAstBuilder(contextoSemantico).visit(contexto);
        return (Programa) nodo;
    }

    private void configurarErrores(org.antlr.v4.runtime.Lexer lexer, org.antlr.v4.runtime.Parser parser, GestorErrores gestorErrores) {
        ErrorSintaxisListener listener = new ErrorSintaxisListener(gestorErrores);
        lexer.removeErrorListeners();
        lexer.addErrorListener(listener);
        parser.removeErrorListeners();
        parser.addErrorListener(listener);
    }

    private List<Object[]> construirFilasSimbolos(ContextoSemantico contexto) {
        List<Object[]> filas = new ArrayList<>();
        for (RegistroSimbolo registro : contexto.getTablaSimbolos().getRegistros()) {
            Simbolo simbolo = registro.getSimbolo();
            filas.add(new Object[] {
                    simbolo.getNombre(),
                    formatearTipo(simbolo.getTipo(), simbolo.getNombreTipo(), simbolo.getDimensiones()),
                    simbolo.getCategoria().name(),
                    registro.getAmbito(),
                    simbolo.getLinea()
            });
        }
        return filas;
    }

    private List<Object[]> construirFilasTipos(ContextoSemantico contexto) {
        List<Object[]> filas = new ArrayList<>();
        for (Map.Entry<String, InfoEstructura> entrada : contexto.getTablaTipos().getEstructuras().entrySet()) {
            InfoEstructura estructura = entrada.getValue();
            filas.add(new Object[] {
                    estructura.getNombre(),
                    "ESTRUCTURA",
                    "-",
                    "-",
                    "campos: " + estructura.getCampos().size()
            });
        }
        for (Map.Entry<String, InfoClase> entrada : contexto.getTablaTipos().getClases().entrySet()) {
            InfoClase clase = entrada.getValue();
            String superclase = clase.getSuperclase() == null ? "-" : clase.getSuperclase();
            filas.add(new Object[] {
                    clase.getNombre(),
                    "CLASE",
                    "-",
                    superclase,
                    "atributos: " + clase.getAtributos().size() + ", metodos: " + clase.getMetodos().size() + ", constructores: " + clase.getConstructores().size()
            });
            for (FirmaFuncion constructor : clase.getConstructores()) {
                filas.add(new Object[] {
                        constructor.getNombre(),
                        "CONSTRUCTOR",
                        "void",
                        clase.getNombre(),
                        formatearParametros(constructor)
                });
            }
            for (Map.Entry<String, List<FirmaFuncion>> metodo : clase.getMetodos().entrySet()) {
                for (FirmaFuncion firma : metodo.getValue()) {
                    filas.add(new Object[] {
                            firma.getNombre(),
                            "METODO",
                            formatearTipoSemantico(firma.getRetorno()),
                            clase.getNombre(),
                            formatearParametros(firma)
                    });
                }
            }
        }
        for (Map.Entry<String, List<FirmaFuncion>> entrada : contexto.getTablaTipos().getFunciones().entrySet()) {
            for (FirmaFuncion firma : entrada.getValue()) {
                filas.add(new Object[] {
                        firma.getNombre(),
                        "FUNCION",
                        formatearTipoSemantico(firma.getRetorno()),
                        "global",
                        formatearParametros(firma)
                });
            }
        }
        return filas;
    }

    private String formatearParametros(FirmaFuncion firma) {
        List<String> partes = new ArrayList<>();
        List<TipoSemantico> parametros = firma.getParametros();
        List<Boolean> referencias = firma.getPorReferencia();
        for (int i = 0; i < parametros.size(); i++) {
            String parametro = formatearTipoSemantico(parametros.get(i));
            if (i < referencias.size() && Boolean.TRUE.equals(referencias.get(i))) {
                parametro = "ref " + parametro;
            }
            partes.add(parametro);
        }
        return String.join(", ", partes);
    }

    private String formatearTipo(Tipo tipo, String nombreTipo, int dimensiones) {
        String base;
        if (tipo == Tipo.STRUCT) {
            base = nombreTipo == null ? "STRUCT" : nombreTipo;
        } else {
            base = tipo.name();
        }
        StringBuilder texto = new StringBuilder(base);
        for (int i = 0; i < dimensiones; i++) {
            texto.append("[]");
        }
        return texto.toString();
    }

    private String formatearTipoSemantico(TipoSemantico tipo) {
        if (tipo == null) {
            return "-";
        }
        return formatearTipo(tipo.getTipo(), tipo.getNombreTipo(), tipo.getDimensiones());
    }

    private String obtenerExtension(String nombreArchivo) {
        if (nombreArchivo == null) {
            return "";
        }
        int punto = nombreArchivo.lastIndexOf('.');
        if (punto < 0 || punto == nombreArchivo.length() - 1) {
            return "";
        }
        return nombreArchivo.substring(punto + 1).toLowerCase();
    }

    private record ProgramaImportado(Programa programa, Path archivo) {
    }
}
