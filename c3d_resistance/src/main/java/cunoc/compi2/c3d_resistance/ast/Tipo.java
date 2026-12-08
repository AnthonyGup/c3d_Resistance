package cunoc.compi2.c3d_resistance.ast;

public enum Tipo {
    NUMERUS, DECIMALIS, TEXTUM, LITTERA, BOOL, NULO, STRUCT, ARRAY, VOID;

    public static Tipo fromPigLatin(String n) {
        return switch (n.toLowerCase()) {
            case "numerus" -> NUMERUS;
            case "decimalis" -> DECIMALIS;
            case "textum" -> TEXTUM;
            case "littera" -> LITTERA;
            case "bool" -> BOOL;
            default -> STRUCT;
        };
    }
}
