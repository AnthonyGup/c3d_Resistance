package cunoc.compi2.c3d_resistance.riscv.generacion;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class SimboloRiscV {

    private static final Pattern TEMP = Pattern.compile("^t(\\d+)$");
    private static final Pattern SC = Pattern.compile("^sc(\\d+)$");

    private static final Set<String> REGISTRO_RISCV = new HashSet<>(Arrays.asList(
            "zero", "ra", "sp", "gp", "tp", "fp",
            "t0", "t1", "t2", "t3", "t4", "t5", "t6",
            "s0", "s1", "s2", "s3", "s4", "s5", "s6", "s7", "s8", "s9", "s10", "s11",
            "a0", "a1", "a2", "a3", "a4", "a5", "a6", "a7",
            "ft0", "ft1", "ft2", "ft3", "ft4", "ft5", "ft6", "ft7", "ft8", "ft9", "ft10", "ft11",
            "fs0", "fs1", "fs2", "fs3", "fs4", "fs5", "fs6", "fs7", "fs8", "fs9", "fs10", "fs11",
            "fa0", "fa1", "fa2", "fa3", "fa4", "fa5", "fa6", "fa7",
            "f0", "f1", "f2", "f3", "f4", "f5", "f6", "f7", "f8", "f9", "f10", "f11"
    ));

    public String nombreSimbolo(String base) {
        String s;
        Matcher m = TEMP.matcher(base);
        if (m.matches()) {
            s = "tmp_" + m.group(1);
        } else if ((m = SC.matcher(base)).matches()) {
            s = "sc_" + m.group(1);
        } else {
            s = switch (base) {
                case "rv_inbuf" -> "in_buf";
                case "rv_inptr" -> "in_ptr";
                case "rv_inlen" -> "in_len";
                default -> base;
            };
        }
        return REGISTRO_RISCV.contains(s) ? "v_" + s : s;
    }
}
