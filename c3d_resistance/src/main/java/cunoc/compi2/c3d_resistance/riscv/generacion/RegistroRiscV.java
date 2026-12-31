package cunoc.compi2.c3d_resistance.riscv.generacion;

public class RegistroRiscV {

    public String stack() {
        return "s0";
    }

    public String heap() {
        return "s1";
    }

    public String p() {
        return "s2";
    }

    public String h() {
        return "s3";
    }

    public String r() {
        return "s4";
    }

    public String a0Ret() {
        return "fs0";
    }

    public String enteroTemp() {
        return "t0";
    }

    public String enteroTemp2() {
        return "t1";
    }

    public String enteroTemp3() {
        return "t2";
    }

    public String direccionTemp() {
        return "t3";
    }

    public String direccionTemp2() {
        return "t4";
    }

    public String dobleTemp() {
        return "ft0";
    }

    public String dobleTemp2() {
        return "ft1";
    }

    public String dobleCmp() {
        return "ft2";
    }
}
