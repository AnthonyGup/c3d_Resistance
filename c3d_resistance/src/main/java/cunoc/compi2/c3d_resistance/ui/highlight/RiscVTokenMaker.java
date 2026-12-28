package cunoc.compi2.c3d_resistance.ui.highlight;

import java.util.Set;

public final class RiscVTokenMaker extends AbstractLanguageTokenMaker {

    private static final Set<String> KEYWORDS = Set.of(
            "add", "addi", "sub", "mul", "div", "rem", "lw", "sw", "lb", "sb", "li", "la",
            "mv", "beq", "bne", "blt", "bge", "ble", "bgt", "j", "jal", "jalr", "ret",
            "ecall", "auipc", "lui", "slt", "slti", "sltu", "and", "andi", "or", "ori",
            "xor", "xori", "sll", "slli", "srl", "srli", "sra", "srai", "nop");

    private static final Set<String> DATA_TYPES = Set.of();

    private static final Set<String> LITERALS = Set.of();

    private static final Set<String> FUNCTIONS = Set.of();

    @Override
    protected boolean supportsTypeNames() {
        return false;
    }

    @Override
    protected boolean isKeyword(String word) {
        return KEYWORDS.contains(word);
    }

    @Override
    protected boolean isDataType(String word) {
        return DATA_TYPES.contains(word);
    }

    @Override
    protected boolean isLiteral(String word) {
        return LITERALS.contains(word);
    }

    @Override
    protected boolean isBuiltinFunction(String word) {
        return FUNCTIONS.contains(word);
    }

    @Override
    protected boolean supportsHashComments() {
        return true;
    }
}
