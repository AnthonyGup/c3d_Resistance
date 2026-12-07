package cunoc.compi2.c3d_resistance.ui.panels;

public final class SymbolsPanel extends TablePanel {

    public SymbolsPanel() {
        super(new String[]{"Símbolo", "Tipo", "Categoría", "Ámbito", "Tamaño", "Línea"}, false);
        setColumnWidths(160, 110, 110, 120, 80, 70);
    }

    public void addDemoSymbols() {
        setRows(new Object[][]{
                {"contador", "entero", "Variable", "main", "4", 14},
                {"resultado", "flotante", "Variable", "main", "8", 15},
                {"sumar", "entero", "Función", "global", "-", 22},
                {"i", "entero", "Variable", "sumar", "4", 24},
                {"nombre", "cadena", "Variable", "global", "32", 4}
        });
    }
}
