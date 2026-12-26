package cunoc.compi2.c3d_resistance.ui;

import cunoc.compi2.c3d_resistance.c3d.Cuadrupla;
import cunoc.compi2.c3d_resistance.compilador.ResultadoCompilacion;
import cunoc.compi2.c3d_resistance.compilador.ServicioCompilacion;
import cunoc.compi2.c3d_resistance.errores.ErrorCompilacion;
import cunoc.compi2.c3d_resistance.interprete.InterpreteC3D;
import cunoc.compi2.c3d_resistance.ui.dialogs.AboutDialog;
import cunoc.compi2.c3d_resistance.ui.dialogs.NewFileDialog;
import cunoc.compi2.c3d_resistance.ui.dialogs.PreferencesDialog;
import cunoc.compi2.c3d_resistance.ui.highlight.LanguageTokenMakerFactory;
import cunoc.compi2.c3d_resistance.ui.panels.EditorPanel;
import cunoc.compi2.c3d_resistance.ui.panels.EditorTabsPanel;
import cunoc.compi2.c3d_resistance.ui.panels.OutputPanel;
import cunoc.compi2.c3d_resistance.ui.panels.ProblemsPanel;
import cunoc.compi2.c3d_resistance.ui.panels.ProjectExplorerPanel;
import cunoc.compi2.c3d_resistance.ui.panels.StatusBar;
import cunoc.compi2.c3d_resistance.ui.theme.ThemeManager;
import cunoc.compi2.c3d_resistance.ui.util.Icons;
import cunoc.compi2.c3d_resistance.ui.workspace.WorkspaceManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.UIManager;
import javax.swing.border.MatteBorder;
import javax.swing.SwingUtilities;
import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;

public final class MainFrame extends JFrame {

    private final ThemeManager themeManager;
    private final ProjectExplorerPanel explorer;
    private final EditorTabsPanel editorTabs;
    private final OutputPanel outputPanel;
    private final StatusBar statusBar;
    private final ServicioCompilacion servicioCompilacion;
    private Font editorFont = EditorPanel.defaultEditorFont();
    private JButton themeButton;
    private Path workspaceRoot;

