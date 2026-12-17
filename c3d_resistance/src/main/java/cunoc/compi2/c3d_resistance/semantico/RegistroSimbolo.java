package cunoc.compi2.c3d_resistance.semantico;

public class RegistroSimbolo {

    private final Simbolo simbolo;
    private final String ambito;

    public RegistroSimbolo(Simbolo simbolo, String ambito) {
        this.simbolo = simbolo;
        this.ambito = ambito;
    }

    public Simbolo getSimbolo() {
        return simbolo;
    }

    public String getAmbito() {
        return ambito;
    }
}
