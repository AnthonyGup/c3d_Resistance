package cunoc.compi2.c3d_resistance.ui.panels;

import cunoc.compi2.c3d_resistance.ui.util.Icons;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class TablePanel extends JPanel {

    private static final Color MUTED = new Color(0x8A94A6);

    private final DefaultTableModel model;
    private final JTable table;
    private final TableRowSorter<DefaultTableModel> sorter;
    private final JTextField searchField;
    private final JLabel countLabel;

    public TablePanel(String[] columns, boolean monospaced) {
        super(new BorderLayout());
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        table.setFillsViewportHeight(true);
        table.setRowHeight(26);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        if (monospaced) {
            table.setFont(new Font("Consolas", Font.PLAIN, 12));
            table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
        }

        searchField = new JTextField(20);
        searchField.putClientProperty("JTextField.placeholderText", "Buscar...");
        searchField.putClientProperty("JTextField.leadingIcon", Icons.search());
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                applyFilter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                applyFilter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                applyFilter();
            }
        });

        countLabel = new JLabel("0 elementos");
        countLabel.setForeground(MUTED);
        countLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        toolbar.add(searchField, BorderLayout.WEST);
        toolbar.add(countLabel, BorderLayout.EAST);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        add(toolbar, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    public void setRows(Object[][] rows) {
        model.setRowCount(0);
        for (Object[] row : rows) {
            model.addRow(row);
        }
        updateCount();
    }

    public void addRow(Object... values) {
        model.addRow(values);
        updateCount();
    }

    public void clear() {
        model.setRowCount(0);
        updateCount();
    }

    public JTable getTable() {
        return table;
    }

    public DefaultTableModel getModel() {
        return model;
    }

    public void setColumnWidths(int... widths) {
        for (int i = 0; i < widths.length && i < table.getColumnModel().getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    private void applyFilter() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(query)));
        }
        updateCount();
    }

    private void updateCount() {
        countLabel.setText(sorter.getViewRowCount() + " de " + model.getRowCount() + " elementos");
    }
}
