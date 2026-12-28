package cunoc.compi2.c3d_resistance.ast.declaracion;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.ast.sentencia.DeclaracionVariable;
import cunoc.compi2.c3d_resistance.c3d.ContextoC3D;
import cunoc.compi2.c3d_resistance.c3d.ResultadoC3D;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.InfoEstructura;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;

import java.util.List;

public class Estructura extends Nodo {

    private final String nombre;
    private final List<DeclaracionVariable> campos;

    public Estructura(int linea, int columna, String nombre, List<DeclaracionVariable> campos) {
        super(linea, columna);
        this.nombre = nombre;
        this.campos = campos;
    }

    public String getNombre() {
        return nombre;
    }

    public List<DeclaracionVariable> getCampos() {
        return campos;
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        for (DeclaracionVariable campo : campos) {
            campo.obtenerTipo(ctx);
        }
        return TipoSemantico.de(Tipo.VOID);
    }

    @Override
    public ResultadoC3D generar(ContextoC3D ctx) {
        ctx.registrarEstructura(nombre, List.copyOf(campos));
        return null;
    }
}
