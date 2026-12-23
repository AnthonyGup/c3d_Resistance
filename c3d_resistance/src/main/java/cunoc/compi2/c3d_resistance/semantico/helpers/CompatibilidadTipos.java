package cunoc.compi2.c3d_resistance.semantico.helpers;

import cunoc.compi2.c3d_resistance.ast.Tipo;
import cunoc.compi2.c3d_resistance.semantico.TablaTipos;
import cunoc.compi2.c3d_resistance.semantico.TipoSemantico;

public class CompatibilidadTipos {

    public static boolean esNumerico(TipoSemantico tipo) {
        if (tipo == null) {
            return false;
        }
        if (tipo.esArreglo()) {
            return false;
        }
        return tipo.getTipo() == Tipo.NUMERUS || tipo.getTipo() == Tipo.DECIMALIS;
    }

    public static boolean esBooleano(TipoSemantico tipo) {
        if (tipo == null) {
            return false;
        }
        if (tipo.esArreglo()) {
            return false;
        }
        return tipo.getTipo() == Tipo.BOOL;
    }

    public static boolean esAsignable(TipoSemantico destino, TipoSemantico valor) {
        return esAsignable(destino, valor, null);
    }

    public static boolean esAsignable(TipoSemantico destino, TipoSemantico valor, TablaTipos tablaTipos) {
        if (destino == null || valor == null) {
            return false;
        }
        if( destino.getTipo() == valor.getTipo()) {
            if (destino.getTipo() == Tipo.STRUCT) {
                if (destino.getNombreTipo() == null || valor.getNombreTipo() == null) {
                    return true;
                }
                if (destino.getNombreTipo().equals(valor.getNombreTipo())) {
                    return true;
                }
                return tablaTipos != null && tablaTipos.esSubtipo(valor.getNombreTipo(), destino.getNombreTipo());
            }
            return destino.getDimensiones() == valor.getDimensiones();
        }
        if (destino.getTipo() == Tipo.DECIMALIS && valor.getTipo() == Tipo.NUMERUS) {
            return !destino.esArreglo() && !valor.esArreglo();
        }
        if (destino.getTipo() == Tipo.NUMERUS && valor.getTipo() == Tipo.DECIMALIS) {
            return !destino.esArreglo() && !valor.esArreglo();
        }
        if (valor.getTipo() == Tipo.NULO) {
            if (destino.esArreglo()) {
                return true;
            }
            return destino.getTipo() == Tipo.STRUCT || destino.getTipo() == Tipo.TEXTUM;
        }
        return false;
    }

    public static boolean equivalentes(TipoSemantico a, TipoSemantico b) {
        if (a == null || b == null) {
            return true;
        }
        if (a.getTipo() != b.getTipo()) {
            return false;
        }
        if (a.getDimensiones() != b.getDimensiones()) {
            return false;
        }
        if (a.getTipo() == Tipo.STRUCT) {
            if (a.getNombreTipo() == null || b.getNombreTipo() == null) {
                return true;
            }
            return a.getNombreTipo().equals(b.getNombreTipo());
        }
        return true;
    }

}
