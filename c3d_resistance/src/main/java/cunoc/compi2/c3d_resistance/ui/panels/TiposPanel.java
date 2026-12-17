package cunoc.compi2.c3d_resistance.ui.panels;

public final class TiposPanel extends TablePanel {

    public TiposPanel() {
        super(new String[]{"Nombre", "Categoría", "Tipo/Retorno", "Propietario", "Detalle"}, false);
        setColumnWidths(160, 110, 140, 140, 260);
    }
}
