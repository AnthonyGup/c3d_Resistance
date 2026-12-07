package cunoc.compi2.c3d_resistance.ui.panels;

import cunoc.compi2.c3d_resistance.ui.highlight.LanguageTokenMakerFactory;
import cunoc.compi2.c3d_resistance.ui.util.Icons;
import cunoc.compi2.c3d_resistance.ui.workspace.WorkspaceManager;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTree;
import javax.swing.SwingUtilities;
import javax.swing.event.TreeExpansionEvent;
import javax.swing.event.TreeWillExpandListener;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;

public final class ProjectExplorerPanel extends JPanel {

    private static final Object PLACEHOLDER = new Object();

    private final JTree tree;
    private DefaultMutableTreeNode rootNode;
    private Path rootPath;
    private Consumer<Path> onOpenFile = path -> {
    };
    private Consumer<Path> onNewFile = path -> {
    };
    private Consumer<Path> onNewFolder = path -> {
    };
    private Consumer<Path> onRename = path -> {
    };
    private Consumer<Path> onDelete = path -> {
    };
    private Consumer<Path> onDownload = path -> {
    };
    private Consumer<String> onStatus = message -> {
    };
    private Runnable onRefresh = () -> {
    };

    public ProjectExplorerPanel() {
        super(new BorderLayout());
        tree = new JTree(new DefaultTreeModel(new DefaultMutableTreeNode("Sin carpeta abierta")));
        tree.setRootVisible(true);
        tree.setShowsRootHandles(true);
        tree.setRowHeight(24);
        tree.setCellRenderer(new ExplorerRenderer());
        tree.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

        JLabel title = new JLabel("EXPLORADOR");
        title.setFont(new Font("Segoe UI", Font.BOLD, 11));
        title.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 0));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 0));
        actions.setOpaque(false);
        actions.add(headerButton(Icons.newFile(), "Nuevo archivo", () -> onNewFile.accept(selectedDirectory())));
        actions.add(headerButton(Icons.newFolder(), "Nueva carpeta", () -> onNewFolder.accept(selectedDirectory())));
        actions.add(headerButton(Icons.refresh(), "Actualizar", () -> onRefresh.run()));

        JPanel header = new JPanel(new BorderLayout(4, 0));
        header.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 6));
        header.add(title, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);

        JScrollPane scrollPane = new JScrollPane(tree);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        add(header, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        tree.addTreeWillExpandListener(new TreeWillExpandListener() {
            @Override
            public void treeWillExpand(TreeExpansionEvent event) {
                Object component = event.getPath().getLastPathComponent();
                if (component instanceof DefaultMutableTreeNode node
                        && node.getUserObject() instanceof Path path
                        && Files.isDirectory(path)) {
                    loadChildrenIfNeeded(node, path);
                }
            }

            @Override
            public void treeWillCollapse(TreeExpansionEvent event) {
            }
        });

        tree.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                maybeShowPopup(e);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                maybeShowPopup(e);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e) && e.getClickCount() == 2) {
                    Path path = selectedPath();
                    if (path != null && Files.isRegularFile(path)) {
                        onOpenFile.accept(path);
                    }
                }
            }
        });
    }

    public void setRoot(Path root) {
        this.rootPath = root.toAbsolutePath().normalize();
        this.rootNode = new DefaultMutableTreeNode(rootPath);
        tree.setModel(new DefaultTreeModel(rootNode));
        tree.setEnabled(true);
        populate(rootNode, rootPath);
        ((DefaultTreeModel) tree.getModel()).nodeStructureChanged(rootNode);
        tree.expandRow(0);
    }

    public void clear() {
        rootPath = null;
        rootNode = null;
        tree.setModel(new DefaultTreeModel(new DefaultMutableTreeNode("Sin carpeta abierta")));
        tree.setEnabled(false);
    }

    public Path getRootPath() {
        return rootPath;
    }

    public void refreshDirectory(Path directory) {
        if (rootPath == null) {
            return;
        }
        Path normalized = directory.toAbsolutePath().normalize();
        DefaultMutableTreeNode node = findNode(normalized);
        if (node == null) {
            setRoot(rootPath);
            return;
        }
        node.removeAllChildren();
        populate(node, normalized);
        ((DefaultTreeModel) tree.getModel()).reload(node);
        tree.expandPath(new TreePath(node.getPath()));
    }

    public void setOnOpenFile(Consumer<Path> onOpenFile) {
        this.onOpenFile = onOpenFile;
    }

    public void setOnNewFile(Consumer<Path> onNewFile) {
        this.onNewFile = onNewFile;
    }

    public void setOnNewFolder(Consumer<Path> onNewFolder) {
        this.onNewFolder = onNewFolder;
    }

    public void setOnRename(Consumer<Path> onRename) {
        this.onRename = onRename;
    }

    public void setOnDelete(Consumer<Path> onDelete) {
        this.onDelete = onDelete;
    }

    public void setOnDownload(Consumer<Path> onDownload) {
        this.onDownload = onDownload;
    }

    public void setOnStatus(Consumer<String> onStatus) {
        this.onStatus = onStatus;
    }

    public void setOnRefresh(Runnable onRefresh) {
        this.onRefresh = onRefresh;
    }

    private JButton headerButton(javax.swing.Icon icon, String tooltip, Runnable action) {
        JButton button = new JButton(icon);
        button.setToolTipText(tooltip);
        button.setFocusable(false);
        button.putClientProperty("JButton.buttonType", "toolBarButton");
        button.addActionListener(e -> action.run());
        return button;
    }

    private Path selectedPath() {
        TreePath selection = tree.getSelectionPath();
        if (selection != null) {
            Object value = ((DefaultMutableTreeNode) selection.getLastPathComponent()).getUserObject();
            if (value instanceof Path path) {
                return path;
            }
        }
        return rootPath;
    }

    private Path selectedDirectory() {
        Path selected = selectedPath();
        if (selected == null) {
            return rootPath;
        }
        if (Files.isDirectory(selected)) {
            return selected;
        }
        return selected.getParent();
    }

    private void maybeShowPopup(MouseEvent e) {
        if (!e.isPopupTrigger()) {
            return;
        }
        int row = tree.getRowForLocation(e.getX(), e.getY());
        if (row >= 0) {
            tree.setSelectionRow(row);
        }
        Path path = selectedPath();
        if (path == null) {
            return;
        }
        JPopupMenu menu = new JPopupMenu();
        if (Files.isRegularFile(path)) {
            JMenuItem open = item("Abrir", Icons.file(LanguageTokenMakerFactory.extension(path)));
            open.addActionListener(event -> onOpenFile.accept(path));
            menu.add(open);
            menu.addSeparator();
        }
        Path directory = selectedDirectory();
        JMenuItem newFile = item("Nuevo archivo", Icons.newFile());
        newFile.addActionListener(event -> onNewFile.accept(directory));
        JMenuItem newFolder = item("Nueva carpeta", Icons.newFolder());
        newFolder.addActionListener(event -> onNewFolder.accept(directory));
        boolean isRoot = path.equals(rootPath);
        JMenuItem rename = item("Renombrar", Icons.code());
        rename.setEnabled(!isRoot);
        rename.addActionListener(event -> onRename.accept(path));
        JMenuItem delete = item("Eliminar", Icons.trash());
        delete.setEnabled(!isRoot);
        delete.addActionListener(event -> onDelete.accept(path));
        JMenuItem download = item("Descargar", Icons.download());
        download.addActionListener(event -> onDownload.accept(path));
        JMenuItem copyPath = item("Copiar ruta", Icons.copy());
        copyPath.addActionListener(event -> {
            WorkspaceManager.copyText(path.toString());
            onStatus.accept("Ruta copiada: " + path);
        });
        JMenuItem refresh = item("Actualizar", Icons.refresh());
        refresh.addActionListener(event -> refreshDirectory(
                Files.isDirectory(path) ? path : path.getParent() == null ? path : path.getParent()));
        menu.add(newFile);
        menu.add(newFolder);
        menu.addSeparator();
        menu.add(rename);
        menu.add(delete);
        menu.add(download);
        menu.add(copyPath);
        menu.addSeparator();
        menu.add(refresh);
        menu.show(tree, e.getX(), e.getY());
    }

    private JMenuItem item(String text, javax.swing.Icon icon) {
        JMenuItem item = new JMenuItem(text, icon);
        item.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        return item;
    }

    private DefaultMutableTreeNode findNode(Path target) {
        if (rootNode == null || rootPath == null) {
            return null;
        }
        Path normalized = target.toAbsolutePath().normalize();
        if (!normalized.startsWith(rootPath)) {
            return null;
        }
        DefaultMutableTreeNode node = rootNode;
        Path current = rootPath;
        for (Path part : rootPath.relativize(normalized)) {
            loadChildrenIfNeeded(node, current);
            Path next = current.resolve(part);
            DefaultMutableTreeNode child = findChild(node, next);
            if (child == null) {
                return null;
            }
            node = child;
            current = next;
        }
        return node;
    }

    private DefaultMutableTreeNode findChild(DefaultMutableTreeNode parent, Path path) {
        for (int i = 0; i < parent.getChildCount(); i++) {
            DefaultMutableTreeNode child = (DefaultMutableTreeNode) parent.getChildAt(i);
            if (child.getUserObject() instanceof Path childPath && childPath.equals(path)) {
                return child;
            }
        }
        return null;
    }

    private void loadChildrenIfNeeded(DefaultMutableTreeNode node, Path directory) {
        if (!isPlaceholder(node)) {
            return;
        }
        node.removeAllChildren();
        populate(node, directory);
        ((DefaultTreeModel) tree.getModel()).nodeStructureChanged(node);
    }

    private void populate(DefaultMutableTreeNode node, Path directory) {
        List<Path> children = new ArrayList<>();
        try (Stream<Path> stream = Files.list(directory)) {
            stream.filter(this::isVisible).forEach(children::add);
        } catch (IOException ex) {
            return;
        }
        children.sort(Comparator
                .comparing((Path path) -> !Files.isDirectory(path))
                .thenComparing(path -> path.getFileName().toString().toLowerCase()));
        for (Path child : children) {
            DefaultMutableTreeNode childNode = new DefaultMutableTreeNode(child);
            if (Files.isDirectory(child)) {
                childNode.add(new DefaultMutableTreeNode(PLACEHOLDER));
            }
            node.add(childNode);
        }
    }

    private boolean isPlaceholder(DefaultMutableTreeNode node) {
        return node.getChildCount() == 1
                && ((DefaultMutableTreeNode) node.getChildAt(0)).getUserObject() == PLACEHOLDER;
    }

    private boolean isVisible(Path path) {
        String name = path.getFileName().toString();
        if (name.startsWith(".")) {
            return false;
        }
        String lower = name.toLowerCase();
        return !lower.equals("target") && !lower.equals("build")
                && !lower.equals("node_modules") && !lower.equals("out");
    }

    private final class ExplorerRenderer extends DefaultTreeCellRenderer {

        @Override
        public Component getTreeCellRendererComponent(JTree tree, Object value, boolean selected,
                boolean expanded, boolean leaf, int row, boolean hasFocus) {
            Component component = super.getTreeCellRendererComponent(
                    tree, value, selected, expanded, leaf, row, hasFocus);
            if (value instanceof DefaultMutableTreeNode node && node.getUserObject() instanceof Path path) {
                boolean directory = Files.isDirectory(path);
                setIcon(directory ? Icons.folder(16)
                        : Icons.file(LanguageTokenMakerFactory.extension(path), 16));
                Path fileName = path.getFileName();
                setText(fileName == null ? path.toString() : fileName.toString());
                setToolTipText(path.toString());
            } else {
                setIcon(null);
                setText("Sin carpeta abierta");
                setToolTipText(null);
            }
            return component;
        }
    }
}
