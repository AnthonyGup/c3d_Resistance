package cunoc.compi2.c3d_resistance.ast.declaracion;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.ast.sentencia.DeclaracionVariable;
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
        InfoEstructura info = new InfoEstructura(nombre);
        if (!ctx.getTablaTipos().registrarEstructura(info)) {
            ctx.reportar("La estructura '" + nombre + "' ya esta declarada", getLinea(), getColumna());
            return TipoSemantico.de(Tipo.VOID);
        }
        for (DeclaracionVariable campo : campos) {
            TipoSemantico tipoCampo = campo.obtenerTipo(ctx);
            if (tipoCampo == null) {
                continue;
            }
            if (!info.agregarCampo(campo.getNombre(), tipoCampo)) {
                ctx.reportar("El campo '" + campo.getNombre() + "' ya existe en la estructura '" + nombre + "'", getLinea(), getColumna());
            }
        }
        return TipoSemantico.de(Tipo.VOID);
    }
}
