package cunoc.compi2.c3d_resistance.ast.programa;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.ast.declaracion.Clase;
import cunoc.compi2.c3d_resistance.ast.declaracion.Estructura;
import cunoc.compi2.c3d_resistance.ast.declaracion.Funcion;
import cunoc.compi2.c3d_resistance.c3d.ContextoC3D;
import cunoc.compi2.c3d_resistance.c3d.ResultadoC3D;
import cunoc.compi2.c3d_resistance.semantico.ContextoSemantico;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;
import cunoc.compi2.c3d_resistance.ast.sentencia.Importacion;
import cunoc.compi2.c3d_resistance.ast.sentencia.Paquete;

import java.util.List;

public class Programa extends Nodo {

    private final List<Nodo> sentencias;

    public Programa(List<Nodo> sentencias, int linea, int columna) {
        super(linea, columna);
        this.sentencias = List.copyOf(sentencias);
    }

    public List<Nodo> getSentencias() {
        return sentencias;
    }

    private boolean esDeclaracion(Nodo nodo) {
        return nodo instanceof Funcion || nodo instanceof Clase || nodo instanceof Estructura
                || nodo instanceof Importacion || nodo instanceof Paquete;
    }

    @Override
    public TipoSemantico analizar(ContextoSemantico ctx) {
        for (Nodo nodo : sentencias) {
            nodo.analizar(ctx);
        }
        return TipoSemantico.de(Tipo.VOID);
    }

    @Override
    public ResultadoC3D generar(ContextoC3D ctx) {
        generarDeclaraciones(ctx);
        generarSentencias(ctx);
        return null;
    }

    public void generarDeclaraciones(ContextoC3D ctx) {
        for (Nodo nodo : sentencias) {
            if (esDeclaracion(nodo)) {
                nodo.generar(ctx);
            }
        }
    }

    public void generarSentencias(ContextoC3D ctx) {
        for (Nodo nodo : sentencias) {
            if (!esDeclaracion(nodo)) {
                nodo.generar(ctx);
            }
        }
    }
}
