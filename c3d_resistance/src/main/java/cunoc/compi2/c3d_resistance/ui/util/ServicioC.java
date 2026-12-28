package cunoc.compi2.c3d_resistance.ui.util;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;

public final class ServicioC {

    private static final Path DIRECTORIO = crearDirectorio();
    private static final Path FUENTE = DIRECTORIO.resolve("programa.c");
    private static final Path EJECUTABLE = DIRECTORIO.resolve("programa.exe");

    private ServicioC() {
    }

    public static Resultado compilar(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return new Resultado(false, "No hay código C para compilar.", "", null);
        }
        String gcc = encontrarGcc();
        try {
            Files.writeString(FUENTE, codigo, StandardCharsets.UTF_8);
        } catch (IOException e) {
            return new Resultado(false, "No se pudo escribir el código C temporal: " + e.getMessage(), "", null);
        }
        List<String> comando = List.of(gcc, "-std=c11", "-O0", "-o",
                EJECUTABLE.toString(), FUENTE.toString(), "-lm");
        return ejecutarProceso(comando, 60, DIRECTORIO.resolve("gcc.log"));
    }

    public static Resultado ejecutar(String codigo) {
        Resultado compilacion = compilar(codigo);
        if (!compilacion.exito()) {
            return compilacion;
        }
        return ejecutarProceso(List.of(EJECUTABLE.toString()), 30, DIRECTORIO.resolve("run.log"));
    }

    private static Resultado ejecutarProceso(List<String> comando, int timeoutSegundos, Path log) {
        try {
            ProcessBuilder builder = new ProcessBuilder(comando);
            builder.directory(DIRECTORIO.toFile());
            builder.redirectErrorStream(true);
            builder.redirectOutput(log.toFile());
            Process proceso = builder.start();
            proceso.getOutputStream().close();
            boolean terminado = proceso.waitFor(timeoutSegundos, TimeUnit.SECONDS);
            if (!terminado) {
                proceso.destroyForcibly();
                proceso.waitFor(2, TimeUnit.SECONDS);
                return new Resultado(false, "Tiempo de espera agotado.", leerLog(log), null);
            }
            String salida = leerLog(log);
            int codigoSalida = proceso.exitValue();
            return new Resultado(codigoSalida == 0,
                    codigoSalida == 0 ? "Proceso finalizado correctamente." : "El proceso terminó con código " + codigoSalida + ".",
                    salida, EJECUTABLE);
        } catch (IOException e) {
            return new Resultado(false, "No se pudo ejecutar: " + e.getMessage(), "", null);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new Resultado(false, "Ejecución interrumpida.", "", null);
        }
    }

    private static String leerLog(Path log) {
        try {
            if (!Files.exists(log)) {
                return "";
            }
            return new String(Files.readAllBytes(log), Charset.defaultCharset()).replace("\r\n", "\n");
        } catch (IOException e) {
            return "";
        }
    }

    private static String encontrarGcc() {
        Path[] candidatos = {
                Path.of("C:\\MinGW\\bin\\gcc.exe"),
                Path.of("C:\\msys64\\ucrt64\\bin\\gcc.exe"),
                Path.of("C:\\msys64\\mingw64\\bin\\gcc.exe")
        };
        for (Path candidato : candidatos) {
            if (Files.isRegularFile(candidato)) {
                return candidato.toString();
            }
        }
        try {
            Process proceso = new ProcessBuilder("where", "gcc").redirectErrorStream(true).start();
            String salida = new String(proceso.getInputStream().readAllBytes(), Charset.defaultCharset());
            if (proceso.waitFor(5, TimeUnit.SECONDS) && proceso.exitValue() == 0) {
                for (String linea : salida.split("\\R")) {
                    String ruta = linea.trim();
                    if (!ruta.isEmpty() && Files.isRegularFile(Path.of(ruta))) {
                        return ruta;
                    }
                }
            }
        } catch (IOException e) {
            return "gcc";
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "gcc";
        }
        return "gcc";
    }

    private static Path crearDirectorio() {
        try {
            Path dir = Files.createTempDirectory("c3d_resistance_c_");
            dir.toFile().deleteOnExit();
            return dir;
        } catch (IOException e) {
            return Path.of(System.getProperty("java.io.tmpdir"));
        }
    }

    public record Resultado(boolean exito, String mensaje, String salida, Path ejecutable) {
    }
}
