package cunoc.compi2.c3d_resistance.ast.declaracion;

import cunoc.compi2.c3d_resistance.ast.Nodo;
import java.util.List;

public class Clase extends Nodo {

    private final boolean publica;
    private final String nombre;
    private final String superclase;
    private final List<Atributo> atributos;
    private final List<ConstructorDecl> constructores;
    private final List<Metodo> metodos;

    public Clase(boolean publica, String nombre, String superclase, List<Atributo> atributos, List<ConstructorDecl> constructores, List<Metodo> metodos, int linea, int columna) {
        super(linea, columna);
        this.publica = publica;
        this.nombre = nombre;
        this.superclase = superclase;
        this.atributos = List.copyOf(atributos);
        this.constructores = List.copyOf(constructores);
        this.metodos = List.copyOf(metodos);
    }

    public boolean isPublica() {
        return publica;
    }

    public String getNombre() {
        return nombre;
    }

    public String getSuperclase() {
        return superclase;
    }

    public List<Atributo> getAtributos() {
        return atributos;
    }

    public List<ConstructorDecl> getConstructores() {
        return constructores;
    }

    public List<Metodo> getMetodos() {
        return metodos;
    }
}
