package cunoc.compi2.c3d_resistance.ui.panels;

import cunoc.compi2.c3d_resistance.ui.util.Icons;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Reader;
import java.lang.reflect.InvocationTargetException;
import java.nio.charset.Charset;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JTextPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultStyledDocument;
import javax.swing.text.Style;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

public final class LogPanel extends JPanel {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final Color SUCCESS = new Color(0x3FB27F);
    private static final Color WARNING = new Color(0xE3A33B);
    private static final Color ERROR = new Color(0xE06C5A);
    private static final Color MUTED = new Color(0x8A94A6);
    private static final Color ENTRADA = new Color(0x3B82F6);
    private static final int MAXIMO = 200_000;

    private final JTextPane textPane;
    private final StyledDocument document;
    private final JTextField entrada = new JTextField();
    private final JButton detener = new JButton("Detener");
    private volatile Process proceso;

    public LogPanel() {
        super(new BorderLayout());
        document = new DefaultStyledDocument();
        textPane = new JTextPane(document);
        textPane.setEditable(false);
        textPane.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        textPane.setFont(new Font("Consolas", Font.PLAIN, 12));

        JButton clearButton = new JButton(Icons.trash());
        clearButton.setToolTipText("Limpiar consola");
        clearButton.setFocusable(false);
        clearButton.putClientProperty("JButton.buttonType", "toolBarButton");
        clearButton.addActionListener(e -> clear());

        detener.setToolTipText("Detener el programa en ejecución");
        detener.setFocusable(false);
        detener.setEnabled(false);
        detener.putClientProperty("JButton.buttonType", "toolBarButton");
        detener.addActionListener(e -> detener());

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        botones.add(detener);
        botones.add(clearButton);

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        toolbar.add(botones, BorderLayout.EAST);

        JScrollPane scrollPane = new JScrollPane(textPane);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        entrada.setEnabled(false);
        entrada.setFont(textPane.getFont());
        entrada.addActionListener(e -> enviar());
        JPanel barraEntrada = new JPanel(new BorderLayout(8, 0));
        barraEntrada.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        barraEntrada.add(new JLabel("Entrada (Enter para enviar):"), BorderLayout.WEST);
        barraEntrada.add(entrada, BorderLayout.CENTER);

        add(toolbar, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(barraEntrada, BorderLayout.SOUTH);
        createStyles();
        // Sin esto, un programa esperando datos seguiria vivo despues de cerrar el IDE.
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            Process actual = proceso;
            if (actual != null) {
                actual.destroyForcibly();
            }
        }));
    }

    /** Ejecuta el comando mostrando su salida aqui y enviandole lo que se escriba en la entrada. */
    public void ejecutar(List<String> comando) {
        detener();
        Process nuevo;
        try {
            nuevo = new ProcessBuilder(comando).redirectErrorStream(true).start();
        } catch (IOException e) {
            error("No se pudo ejecutar: " + e.getMessage());
            return;
        }
        proceso = nuevo;
        entrada.setEnabled(true);
        detener.setEnabled(true);
        SwingUtilities.invokeLater(entrada::requestFocusInWindow);
        Thread lector = new Thread(() -> leerSalida(nuevo), "salida-programa");
        lector.setDaemon(true);
        lector.start();
    }

    public void detener() {
        Process actual = proceso;
        if (actual == null) {
            return;
        }
        finalizar();
        actual.destroyForcibly();
        try {
            // Hay que esperar: Windows no deja recompilar un .exe que aun esta abierto.
            actual.waitFor(2, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        warning("Programa detenido.");
    }

    private void finalizar() {
        proceso = null;
        entrada.setText("");
        entrada.setEnabled(false);
        detener.setEnabled(false);
    }

    private void leerSalida(Process actual) {
        try (Reader lectura = new InputStreamReader(actual.getInputStream(), Charset.defaultCharset())) {
            char[] bloque = new char[4096];
            int leidos;
            while ((leidos = lectura.read(bloque)) >= 0) {
                String texto = new String(bloque, 0, leidos).replace("\r", "");
                // Esperar a la interfaz evita que un ciclo sin fin la sature.
                SwingUtilities.invokeAndWait(() -> {
                    if (proceso == actual) {
                        escribir(texto, "info");
                    }
                });
            }
            int codigo = actual.waitFor();
            SwingUtilities.invokeLater(() -> {
                if (proceso != actual) {
                    return;
                }
                finalizar();
                if (codigo == 0) {
                    success("Programa terminado (código 0).");
                } else {
                    error("Programa terminado con código " + codigo + ".");
                }
            });
        } catch (IOException | InvocationTargetException e) {
            SwingUtilities.invokeLater(() -> {
                if (proceso == actual) {
                    detener();
                }
            });
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void enviar() {
        Process actual = proceso;
        if (actual == null) {
            return;
        }
        String linea = entrada.getText();
        entrada.setText("");
        escribir(linea + "\n", "entrada");
        try {
            OutputStream destino = actual.getOutputStream();
            destino.write((linea + "\n").getBytes(Charset.defaultCharset()));
            destino.flush();
        } catch (IOException e) {
            warning("El programa ya no recibe datos.");
        }
    }

    public void info(String message) {
        append(message, "info");
    }

    public void success(String message) {
        append(message, "success");
    }

    public void warning(String message) {
        append(message, "warning");
    }

    public void error(String message) {
        append(message, "error");
    }

    public void clear() {
        try {
            document.remove(0, document.getLength());
        } catch (BadLocationException ignored) {
        }
    }

    public void applyTheme(boolean dark) {
        Style info = document.getStyle("info");
        StyleConstants.setForeground(info, foreground());
        textPane.setBackground(background());
        textPane.setForeground(foreground());
        textPane.repaint();
    }

    public void applyFont(Font font) {
        entrada.setFont(font);
        for (String name : new String[]{"info", "success", "warning", "error", "timestamp", "entrada"}) {
            Style style = document.getStyle(name);
            StyleConstants.setFontFamily(style, font.getFamily());
            StyleConstants.setFontSize(style, name.equals("timestamp") ? Math.max(10, font.getSize() - 1) : font.getSize());
        }
    }

    private void append(String message, String styleName) {
        // La salida de un programa puede haber dejado la linea a medias.
        if (document.getLength() > 0 && !textoFinal().equals("\n")) {
            escribir("\n", "info");
        }
        escribir("[" + LocalTime.now().format(TIME) + "] ", "timestamp");
        escribir(message + "\n", styleName);
    }

    private String textoFinal() {
        try {
            return document.getText(document.getLength() - 1, 1);
        } catch (BadLocationException e) {
            return "\n";
        }
    }

    private void escribir(String texto, String styleName) {
        try {
            document.insertString(document.getLength(), texto, document.getStyle(styleName));
            if (document.getLength() > MAXIMO) {
                document.remove(0, document.getLength() - MAXIMO / 2);
            }
            textPane.setCaretPosition(document.getLength());
        } catch (BadLocationException ignored) {
        }
    }

    private void createStyles() {
        Style base = document.addStyle("base", null);
        StyleConstants.setFontFamily(base, "Consolas");
        StyleConstants.setFontSize(base, 12);

        Style timestamp = document.addStyle("timestamp", base);
        StyleConstants.setForeground(timestamp, MUTED);

        Style info = document.addStyle("info", base);
        StyleConstants.setForeground(info, foreground());

        Style success = document.addStyle("success", base);
        StyleConstants.setForeground(success, SUCCESS);

        Style warning = document.addStyle("warning", base);
        StyleConstants.setForeground(warning, WARNING);

        Style error = document.addStyle("error", base);
        StyleConstants.setForeground(error, ERROR);

        Style escrito = document.addStyle("entrada", base);
        StyleConstants.setForeground(escrito, ENTRADA);

        textPane.setBackground(background());
        textPane.setForeground(foreground());
    }

    private static Color foreground() {
        Color color = UIManager.getColor("Label.foreground");
        return color != null ? color : new Color(0x1F2328);
    }

    private static Color background() {
        Color color = UIManager.getColor("TextArea.background");
        return color != null ? color : new Color(0xFFFFFF);
    }
}
