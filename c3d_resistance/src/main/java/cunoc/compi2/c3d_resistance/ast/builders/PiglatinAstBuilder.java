package cunoc.compi2.c3d_resistance.ast.builders;

import cunoc.compi2.c3d_resistance.ast.nodos.Nodo;
import cunoc.compi2.lenguajes.piglatin.PiglatinBaseVisitor;
import cunoc.compi2.lenguajes.piglatin.PiglatinParser;

import java.util.ArrayList;
import java.util.List;

public class PiglatinAstBuilder extends PiglatinBaseVisitor<Nodo> {

    @Override
    public Nodo visitPrograma(PiglatinParser.ProgramaContext ctx) {
        List<Nodo> sentencias = new ArrayList<>();
        if (ctx.seccionVariables() != null) {
            for (var d : ctx.seccionVariables().declaracion()) {
                sentencias.add(visit(d));
            }
        } else if(ctx.seccionPrincipal() != null) {
            for (var d : ctx.seccionPrincipal().sentencia()) {
                sentencias.add(visit(d));
            }
        }
        return new Programa(sentencias, line(ctx), col(ctx));
    }


}
