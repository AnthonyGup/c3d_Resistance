package cunoc.compi2.c3d_resistance.ast.sentencia;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.c3d.ContextoC3D;
import cunoc.compi2.c3d_resistance.c3d.ResultadoC3D;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;

public class Importacion extends Nodo {

    private final String ruta;

    public Importacion(String ruta, int linea, int columna) {
        super(linea, columna);
        this.ruta = ruta;
    }

    public String getRuta() {
        return ruta;
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        return TipoSemantico.de(Tipo.VOID);
    }

    @Override
    public ResultadoC3D generar(ContextoC3D ctx) {
        return null;
    }
}