    public MainFrame() {
        super("c3d_Resistance - Compilador de Y?, Zetariano y Pig Latin");
        LanguageTokenMakerFactory.install();
        themeManager = new ThemeManager(false);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 700));
        setSize(1380, 840);
        setLocationRelativeTo(null);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (editorTabs.canCloseAll()) {
                    dispose();
                }
            }
        });

        statusBar = new StatusBar();
        explorer = new ProjectExplorerPanel();
        editorTabs = new EditorTabsPanel(false, statusBar::setCaret,
                this::openFolderAction, this::newFileAction, this::showAbout);
        outputPanel = new OutputPanel(false, this::navigateTo);
        servicioCompilacion = new ServicioCompilacion();

        buildUi();
        wireExplorer();
        wireEditorTabs();
        loadDemoData();
        statusBar.setTheme("Claro");
        statusBar.setMessage("Listo. Abre una carpeta para comenzar.");
    }

    private void buildUi() {
        JPanel content = new JPanel(new BorderLayout());
        content.add(createToolbar(), BorderLayout.NORTH);

        JSplitPane mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, explorer, editorTabs);
        mainSplit.setDividerLocation(290);
        mainSplit.setResizeWeight(0.0);
        mainSplit.setContinuousLayout(true);
        mainSplit.setBorder(null);

        JSplitPane verticalSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, mainSplit, outputPanel);
        verticalSplit.setDividerLocation(0.68);
        verticalSplit.setResizeWeight(0.72);
        verticalSplit.setContinuousLayout(true);
        verticalSplit.setBorder(null);

        content.add(verticalSplit, BorderLayout.CENTER);
        content.add(statusBar, BorderLayout.SOUTH);
        setContentPane(content);
        setJMenuBar(createMenuBar());
    }

    private JToolBar createToolbar() {
        JToolBar bar = new JToolBar();
        bar.setFloatable(false);
        bar.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 1, 0, borderColor()),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));

        bar.add(toolButton("Nuevo", Icons.newFile(), this::newFileAction));
        JButton open = toolButton("Abrir", Icons.folder(), this::openFolderAction);
        open.setToolTipText("Abrir carpeta");
        bar.add(open);
        bar.add(toolButton("Guardar", Icons.save(), this::saveAction));
        bar.add(toolButton("Compilar", Icons.compile(), this::compileAction));
        bar.add(toolButton("Ejecutar", Icons.run(), this::executeAction));
        bar.addSeparator(new Dimension(10, 0));
        bar.add(Box.createHorizontalGlue());

        themeButton = toolButton("Tema oscuro", Icons.moon(), this::toggleTheme);
        bar.add(themeButton);
        bar.add(toolButton("Preferencias", Icons.gear(), this::showPreferences));
        bar.add(toolButton("Acerca de", Icons.info(), this::showAbout));
        return bar;
    }

    private JMenuBar createMenuBar() {
        JMenuBar bar = new JMenuBar();

        JMenu file = new JMenu("Archivo");
        file.add(menuItem("Nuevo archivo", KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK, this::newFileAction));
        file.add(menuItem("Nueva carpeta", KeyEvent.VK_N,
                InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK, this::newFolderAction));
        file.addSeparator();
        file.add(menuItem("Abrir archivo", KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK, this::openFileAction));
        file.add(menuItem("Abrir carpeta", KeyEvent.VK_O,
                InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK, this::openFolderAction));
        file.addSeparator();
        file.add(menuItem("Guardar", KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK, this::saveAction));
        file.add(menuItem("Guardar como", KeyEvent.VK_S,
                InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK, this::saveAsAction));
        file.addSeparator();
        file.add(menuItem("Cerrar pestaña", KeyEvent.VK_W, InputEvent.CTRL_DOWN_MASK, this::closeTabAction));
        file.addSeparator();
        file.add(menuItem("Salir", KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK, this::exitAction));
        bar.add(file);

        JMenu edit = new JMenu("Editar");
        edit.add(menuItem("Deshacer", KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK, this::undoAction));
        edit.add(menuItem("Rehacer", KeyEvent.VK_Y, InputEvent.CTRL_DOWN_MASK, this::redoAction));
        edit.addSeparator();
        edit.add(menuItem("Cortar", KeyEvent.VK_X, InputEvent.CTRL_DOWN_MASK,
                () -> editorCommand(RSyntaxTextArea::cut)));
        edit.add(menuItem("Copiar", KeyEvent.VK_C, InputEvent.CTRL_DOWN_MASK,
                () -> editorCommand(RSyntaxTextArea::copy)));
        edit.add(menuItem("Pegar", KeyEvent.VK_V, InputEvent.CTRL_DOWN_MASK,
                () -> editorCommand(RSyntaxTextArea::paste)));
        edit.add(menuItem("Seleccionar todo", KeyEvent.VK_A, InputEvent.CTRL_DOWN_MASK,
                () -> editorCommand(RSyntaxTextArea::selectAll)));
        edit.addSeparator();
        edit.add(menuItem("Buscar", KeyEvent.VK_F, InputEvent.CTRL_DOWN_MASK, this::findAction));
        bar.add(edit);

        JMenu view = new JMenu("Ver");
        view.add(menuItem("Problemas", KeyEvent.VK_1, InputEvent.CTRL_DOWN_MASK, () -> outputPanel.selectTab(0)));
        view.add(menuItem("Consola", KeyEvent.VK_2, InputEvent.CTRL_DOWN_MASK, () -> outputPanel.selectTab(1)));
        view.add(menuItem("Símbolos", KeyEvent.VK_3, InputEvent.CTRL_DOWN_MASK, () -> outputPanel.selectTab(2)));
        view.add(menuItem("Tipos", KeyEvent.VK_4, InputEvent.CTRL_DOWN_MASK, () -> outputPanel.selectTab(3)));
        view.add(menuItem("Cuádruplas", KeyEvent.VK_5, InputEvent.CTRL_DOWN_MASK, () -> outputPanel.selectTab(4)));
        view.add(menuItem("Código C", KeyEvent.VK_6, InputEvent.CTRL_DOWN_MASK, () -> outputPanel.selectTab(5)));
        view.add(menuItem("RISC-V", KeyEvent.VK_7, InputEvent.CTRL_DOWN_MASK, () -> outputPanel.selectTab(6)));
        view.addSeparator();
        view.add(menuItem("Cambiar tema", KeyEvent.VK_T, InputEvent.CTRL_DOWN_MASK, this::toggleTheme));
        bar.add(view);

        JMenu run = new JMenu("Ejecutar");
        run.add(menuItem("Compilar", KeyEvent.VK_F5, 0, this::compileAction));
        run.add(menuItem("Ejecutar", KeyEvent.VK_F6, 0, this::executeAction));
        run.add(menuItem("Limpiar consola", KeyEvent.VK_L, InputEvent.CTRL_DOWN_MASK,
                () -> outputPanel.getLog().clear()));
        bar.add(run);

        JMenu help = new JMenu("Ayuda");
        help.add(menuItem("Atajos de teclado", this::showShortcuts));
        help.add(menuItem("Acerca de c3d_Resistance", this::showAbout));
        bar.add(help);

        return bar;
    }

    private void wireExplorer() {
        explorer.setOnOpenFile(this::openFile);
        explorer.setOnNewFile(this::createFileIn);
        explorer.setOnNewFolder(this::createFolderIn);
        explorer.setOnRename(this::renamePath);
        explorer.setOnDelete(this::deletePath);
        explorer.setOnDownload(this::downloadPath);
        explorer.setOnStatus(statusBar::setMessage);
        explorer.setOnRefresh(() -> {
            Path root = explorer.getRootPath();
            if (root != null) {
                explorer.setRoot(root);
                statusBar.setMessage("Explorador actualizado.");
            }
        });
    }

    private void wireEditorTabs() {
        editorTabs.setOnActiveEditorChanged(editor -> {
            if (editor == null) {
                statusBar.setLanguage("Sin archivo");
                statusBar.setCaret(1, 1);
            } else {
                statusBar.setLanguage(LanguageTokenMakerFactory.displayName(editor.getFile()));
                statusBar.setCaret(editor.getCaretLine(), editor.getCaretColumn());
            }
        });
    }

    private void loadDemoData() {
        outputPanel.getProblems().clear();
        outputPanel.getSymbols().clear();
        outputPanel.getTipos().clear();
        outputPanel.getQuadruples().clear();
        outputPanel.getCViewer().setContent("");
        outputPanel.getRiscvViewer().setContent("");
        outputPanel.getLog().info("Bienvenido a c3d_Resistance.");
        outputPanel.getLog().info("Abre una carpeta de trabajo para comenzar.");
        outputPanel.getLog().success("Entorno listo.");
    }

    private void newFileAction() {
        Path directory = workspaceRoot;
        if (directory == null) {
            int choice = JOptionPane.showConfirmDialog(this,
                    "No hay una carpeta abierta.\n¿Deseas seleccionar una ahora?",
                    "Nuevo archivo", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
            openFolderAction();
            directory = workspaceRoot;
            if (directory == null) {
                return;
            }
        }
        createFileIn(directory);
    }

    private void newFolderAction() {
        Path directory = workspaceRoot;
        if (directory == null) {
            int choice = JOptionPane.showConfirmDialog(this,
                    "No hay una carpeta abierta.\n¿Deseas seleccionar una ahora?",
                    "Nueva carpeta", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
            openFolderAction();
            directory = workspaceRoot;
            if (directory == null) {
                return;
            }
        }
        createFolderIn(directory);
    }

    private void createFileIn(Path directory) {
        String name = NewFileDialog.showDialog(this, ".y");
        if (name == null) {
            return;
        }
        try {
            Path file = WorkspaceManager.createFile(directory, name, ".y");
            explorer.refreshDirectory(directory);
            openFile(file);
            statusBar.setMessage("Archivo creado: " + file.getFileName());
            outputPanel.getLog().success("Archivo creado: " + file);
        } catch (IOException ex) {
            showError("No se pudo crear el archivo.", ex);
        }
    }

    private void createFolderIn(Path directory) {
        String name = JOptionPane.showInputDialog(this, "Nombre de la carpeta:",
                "Nueva carpeta", JOptionPane.QUESTION_MESSAGE);
        if (name == null) {
            return;
        }
        try {
            Path folder = WorkspaceManager.createDirectory(directory, name);
            explorer.refreshDirectory(directory);
            statusBar.setMessage("Carpeta creada: " + folder.getFileName());
            outputPanel.getLog().success("Carpeta creada: " + folder);
        } catch (IOException ex) {
            showError("No se pudo crear la carpeta.", ex);
        }
    }

    private void openFileAction() {
        Path file = WorkspaceManager.chooseFile(this);
        if (file != null) {
            openFile(file);
        }
    }

    private void openFile(Path file) {
        if (editorTabs.openFile(file)) {
            statusBar.setMessage("Archivo abierto: " + file.getFileName());
            outputPanel.getLog().info("Archivo abierto: " + file);
        }
    }

    private void openFolderAction() {
        Path directory = WorkspaceManager.chooseFolder(this);
        if (directory == null) {
            return;
        }
        workspaceRoot = directory.toAbsolutePath().normalize();
        explorer.setRoot(workspaceRoot);
        setTitle("c3d_Resistance - " + displayName(workspaceRoot));
        statusBar.setMessage("Carpeta abierta: " + workspaceRoot);
        outputPanel.getLog().info("Carpeta de trabajo: " + workspaceRoot);
    }

    private void saveAction() {
        if (editorTabs.getSelectedEditor() == null) {
            statusBar.setMessage("No hay un archivo activo para guardar.");
            return;
        }
        if (editorTabs.saveCurrent()) {
            statusBar.setMessage("Archivo guardado.");
            outputPanel.getLog().success("Archivo guardado.");
        }
    }

    private void saveAsAction() {
        if (editorTabs.getSelectedEditor() == null) {
            statusBar.setMessage("No hay un archivo activo para guardar.");
            return;
        }
        if (editorTabs.saveCurrentAs()) {
            statusBar.setMessage("Archivo guardado.");
            outputPanel.getLog().success("Archivo guardado con un nuevo nombre.");
        }
    }

    private void closeTabAction() {
        if (editorTabs.getSelectedEditor() == null) {
            statusBar.setMessage("No hay una pestaña abierta.");
            return;
        }
        if (editorTabs.closeCurrent()) {
            statusBar.setMessage("Pestaña cerrada.");
        }
    }

    private void exitAction() {
        if (editorTabs.canCloseAll()) {
            dispose();
        }
    }

    private void compileAction() {
        EditorPanel editor = editorTabs.getSelectedEditor();
        if (editor == null) {
            outputPanel.getLog().warning("Abre un archivo antes de compilar.");
            outputPanel.selectTab(1);
            statusBar.setMessage("No hay un archivo activo para compilar.");
            return;
        }
        String name = editor.getFile().getFileName().toString();
        outputPanel.getLog().info("Compilando " + name + "...");
        outputPanel.getProblems().clear();
        outputPanel.getSymbols().clear();
        outputPanel.getTipos().clear();
        outputPanel.getQuadruples().clear();
        outputPanel.getCViewer().setContent("");
        outputPanel.getRiscvViewer().setContent("");

        try {
            ResultadoCompilacion resultado = servicioCompilacion.compilar(editor.getFile(), editor.getText());
            List<ProblemsPanel.Problem> problemas = new ArrayList<>();
            for (ErrorCompilacion error : resultado.getErrores()) {
                problemas.add(new ProblemsPanel.Problem(tipoError(error), error.getArchivo(), error.getMensaje(), error.getLinea(), error.getColumna()));
            }
            outputPanel.getProblems().setProblems(problemas);
            outputPanel.getSymbols().setRows(resultado.getSimbolos().toArray(new Object[0][]));
            outputPanel.getTipos().setRows(resultado.getTipos().toArray(new Object[0][]));
            outputPanel.getQuadruples().setRows(construirFilasCuadruplas(resultado.getCuadruplas()));
            outputPanel.getCViewer().setContent(resultado.getCodigoC());
            outputPanel.getCViewer().setOnPrimaryAction(() -> compileC(editor.getFile(), resultado.getCodigoC()));
            outputPanel.getRiscvViewer().setOnPrimaryAction(() -> runC(editor.getFile()));

            if (resultado.hayErrores()) {
                outputPanel.getLog().error("Compilacion finalizada con " + resultado.getErrores().size() + " error(es).");
                outputPanel.selectTab(0);
                statusBar.setMessage("Compilacion con errores: " + name);
                return;
            }
            outputPanel.getLog().success("Analisis semantico completado.");
            outputPanel.selectTab(1);
            statusBar.setMessage("Analisis semantico completado: " + name);
        } catch (RuntimeException ex) {
            String mensaje = ex.getMessage();
            if (mensaje == null || mensaje.isBlank()) {
                mensaje = ex.getClass().getSimpleName();
            }
            outputPanel.getLog().error("Error interno al compilar: " + mensaje);
            outputPanel.getProblems().setProblems(List.of(new ProblemsPanel.Problem("Compilación", name, mensaje, 0, 0)));
            outputPanel.selectTab(0);
            statusBar.setMessage("Error interno al compilar: " + name);
        }
    }

    private void executeAction() {
        EditorPanel editor = editorTabs.getSelectedEditor();
        if (editor == null) {
            outputPanel.getLog().warning("Abre un archivo antes de ejecutar.");
            outputPanel.selectTab(1);
            statusBar.setMessage("No hay un archivo activo para ejecutar.");
            return;
        }
        String name = editor.getFile().getFileName().toString();
        outputPanel.getLog().info("Compilando y ejecutando " + name + "...");
        outputPanel.getProblems().clear();
        outputPanel.getSymbols().clear();
        outputPanel.getTipos().clear();
        outputPanel.getQuadruples().clear();
        outputPanel.getCViewer().setContent("");
        outputPanel.getRiscvViewer().setContent("");

        ResultadoCompilacion resultado;
        try {
            resultado = servicioCompilacion.compilar(editor.getFile(), editor.getText());
        } catch (RuntimeException ex) {
            String mensaje = ex.getMessage() == null || ex.getMessage().isBlank()
                    ? ex.getClass().getSimpleName() : ex.getMessage();
            outputPanel.getLog().error("Error interno al compilar: " + mensaje);
            outputPanel.getProblems().setProblems(List.of(new ProblemsPanel.Problem("Compilacion", name, mensaje, 0, 0)));
            outputPanel.selectTab(0);
            statusBar.setMessage("Error interno al compilar: " + name);
            return;
        }
        List<ProblemsPanel.Problem> problemas = new ArrayList<>();
        for (ErrorCompilacion error : resultado.getErrores()) {
            problemas.add(new ProblemsPanel.Problem(tipoError(error), error.getArchivo(), error.getMensaje(), error.getLinea(), error.getColumna()));
        }
        outputPanel.getProblems().setProblems(problemas);
        outputPanel.getSymbols().setRows(resultado.getSimbolos().toArray(new Object[0][]));
        outputPanel.getTipos().setRows(resultado.getTipos().toArray(new Object[0][]));
        outputPanel.getQuadruples().setRows(construirFilasCuadruplas(resultado.getCuadruplas()));
        outputPanel.getCViewer().setContent(resultado.getCodigoC());
        outputPanel.getCViewer().setOnPrimaryAction(() -> compileC(editor.getFile(), resultado.getCodigoC()));
        outputPanel.getRiscvViewer().setOnPrimaryAction(() -> runC(editor.getFile()));

        if (resultado.hayErrores()) {
            outputPanel.getLog().error("No se puede ejecutar: " + resultado.getErrores().size() + " error(es) de compilacion.");
            outputPanel.selectTab(0);
            statusBar.setMessage("Ejecucion cancelada por errores: " + name);
            return;
        }
        outputPanel.getLog().success("Analisis semantico completado. Ejecutando " + resultado.getCuadruplas().size() + " cuadruplas...");
        outputPanel.selectTab(1);
        statusBar.setMessage("Ejecutando: " + name);

        Thread hilo = new Thread(() -> {
            InterpreteC3D interprete = new InterpreteC3D(resultado.getCuadruplas(), outputPanel.getLog());
            interprete.ejecutar();
            SwingUtilities.invokeLater(() -> {
                outputPanel.getLog().print("\n");
                if (interprete.getMensajeError() != null) {
                    outputPanel.getLog().error(interprete.getMensajeError());
                    statusBar.setMessage("Ejecucion con errores: " + name);
                } else {
                    outputPanel.getLog().success("Ejecucion finalizada.");
                    statusBar.setMessage("Ejecucion finalizada: " + name);
                }
            });
        }, "interprete-c3d");
        hilo.setDaemon(true);
        hilo.start();
    }

    private void compileC(Path sourceFile, String cCode) {
        String baseName = sourceFile.getFileName().toString();
        int dot = baseName.lastIndexOf('.');
        if (dot > 0) {
            baseName = baseName.substring(0, dot);
        }
        String displayName = sourceFile.getFileName().toString();
        Path workDir = sourceFile.toAbsolutePath().getParent();
        if (workDir == null) {
            workDir = Paths.get(".");
        }
        Path genDir = workDir.resolve("Generado");
        Path cFile = genDir.resolve(baseName + "_generated.c");
        Path exeFile = genDir.resolve(baseName + "_generated" + (isWindows() ? ".exe" : ""));

        try {
            if (!Files.exists(genDir)) {
                Files.createDirectories(genDir);
            }
            WorkspaceManager.write(cFile, cCode);
            outputPanel.getLog().info("Codigo C guardado en: " + cFile.getFileName());

            List<String> gccCmd = new ArrayList<>();
            gccCmd.add("gcc");
            gccCmd.add("-o");
            gccCmd.add(exeFile.toString());
            gccCmd.add(cFile.toString());
            outputPanel.getLog().info("Compilando: gcc -o " + exeFile.getFileName() + " " + cFile.getFileName());

            ProcessBuilder pb = new ProcessBuilder(gccCmd);
            pb.directory(workDir.toFile());
            pb.redirectErrorStream(true);
            Process gccProcess = pb.start();
            String gccOutput = readProcessOutput(gccProcess);
            int gccExit = gccProcess.waitFor();

            if (gccExit != 0) {
                outputPanel.getLog().error("GCC fallo (codigo " + gccExit + "):");
                for (String line : gccOutput.lines().toList()) {
                    if (!line.isBlank()) {
                        outputPanel.getLog().error("  " + line);
                    }
                }
                outputPanel.selectTab(0);
                statusBar.setMessage("Error al compilar C con GCC.");
                return;
            }
            outputPanel.getLog().success("Compilacion C completada. Ejecutable en: " + genDir.getFileName());
            outputPanel.selectTab(1);
            statusBar.setMessage("Compilacion C completada: " + displayName);

        } catch (IOException ex) {
            outputPanel.getLog().error("No se pudo escribir el codigo C: " + ex.getMessage());
            outputPanel.selectTab(0);
            statusBar.setMessage("Error de E/S al compilar C: " + displayName);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            outputPanel.getLog().error("Compilacion de C interrumpida.");
            outputPanel.selectTab(0);
            statusBar.setMessage("Compilacion de C interrumpida: " + displayName);
        }
    }

    private void runC(Path sourceFile) {
        String baseName = sourceFile.getFileName().toString();
        int dot = baseName.lastIndexOf('.');
        if (dot > 0) {
            baseName = baseName.substring(0, dot);
        }
        String displayName = sourceFile.getFileName().toString();
        Path workDir = sourceFile.toAbsolutePath().getParent();
        if (workDir == null) {
            workDir = Paths.get(".");
        }
        Path exeFile = workDir.resolve("Generado").resolve(baseName + "_generated" + (isWindows() ? ".exe" : ""));

        try {
            if (!Files.exists(exeFile)) {
                outputPanel.getLog().error("No se encontro el ejecutable. Compile el codigo C primero.");
                outputPanel.selectTab(0);
                statusBar.setMessage("Ejecutable no encontrado: " + displayName);
                return;
            }

            List<String> runCmd = new ArrayList<>();
            runCmd.add(exeFile.toString());
            ProcessBuilder runPb = new ProcessBuilder(runCmd);
            runPb.directory(workDir.toFile());
            runPb.redirectErrorStream(true);
            Process runProcess = runPb.start();

            String runOutput = readProcessOutput(runProcess);
            int runExit = runProcess.waitFor();

            for (String line : runOutput.lines().toList()) {
                if (!line.isBlank()) {
                    outputPanel.getLog().info("> " + line);
                }
            }

            if (runExit == 0) {
                outputPanel.getLog().success("Programa terminado correctamente (codigo de salida: 0).");
            } else {
                outputPanel.getLog().warning("Programa termino con codigo de salida: " + runExit + ".");
            }
            outputPanel.selectTab(1);
            statusBar.setMessage("Ejecucion finalizada: " + displayName);

        } catch (IOException ex) {
            outputPanel.getLog().error("No se pudo ejecutar el codigo C: " + ex.getMessage());
            outputPanel.selectTab(0);
            statusBar.setMessage("Error de E/S al ejecutar C: " + displayName);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            outputPanel.getLog().error("Ejecucion de C interrumpida.");
            outputPanel.selectTab(0);
            statusBar.setMessage("Ejecucion de C interrumpida: " + displayName);
        }
    }

    private String readProcessOutput(Process process) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
        }
        return sb.toString();
    }

    private boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase().contains("win");
    }

    private String tipoError(ErrorCompilacion error) {
        return switch (error.getTipo()) {
            case LEXICO -> "Léxico";
            case SINTACTICO -> "Sintáctico";
            case SEMANTICO -> "Semántico";
        };
    }

    private Object[][] construirFilasCuadruplas(List<Cuadrupla> cuadruplas) {
        Object[][] filas = new Object[cuadruplas.size()][5];
        for (int i = 0; i < cuadruplas.size(); i++) {
            Cuadrupla cuadrupla = cuadruplas.get(i);
            filas[i][0] = i + 1;
            filas[i][1] = cuadrupla.getOperacion() == null ? "-" : cuadrupla.getOperacion();
            filas[i][2] = textoOperando(cuadrupla.getArg1());
            filas[i][3] = textoOperando(cuadrupla.getArg2());
            filas[i][4] = textoOperando(cuadrupla.getResultado());
        }
        return filas;
    }

    private String textoOperando(cunoc.compi2.c3d_resistance.c3d.Operando operando) {
        if (operando == null || operando.getValor() == null || operando.getValor().isBlank()) {
            return "-";
        }
        return operando.getValor();
    }

    private void renamePath(Path path) {
        String current = path.getFileName().toString();
        String name = (String) JOptionPane.showInputDialog(this, "Nuevo nombre:",
                "Renombrar", JOptionPane.QUESTION_MESSAGE, null, null, current);
        if (name == null || name.trim().equals(current)) {
            return;
        }
        try {
            Path renamed = WorkspaceManager.rename(path, name);
            editorTabs.renameOpenFile(path, renamed);
            explorer.refreshDirectory(path.getParent());
            statusBar.setMessage("Renombrado: " + renamed.getFileName());
            outputPanel.getLog().success("Renombrado: " + path.getFileName() + " -> " + renamed.getFileName());
        } catch (IOException ex) {
            showError("No se pudo renombrar el elemento.", ex);
        }
    }

    private void deletePath(Path path) {
        int choice = JOptionPane.showConfirmDialog(this,
                "¿Eliminar \"" + path.getFileName() + "\"?\nEsta acción no se puede deshacer.",
                "Eliminar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        if (!editorTabs.closeFile(path)) {
            return;
        }
        try {
            WorkspaceManager.delete(path);
            explorer.refreshDirectory(path.getParent());
            statusBar.setMessage("Eliminado: " + path.getFileName());
            outputPanel.getLog().warning("Eliminado: " + path);
        } catch (IOException ex) {
            showError("No se pudo eliminar el elemento.", ex);
        }
    }

    private void downloadPath(Path path) {
        try {
            if (WorkspaceManager.download(path, this)) {
                statusBar.setMessage("Descarga completada: " + path.getFileName());
                outputPanel.getLog().success("Descarga completada: " + path);
            }
        } catch (IOException ex) {
            showError("No se pudo descargar el elemento.", ex);
        }
    }

    private void navigateTo(int line, int column) {
        EditorPanel editor = editorTabs.getSelectedEditor();
        if (editor != null) {
            editor.goTo(line, column);
            statusBar.setMessage("Saltando a línea " + line + ", columna " + column + ".");
        }
    }

    private void undoAction() {
        RSyntaxTextArea area = currentArea();
        if (area != null && area.canUndo()) {
            area.undoLastAction();
        }
    }

    private void redoAction() {
        RSyntaxTextArea area = currentArea();
        if (area != null && area.canRedo()) {
            area.redoLastAction();
        }
    }

    private void findAction() {
        RSyntaxTextArea area = currentArea();
        if (area == null) {
            statusBar.setMessage("Abre un archivo para buscar.");
            return;
        }
        String query = JOptionPane.showInputDialog(this, "Buscar:", "Buscar en el archivo",
                JOptionPane.QUESTION_MESSAGE);
        if (query == null || query.isBlank()) {
            return;
        }
        String text = area.getText();
        int start = Math.max(area.getSelectionEnd(), 0);
        int index = text.toLowerCase().indexOf(query.toLowerCase(), start);
        if (index < 0) {
            index = text.toLowerCase().indexOf(query.toLowerCase());
        }
        if (index < 0) {
            statusBar.setMessage("No se encontró \"" + query + "\".");
            return;
        }
        area.setSelectionStart(index);
        area.setSelectionEnd(index + query.length());
        area.requestFocusInWindow();
        statusBar.setMessage("Coincidencia encontrada en la posición " + (index + 1) + ".");
    }

    private void editorCommand(Consumer<RSyntaxTextArea> command) {
        RSyntaxTextArea area = currentArea();
        if (area != null) {
            command.accept(area);
        }
    }

    private RSyntaxTextArea currentArea() {
        EditorPanel editor = editorTabs.getSelectedEditor();
        return editor == null ? null : editor.getTextArea();
    }

    private void toggleTheme() {
        themeManager.toggle(this);
        refreshTheme();
        statusBar.setMessage("Tema " + (themeManager.isDark() ? "oscuro" : "claro") + " aplicado.");
    }

    private void refreshTheme() {
        boolean dark = themeManager.isDark();
        editorTabs.applyTheme(dark);
        outputPanel.applyTheme(dark);
        statusBar.setTheme(dark ? "Oscuro" : "Claro");
        updateThemeButton();
    }

    private void updateThemeButton() {
        if (themeButton == null) {
            return;
        }
        boolean dark = themeManager.isDark();
        themeButton.setText(dark ? "Tema claro" : "Tema oscuro");
        themeButton.setIcon(dark ? Icons.sun() : Icons.moon());
        themeButton.setToolTipText(dark ? "Cambiar a tema claro" : "Cambiar a tema oscuro");
    }

    private void showPreferences() {
        PreferencesDialog dialog = new PreferencesDialog(this, themeManager.isDark(),
                editorFont.getFamily(), editorFont.getSize());
        dialog.setVisible(true);
        if (!dialog.isAccepted()) {
            return;
        }
        editorFont = new Font(dialog.getFontFamily(), Font.PLAIN, dialog.getFontSize());
        editorTabs.applyFont(editorFont);
        outputPanel.applyFont(editorFont);
        if (dialog.isDark() != themeManager.isDark()) {
            themeManager.setDark(dialog.isDark(), this);
            refreshTheme();
        }
        statusBar.setMessage("Preferencias aplicadas.");
    }

    private void showAbout() {
        new AboutDialog(this).setVisible(true);
    }

    private void showShortcuts() {
        String html = "<html><b>Atajos de teclado</b><br><br>"
                + "Ctrl+N: nuevo archivo<br>"
                + "Ctrl+Shift+N: nueva carpeta<br>"
                + "Ctrl+O: abrir archivo<br>"
                + "Ctrl+Shift+O: abrir carpeta<br>"
                + "Ctrl+S: guardar<br>"
                + "Ctrl+Shift+S: guardar como<br>"
                + "Ctrl+W: cerrar pestaña<br>"
                + "Ctrl+F: buscar<br>"
                + "F5: compilar<br>"
                + "Ctrl+1..6: cambiar panel inferior</html>";
        JOptionPane.showMessageDialog(this, html, "Atajos de teclado", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message, Exception ex) {
        JOptionPane.showMessageDialog(this, message + "\n\n" + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        outputPanel.getLog().error(message + " " + ex.getMessage());
    }

    private JButton toolButton(String text, javax.swing.Icon icon, Runnable action) {
        JButton button = new JButton(text, icon);
        button.setFocusable(false);
        button.setToolTipText(text);
        button.putClientProperty("JButton.buttonType", "toolBarButton");
        button.addActionListener(e -> action.run());
        return button;
    }

    private JMenuItem menuItem(String text, Runnable action) {
        JMenuItem item = new JMenuItem(text);
        item.addActionListener(e -> action.run());
        return item;
    }

    private JMenuItem menuItem(String text, int key, int modifiers, Runnable action) {
        JMenuItem item = menuItem(text, action);
        item.setAccelerator(KeyStroke.getKeyStroke(key, modifiers));
        return item;
    }

    private static String displayName(Path path) {
        Path name = path.getFileName();
        return name == null ? path.toString() : name.toString();
    }

    private static Color borderColor() {
        Color color = UIManager.getColor("Component.borderColor");
        return color != null ? color : new Color(0x3C4048);
    }
}
