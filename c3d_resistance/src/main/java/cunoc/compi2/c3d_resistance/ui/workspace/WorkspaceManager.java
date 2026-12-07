package cunoc.compi2.c3d_resistance.ui.workspace;

import java.awt.Component;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;

public final class WorkspaceManager {

    private static final String INVALID_NAME = "[\\\\/:*?\"<>|]";

    private WorkspaceManager() {
    }

    public static Path chooseFolder(Component parent) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Seleccionar carpeta de trabajo");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setAcceptAllFileFilterUsed(false);
        if (chooser.showOpenDialog(parent) == JFileChooser.APPROVE_OPTION) {
            return chooser.getSelectedFile().toPath();
        }
        return null;
    }

    public static Path chooseFile(Component parent) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Abrir archivo");
        chooser.setAcceptAllFileFilterUsed(true);
        chooser.setFileFilter(new FileNameExtensionFilter(
                "Archivos de código (*.y, *.z, *.pig, *.c, *.s)", "y", "z", "pig", "c", "s", "asm"));
        if (chooser.showOpenDialog(parent) == JFileChooser.APPROVE_OPTION) {
            return chooser.getSelectedFile().toPath();
        }
        return null;
    }

    public static Path chooseSaveFile(Component parent, String suggestedName) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Guardar archivo");
        chooser.setAcceptAllFileFilterUsed(true);
        chooser.setFileFilter(new FileNameExtensionFilter(
                "Archivos de código (*.y, *.z, *.pig, *.c, *.s)", "y", "z", "pig", "c", "s", "asm"));
        if (suggestedName != null && !suggestedName.isBlank()) {
            chooser.setSelectedFile(new File(suggestedName));
        }
        if (chooser.showSaveDialog(parent) == JFileChooser.APPROVE_OPTION) {
            return chooser.getSelectedFile().toPath();
        }
        return null;
    }

    public static String read(Path file) throws IOException {
        return Files.readString(file, StandardCharsets.UTF_8);
    }

    public static void write(Path file, String content) throws IOException {
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.writeString(file, content, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
    }

    public static Path createFile(Path directory, String rawName, String defaultExtension) throws IOException {
        String name = sanitizeName(rawName);
        if (name == null) {
            throw new IOException("El nombre del archivo no es válido.");
        }
        if (!name.contains(".")) {
            name = name + defaultExtension;
        }
        Path target = safeResolve(directory, name);
        Files.createDirectories(directory);
        if (Files.exists(target)) {
            throw new IOException("Ya existe un archivo con ese nombre.");
        }
        Files.createFile(target);
        return target;
    }

    public static Path createDirectory(Path directory, String rawName) throws IOException {
        String name = sanitizeName(rawName);
        if (name == null) {
            throw new IOException("El nombre de la carpeta no es válido.");
        }
        Path target = safeResolve(directory, name);
        Files.createDirectories(directory);
        if (Files.exists(target)) {
            throw new IOException("Ya existe una carpeta con ese nombre.");
        }
        return Files.createDirectory(target);
    }

    public static Path rename(Path source, String rawName) throws IOException {
        String name = sanitizeName(rawName);
        if (name == null) {
            throw new IOException("El nombre no es válido.");
        }
        Path target = source.resolveSibling(name);
        if (Files.exists(target)) {
            throw new IOException("Ya existe un elemento con ese nombre.");
        }
        return Files.move(source, target);
    }

    public static void delete(Path path) throws IOException {
        if (!Files.exists(path)) {
            return;
        }
        if (Files.isDirectory(path)) {
            try (Stream<Path> walk = Files.walk(path)) {
                List<Path> paths = walk.sorted(Comparator.reverseOrder()).toList();
                for (Path current : paths) {
                    Files.deleteIfExists(current);
                }
            }
        } else {
            Files.deleteIfExists(path);
        }
    }

    public static boolean download(Path source, Component parent) throws IOException {
        String suggested = Files.isDirectory(source)
                ? source.getFileName().toString() + ".zip"
                : source.getFileName().toString();
        Path target = chooseSaveFile(parent, suggested);
        if (target == null) {
            return false;
        }
        if (Files.isDirectory(source)) {
            zipDirectory(source, target);
        } else {
            Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
        }
        return true;
    }

    public static void copyText(String text) {
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text), null);
    }

    public static String sanitizeName(String rawName) {
        if (rawName == null) {
            return null;
        }
        String name = rawName.trim();
        if (name.isEmpty() || name.equals(".") || name.equals("..") || name.matches(".*" + INVALID_NAME + ".*")) {
            return null;
        }
        return name;
    }

    private static Path safeResolve(Path directory, String name) throws IOException {
        Path base = directory.toAbsolutePath().normalize();
        Path target = base.resolve(name).normalize();
        if (target.getParent() == null || !target.getParent().equals(base)) {
            throw new IOException("El nombre no puede salir de la carpeta de trabajo.");
        }
        return target;
    }

    private static void zipDirectory(Path source, Path target) throws IOException {
        Path base = source.toAbsolutePath().normalize();
        try (OutputStream out = Files.newOutputStream(target,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
                ZipOutputStream zip = new ZipOutputStream(out, StandardCharsets.UTF_8);
                Stream<Path> walk = Files.walk(base)) {
            for (Path path : walk.toList()) {
                if (path.equals(base)) {
                    continue;
                }
                String entryName = base.relativize(path).toString().replace('\\', '/');
                if (Files.isDirectory(path)) {
                    entryName = entryName + "/";
                }
                ZipEntry entry = new ZipEntry(entryName);
                zip.putNextEntry(entry);
                if (!Files.isDirectory(path)) {
                    Files.copy(path, zip);
                }
                zip.closeEntry();
            }
        }
    }
}
