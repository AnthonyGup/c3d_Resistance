package cunoc.compi2.c3d_resistance.riscv.ejecucion;

import rars.AssemblyException;
import rars.SimulationException;
import rars.api.Options;
import rars.api.Program;
import rars.simulator.Simulator;

import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import rars.Launch;

public class EjecutorRars {

    private final PreparadorAsmRiscV preparadorAsm;
    private final PreparadorEntradaRiscV preparadorEntrada;
    private final int maxPasos;

    public EjecutorRars() {
        this(new PreparadorAsmRiscV(), new PreparadorEntradaRiscV(), 30000000);
    }

    public EjecutorRars(PreparadorAsmRiscV preparadorAsm, PreparadorEntradaRiscV preparadorEntrada, int maxPasos) {
        this.preparadorAsm = preparadorAsm;
        this.preparadorEntrada = preparadorEntrada;
        this.maxPasos = maxPasos;
    }

    /** Corre el .s en un proceso aparte, donde RARS lee del teclado y espera cada entrada. */
    public static List<String> comandoInteractivo(Path asm) throws URISyntaxException {
        Path rars = Path.of(Launch.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        Path java = Path.of(System.getProperty("java.home"), "bin", "java");
        // nc: sin aviso de RARS; sm: iniciar en main; ae/se: codigo de salida si falla.
        return List.of(java.toString(), "-Dstdout.encoding=UTF-8", "-cp", rars.toString(),
                "rars.Launch", "nc", "sm", "ae2", "se3", asm.toString());
    }

    public ResultadoEjecucionRiscV ejecutar(String asm, String entrada) {
        return ejecutar(asm, entrada, maxPasos);
    }

    public ResultadoEjecucionRiscV ejecutar(String asm, String entrada, int maxPasos) {
        Options opciones = new Options();
        opciones.startAtMain = true;
        opciones.maxSteps = maxPasos;
        Program programa = new Program(opciones);

        String asmListo = preparadorAsm.preparar(asm);
        try {
            programa.assembleString(asmListo);
        } catch (AssemblyException e) {
            return new ResultadoEjecucionRiscV(EstadoEjecucionRiscV.ERROR_ENSAMBLADO, "",
                    e.errors().generateErrorReport(), 1);
        } catch (Exception e) {
            return new ResultadoEjecucionRiscV(EstadoEjecucionRiscV.ERROR_ENSAMBLADO, "", String.valueOf(e), 1);
        }

        programa.setup(new ArrayList<>(), preparadorEntrada.preparar(entrada));
        try {
            Simulator.Reason razon = programa.simulate();
            EstadoEjecucionRiscV estado = razon == Simulator.Reason.MAX_STEPS
                    ? EstadoEjecucionRiscV.LIMITE_PASOS
                    : EstadoEjecucionRiscV.OK;
            String mensaje = estado == EstadoEjecucionRiscV.LIMITE_PASOS
                    ? "El programa excedio el limite de " + maxPasos + " instrucciones." : "";
            return new ResultadoEjecucionRiscV(estado, programa.getSTDOUT(), mensaje, programa.getExitCode());
        } catch (SimulationException e) {
            String mensaje;
            try {
                mensaje = e.error().getMessage();
            } catch (Exception ignorada) {
                mensaje = e.toString();
            }
            return new ResultadoEjecucionRiscV(EstadoEjecucionRiscV.ERROR_EJECUCION, programa.getSTDOUT(), mensaje, 1);
        } catch (Exception e) {
            return new ResultadoEjecucionRiscV(EstadoEjecucionRiscV.ERROR_EJECUCION, programa.getSTDOUT(), String.valueOf(e), 1);
        }
    }
}
