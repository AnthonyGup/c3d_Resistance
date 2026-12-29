package cunoc.compi2.c3d_resistance.ui.dialogs;

import cunoc.compi2.c3d_resistance.ui.panels.EditorPanel;
import java.awt.BorderLayout;
import java.awt.Frame;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Reader;
import java.nio.charset.Charset;
import java.nio.file.Path;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Ejecuta el programa compilado dejando su entrada abierta para que el usuario escriba. */
public final class ConsolaDialog extends JDialog {

    private final JTextArea salida = new JTextArea(20, 70);
    private final JTextField entrada = new JTextField();
    private Process proceso;

    public ConsolaDialog(Frame padre, Path ejecutable) {
        super(padre, "Ejecución del programa", false);
        salida.setEditable(false);
        salida.setFont(EditorPanel.defaultEditorFont());
        entrada.setFont(EditorPanel.defaultEditorFont());
        entrada.addActionListener(e -> enviar());

        JPanel abajo = new JPanel(new BorderLayout(8, 0));
        abajo.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        abajo.add(new JLabel("Entrada (Enter para enviar):"), BorderLayout.WEST);
        abajo.add(entrada, BorderLayout.CENTER);
        add(new JScrollPane(salida), BorderLayout.CENTER);
        add(abajo, BorderLayout.SOUTH);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                if (proceso != null) {
                    proceso.destroyForcibly();
                }
            }

            @Override
            public void windowOpened(WindowEvent e) {
                entrada.requestFocusInWindow();
            }
        });
        pack();
        setLocationRelativeTo(padre);
        iniciar(ejecutable);
    }

    private void iniciar(Path ejecutable) {
        try {
            proceso = new ProcessBuilder(ejecutable.toString()).redirectErrorStream(true).start();
        } catch (IOException e) {
            agregar("No se pudo ejecutar: " + e.getMessage());
            entrada.setEnabled(false);
            return;
        }
        Thread lector = new Thread(this::leerSalida, "salida-programa");
        lector.setDaemon(true);
        lector.start();
    }

    private void leerSalida() {
        try (Reader lectura = new InputStreamReader(proceso.getInputStream(), Charset.defaultCharset())) {
            char[] bloque = new char[1024];
            int leidos;
            while ((leidos = lectura.read(bloque)) >= 0) {
                agregar(new String(bloque, 0, leidos).replace("\r", ""));
            }
            int codigo = proceso.waitFor();
            agregar("\n--- Programa terminado (código " + codigo + ") ---\n");
        } catch (IOException e) {
            agregar("\n--- Ejecución detenida ---\n");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        SwingUtilities.invokeLater(() -> entrada.setEnabled(false));
    }

    private void enviar() {
        String linea = entrada.getText();
        entrada.setText("");
        agregar(linea + "\n");
        try {
            OutputStream destino = proceso.getOutputStream();
            destino.write((linea + "\n").getBytes(Charset.defaultCharset()));
            destino.flush();
        } catch (IOException e) {
            agregar("--- El programa ya no recibe datos ---\n");
        }
    }

    private void agregar(String texto) {
        SwingUtilities.invokeLater(() -> {
            salida.append(texto);
            salida.setCaretPosition(salida.getDocument().getLength());
        });
    }
}
