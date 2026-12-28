package cunoc.compi2.c3d_resistance.ui.panels;

import cunoc.compi2.c3d_resistance.ui.highlight.LanguageTokenMakerFactory;
import cunoc.compi2.c3d_resistance.ui.util.Icons;
import java.awt.BorderLayout;
import java.awt.Font;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

public final class OutputPanel extends JPanel {

    private final JTabbedPane tabs;
    private final ProblemsPanel problems;
    private final LogPanel log;
    private final SymbolsPanel symbols;
    private final TiposPanel tipos;
    private final QuadruplesPanel quadruples;
    private final CodeViewerPanel cViewer;
    private final CodeViewerPanel riscvViewer;

    public OutputPanel(boolean dark, BiConsumer<Integer, Integer> onNavigate) {
        super(new BorderLayout());
        tabs = new JTabbedPane();
        tabs.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
        problems = new ProblemsPanel(onNavigate);
        log = new LogPanel();
        symbols = new SymbolsPanel();
        tipos = new TiposPanel();
        quadruples = new QuadruplesPanel();
        cViewer = new CodeViewerPanel("Código C generado", LanguageTokenMakerFactory.STYLE_C,
                "salida.c", "Compilar", dark);
        riscvViewer = new CodeViewerPanel("Código RISC-V generado", LanguageTokenMakerFactory.STYLE_RISCV,
                "salida.s", "Ejecutar", dark);

        tabs.addTab("Problemas", Icons.warning(), problems);
        tabs.addTab("Consola", Icons.terminal(), log);
        tabs.addTab("Símbolos", Icons.list(), symbols);
        tabs.addTab("Tipos", Icons.table(), tipos);
        tabs.addTab("Cuádruplas", Icons.table(), quadruples);
        tabs.addTab("Código C", Icons.code(), cViewer);
        tabs.addTab("RISC-V", Icons.run(), riscvViewer);

        add(tabs, BorderLayout.CENTER);
    }

    public ProblemsPanel getProblems() {
        return problems;
    }

    public LogPanel getLog() {
        return log;
    }

    public SymbolsPanel getSymbols() {
        return symbols;
    }

    public TiposPanel getTipos() {
        return tipos;
    }

    public QuadruplesPanel getQuadruples() {
        return quadruples;
    }

    public CodeViewerPanel getCViewer() {
        return cViewer;
    }

    public CodeViewerPanel getRiscvViewer() {
        return riscvViewer;
    }

    public void selectTab(int index) {
        if (index >= 0 && index < tabs.getTabCount()) {
            tabs.setSelectedIndex(index);
        }
    }

    public void setOnCActions(Runnable onCompilar, Runnable onEjecutar) {
        cViewer.setOnPrimaryAction(onCompilar);
        cViewer.setOnSecondaryAction("Ejecutar", Icons.run(), onEjecutar);
    }

    public void setStatusConsumer(Consumer<String> onStatus) {
        cViewer.setOnStatus(onStatus);
        riscvViewer.setOnStatus(onStatus);
    }

    public void applyTheme(boolean dark) {
        log.applyTheme(dark);
        cViewer.applyTheme(dark);
        riscvViewer.applyTheme(dark);
        problems.repaint();
        symbols.repaint();
        quadruples.repaint();
    }

    public void applyFont(Font font) {
        log.applyFont(font);
        cViewer.applyFont(font);
        riscvViewer.applyFont(font);
    }
}
