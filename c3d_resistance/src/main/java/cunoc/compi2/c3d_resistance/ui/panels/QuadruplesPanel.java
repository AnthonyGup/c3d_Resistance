package cunoc.compi2.c3d_resistance.ui.panels;

public final class QuadruplesPanel extends TablePanel {

    public QuadruplesPanel() {
        super(new String[]{"#", "Operador", "Operando 1", "Operando 2", "Resultado"}, true);
        setColumnWidths(50, 130, 150, 150, 150);
    }

    public void addDemoQuadruples() {
        setRows(new Object[][]{
                {1, "=", "5", "-", "t1"},
                {2, "=", "t1", "-", "a"},
                {3, "+", "a", "b", "t2"},
                {4, "*", "t2", "2", "t3"},
                {5, "=", "t3", "-", "resultado"},
                {6, "imprimir", "resultado", "-", "-"},
                {7, "retornar", "resultado", "-", "-"}
        });
    }
}
