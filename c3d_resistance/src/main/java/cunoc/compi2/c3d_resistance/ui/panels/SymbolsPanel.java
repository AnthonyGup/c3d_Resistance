package cunoc.compi2.c3d_resistance.ui.panels;

public final class SymbolsPanel extends TablePanel {

    public SymbolsPanel() {
        super(new String[]{"Símbolo", "Tipo", "Categoría", "Ámbito", "Línea"}, false);
        setColumnWidths(160, 110, 110, 120, 70);
    }

    public void addDemoSymbols() {
        setRows(new Object[][]{
                {"contador", "entero", "Variable", "main", 14},
                {"resultado", "flotante", "Variable", "main", 15},
                {"sumar", "entero", "Función", "global", 22},
                {"i", "entero", "Variable", "sumar", 24},
                {"nombre", "cadena", "Variable", "global", 4}
        });
    }
}
