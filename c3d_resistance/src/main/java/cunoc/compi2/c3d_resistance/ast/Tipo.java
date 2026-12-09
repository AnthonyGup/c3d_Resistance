package cunoc.compi2.c3d_resistance.ast;

import java.util.Locale;

public enum Tipo {
    NUMERUS,
    DECIMALIS,
    TEXTUM,
    LITTERA,
    BOOL,
    NULO,
    STRUCT,
    ARRAY,
    VOID;

    public static Tipo fromPigLatin(String nombre) {
        return switch (nombre.toLowerCase()) {
            case "numerus" -> NUMERUS;
            case "decimalis" -> DECIMALIS;
            case "textum" -> TEXTUM;
            case "littera" -> LITTERA;
            case "bool" -> BOOL;
            default -> STRUCT;
        };
    }

    public static Tipo fromY(String nombre) {
        return switch (nombre.toLowerCase()) {
            case "entero" -> NUMERUS;
            case "flotante" -> DECIMALIS;
            case "cadena" -> TEXTUM;
            case "caracter" -> LITTERA;
            case "bool" -> BOOL;
            default -> STRUCT;
        };
    }

    public static Tipo fromZetariano(String nombre) {
        return switch (nombre.toLowerCase()) {
            case "int" -> NUMERUS;
            case "double" -> DECIMALIS;
            case "string" -> TEXTUM;
            case "char" -> LITTERA;
            case "boolean" -> BOOL;
            case "void" -> VOID;
            default -> STRUCT;
        };
    }
}
