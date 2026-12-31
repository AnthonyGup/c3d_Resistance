package cunoc.compi2.c3d_resistance.ui.panels;

import cunoc.compi2.c3d_resistance.ui.util.Icons;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.regex.Pattern;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public final class ProblemsPanel extends JPanel {

    private static final Color MUTED = new Color(0x8A94A6);
    private static final Color LEXICAL = new Color(0xE3A33B);
    private static final Color SYNTACTIC = new Color(0xE06C5A);
    private static final Color SEMANTIC = new Color(0x8FA6E8);
    private static final Color WARNING = new Color(0xE3A33B);

    private final DefaultTableModel model;
    private final JTable table;
    private final TableRowSorter<DefaultTableModel> sorter;
    private final JTextField searchField;
    private final JComboBox<String> typeFilter;
    private final JLabel countLabel;
    private final BiConsumer<Integer, Integer> onNavigate;

    public ProblemsPanel(BiConsumer<Integer, Integer> onNavigate) {
        super(new BorderLayout());
        this.onNavigate = onNavigate;
        model = new DefaultTableModel(new Object[]{"Tipo", "Archivo", "Descripción", "Línea", "Columna"}, 0) {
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
        table.getColumnModel().getColumn(0).setPreferredWidth(100);
        table.getColumnModel().getColumn(1).setPreferredWidth(160);
        table.getColumnModel().getColumn(2).setPreferredWidth(460);
        table.getColumnModel().getColumn(3).setPreferredWidth(70);
        table.getColumnModel().getColumn(4).setPreferredWidth(70);
        table.getColumnModel().getColumn(0).setCellRenderer(new TypeRenderer());

        searchField = new JTextField(22);
        searchField.putClientProperty("JTextField.placeholderText", "Buscar problema...");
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

        typeFilter = new JComboBox<>(new String[]{"Todos", "Léxico", "Sintáctico", "Semántico", "Advertencia"});
        typeFilter.setPreferredSize(new Dimension(130, 28));
        typeFilter.addActionListener(e -> applyFilter());

        JButton clearButton = new JButton(Icons.trash());
        clearButton.setToolTipText("Limpiar problemas");
        clearButton.setFocusable(false);
        clearButton.putClientProperty("JButton.buttonType", "toolBarButton");
        clearButton.addActionListener(e -> clear());

        countLabel = new JLabel("0 problemas");
        countLabel.setForeground(MUTED);
        countLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.setOpaque(false);
        filters.add(searchField);
        filters.add(typeFilter);
        filters.add(clearButton);

        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        toolbar.add(filters, BorderLayout.WEST);
        toolbar.add(countLabel, BorderLayout.EAST);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        add(toolbar, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    navigateToSelected();
                }
            }
        });
        table.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "navigate");
        table.getActionMap().put("navigate", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                navigateToSelected();
            }
        });
    }

    public void setProblems(List<Problem> problems) {
        model.setRowCount(0);
        for (Problem problem : problems) {
            model.addRow(new Object[]{problem.type(), problem.file(), problem.description(), problem.line(), problem.column()});
        }
        updateCount();
    }

    public void addDemoProblems() {
        setProblems(List.of(
                new Problem("Sintáctico", "demo.y", "Se esperaba 'entonces' después de la condición.", 12, 18),
                new Problem("Léxico", "demo.y", "Carácter no reconocido: '#'.", 7, 4),
                new Problem("Semántico", "demo.y", "La variable 'contador' no ha sido declarada.", 21, 9)));
    }

    public void clear() {
        model.setRowCount(0);
        updateCount();
    }

    private void navigateToSelected() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return;
        }
        int row = table.convertRowIndexToModel(viewRow);
        int line = toInt(model.getValueAt(row, 3), 1);
        int column = toInt(model.getValueAt(row, 4), 1);
        if (onNavigate != null) {
            onNavigate.accept(line, column);
        }
    }

    private void applyFilter() {
        List<RowFilter<Object, Object>> filters = new ArrayList<>();
        String query = searchField.getText().trim();
        if (!query.isEmpty()) {
            filters.add(RowFilter.regexFilter("(?i)" + Pattern.quote(query)));
        }
        Object selected = typeFilter.getSelectedItem();
        if (selected != null && !"Todos".equals(selected)) {
            filters.add(RowFilter.regexFilter("^" + Pattern.quote(selected.toString()) + "$", 0));
        }
        sorter.setRowFilter(filters.isEmpty() ? null : RowFilter.andFilter(filters));
        updateCount();
    }

    private void updateCount() {
        countLabel.setText(sorter.getViewRowCount() + " de " + model.getRowCount() + " problemas");
    }

    private static int toInt(Object value, int fallback) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }

    public record Problem(String type, String file, String description, int line, int column) {
    }

    private static final class TypeRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            Component component = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
            if (component instanceof JLabel label && value != null && !isSelected) {
                label.setForeground(switch (value.toString()) {
                    case "Léxico" -> LEXICAL;
                    case "Sintáctico" -> SYNTACTIC;
                    case "Semántico" -> SEMANTIC;
                    case "Advertencia" -> WARNING;
                    default -> table.getForeground();
                });
            }
            return component;
        }
    }
}