package cunoc.compi2.c3d_resistance.semantico;

import cunoc.compi2.c3d_resistance.ast.Tipo;
import java.util.ArrayList;
import java.util.List;

public class ContextoSemantico {

    private final List<ErrorSemantico> errores;
    private final TablaSimbolos tablaSimbolos;
    private final TablaTipos tablaTipos;
    private int profundidadCiclo;
    private int profundidadSeleccion;
    private int profundidadFuncion;
    private boolean retornoVisto;
    private TipoSemantico tipoRetornoActual;
    private String claseActual;
    private String archivoActual;
    private boolean enConstructor;
    private boolean superConstructorLlamado;

    public ContextoSemantico() {
        this.errores = new ArrayList<>();
        this.tablaSimbolos = new TablaSimbolos();
        this.tablaTipos = new TablaTipos();
        this.profundidadCiclo = 0;
        this.profundidadSeleccion = 0;
        this.profundidadFuncion = 0;
        this.retornoVisto = false;
        this.tipoRetornoActual = null;
        this.claseActual = null;
        this.archivoActual = "-";
        this.enConstructor = false;
        this.superConstructorLlamado = false;
    }

    public void reportar(String mensaje, int linea, int columna) {
        ErrorSemantico error = new ErrorSemantico(mensaje, linea, columna, archivoActual);
        errores.add(error);
    }

    /** El paquete de un archivo es su carpeta relativa a la raiz del proyecto. */
    public static String paqueteDe(String archivo) {
        int barra = archivo == null ? -1 : archivo.lastIndexOf('/');
        return barra < 0 ? "" : archivo.substring(0, barra);
    }

    public String getArchivoActual() {
        return archivoActual;
    }

    public void setArchivoActual(String archivoActual) {
        this.archivoActual = archivoActual == null ? "-" : archivoActual;
    }

    public boolean hayErrores() {
        return !errores.isEmpty();
    }

    public List<ErrorSemantico> getErrores() {
        return errores;
    }

    public TablaSimbolos getTablaSimbolos() {
        return tablaSimbolos;
    }

    public TablaTipos getTablaTipos() {
        return tablaTipos;
    }

    public void entrarCiclo() {
        profundidadCiclo = profundidadCiclo + 1;
    }

    public void salirCiclo() {
        profundidadCiclo = profundidadCiclo - 1;
    }

    public boolean estaEnCiclo() {
        return profundidadCiclo > 0;
    }

    public void entrarSeleccion() {
        profundidadSeleccion = profundidadSeleccion + 1;
    }

    public void salirSeleccion() {
        profundidadSeleccion = profundidadSeleccion - 1;
    }

    public boolean estaEnSeleccion() {
        return profundidadSeleccion > 0;
    }

    public void entrarFuncion(TipoSemantico tipoRetorno) {
        profundidadFuncion = profundidadFuncion + 1;
        tipoRetornoActual = tipoRetorno;
        retornoVisto = false;
    }

    public void salirFuncion() {
        profundidadFuncion = profundidadFuncion - 1;
        if (profundidadFuncion == 0) {
            tipoRetornoActual = null;
            retornoVisto = false;
            enConstructor = false;
            superConstructorLlamado = false;
        }
    }

    public void entrarConstructor() {
        entrarFuncion(TipoSemantico.de(Tipo.VOID));
        enConstructor = true;
        superConstructorLlamado = false;
    }

    public void salirConstructor() {
        salirFuncion();
        enConstructor = false;
        superConstructorLlamado = false;
    }

    public boolean estaEnConstructor() {
        return enConstructor;
    }

    public boolean yaLlamoSuperConstructor() {
        return superConstructorLlamado;
    }

    public void marcarSuperConstructor() {
        superConstructorLlamado = true;
    }

    public boolean esNombreReservado(String nombre) {
        if (nombre == null) {
            return false;
        }
        return nombre.equals("imprimir")
                || nombre.equals("leer")
                || nombre.equals("print")
                || nombre.equals("println")
                || nombre.equals("readln");
    }

    public boolean estaEnFuncion() {
        return profundidadFuncion > 0;
    }

    public void registrarRetorno() {
        retornoVisto = true;
    }

    public boolean faltaRetorno() {
        if (!estaEnFuncion()) {
            return false;
        }
        if (tipoRetornoActual == null) {
            return false;
        }
        if (tipoRetornoActual.getTipo() == Tipo.VOID) {
            return false;
        }
        return !retornoVisto;
    }

    public void setTipoRetornoActual(TipoSemantico tipoRetornoActual) {
        this.tipoRetornoActual = tipoRetornoActual;
    }

    public TipoSemantico getTipoRetornoActual() {
        return tipoRetornoActual;
    }

    public String getClaseActual() {
        return claseActual;
    }

    public void setClaseActual(String claseActual) {
        this.claseActual = claseActual;
    }
}
