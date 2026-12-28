package cunoc.compi2.c3d_resistance.ast.declaracion;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;

public class Parametro extends Nodo {

    private final String nombre;
    private final Tipo tipo;
    private final String nombreTipo;
    private final boolean porReferencia;
    private final boolean esArreglo;

    public Parametro(int linea, int columna, String nombre, Tipo tipo, String nombreTipo, boolean porReferencia, boolean esArreglo) {
        super(linea, columna);
        this.nombre = nombre;
        this.tipo = tipo;
        this.nombreTipo = nombreTipo;
        this.porReferencia = porReferencia;
        this.esArreglo = esArreglo;
    }

    public String getNombre() {
        return nombre;
    }
    public Tipo getTipo() {
        return tipo;
    }
    public String getNombreTipo() {
        return nombreTipo;
    }
    public Boolean esPorReferencia() {
        return porReferencia;
    }
    public boolean esArreglo() {
        return esArreglo;
    }

    public TipoSemantico getTipoSemantico() {
        int dimensiones = esArreglo ? 1 : 0;
        return new TipoSemantico(tipo, nombreTipo, dimensiones);
    }

    /** Mismos tipos con los que el builder registra la firma. */
    public static java.util.List<cunoc.compi2.c3d_resistance.semantico.TipoSemantico> tipos(java.util.List<Parametro> parametros) {
        return parametros.stream()
                .map(p -> new cunoc.compi2.c3d_resistance.semantico.TipoSemantico(
                        p.getTipo(), p.getNombreTipo(), p.esArreglo() ? 1 : 0))
                .toList();
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        if (tipo == Tipo.STRUCT) {
            if (nombreTipo == null) {
                ctx.reportar("El tipo del parametro '" + nombre + "' no es valido", getLinea(), getColumna());
                return null;
            }
            if (!ctx.getTablaTipos().existeTipo(nombreTipo)) {
                ctx.reportar("El tipo '" + nombreTipo + "' no existe", getLinea(), getColumna());
                return null;
            }
        }
        return TipoSemantico.de(Tipo.VOID);
    }
}
