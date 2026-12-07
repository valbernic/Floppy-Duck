package vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.File;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.filechooser.FileNameExtensionFilter;

import modelo.GameModel;
import patrones.strategy.DifficultyStrategy;

/** MainFrame — la ventana principal (la V de MVC) */
public class MainFrame extends JFrame {
    private final GamePanel gamePanel;
    private final RankingTableModel tableModel;
    private final JTable table;
    private final JTabbedPane tabs = new JTabbedPane();
    private final JComboBox<DifficultyStrategy> difficultyCombo;
    private final javax.swing.JCheckBox coopBox = new javax.swing.JCheckBox("2 jugadores (coop)");
    private java.awt.Dimension baseSize;
    private final JButton deleteButton = new JButton("Borrar puntaje seleccionado");
    private final JProgressBar progressBar = new JProgressBar(0, 100);
    private final JLabel statusLabel = new JLabel(" ");

    private final JMenuItem importItem = new JMenuItem("Importar ranking...");
    private final JMenuItem exportItem = new JMenuItem("Exportar ranking...");
    private final JMenuItem exitItem   = new JMenuItem("Salir");
    private final JMenuItem undoItem   = new JMenuItem("Deshacer");
    private final JMenuItem redoItem   = new JMenuItem("Rehacer");
    private final JMenuItem deleteItem = new JMenuItem("Borrar puntaje seleccionado");
    private final JMenuItem aboutItem  = new JMenuItem("Acerca de...");

    public MainFrame(GameModel model, DifficultyStrategy[] strategies) {
        super("Floppy Duck");

        gamePanel = new GamePanel(model);
        tableModel = new RankingTableModel(model);
        table = new JTable(tableModel);
        difficultyCombo = new JComboBox<DifficultyStrategy>(strategies);

        buildMenu();
        buildContent();

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        baseSize = getSize();
        setMinimumSize(new java.awt.Dimension(340, 520));
        setResizable(true);   // la ventana se puede agrandar o achicar
        setLocationRelativeTo(null);   // centrada en pantalla
        setExtendedState(MAXIMIZED_BOTH);
    }

    private void buildMenu() {
        JMenuBar bar = new JMenuBar();

        JMenu file = new JMenu("Archivo");
        file.add(importItem);
        file.add(exportItem);
        file.addSeparator();
        file.add(exitItem);

        JMenu edit = new JMenu("Editar");
        edit.add(undoItem);
        edit.add(redoItem);
        edit.addSeparator();
        edit.add(deleteItem);
        undoItem.setEnabled(false);
        redoItem.setEnabled(false);

        JMenu help = new JMenu("Ayuda");
        help.add(aboutItem);

        bar.add(file);
        bar.add(edit);
        bar.add(help);
        setJMenuBar(bar);
    }

    private void buildContent() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Dificultad:"));
        difficultyCombo.setFocusable(false);
        top.add(difficultyCombo);
        coopBox.setFocusable(false);
        top.add(coopBox);

        JPanel gameTab = new JPanel(new BorderLayout());
        gameTab.add(top, BorderLayout.NORTH);
        gameTab.add(gamePanel, BorderLayout.CENTER);

        table.setDefaultRenderer(Object.class, new ScoreCellRenderer());
        table.setDefaultRenderer(Integer.class, new ScoreCellRenderer());
        table.setRowHeight(26);
        table.getTableHeader().setReorderingAllowed(false);

        JPanel rankingTab = new JPanel(new BorderLayout());
        rankingTab.setPreferredSize(new java.awt.Dimension(GameModel.WIDTH, GameModel.HEIGHT));
        rankingTab.add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel south = new JPanel(new FlowLayout(FlowLayout.CENTER));
        south.add(deleteButton);
        rankingTab.add(south, BorderLayout.SOUTH);

        tabs.addTab("Juego", gameTab);
        tabs.addTab("Ranking", rankingTab);

        progressBar.setStringPainted(true);
        progressBar.setVisible(false);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(statusLabel, BorderLayout.CENTER);
        bottom.add(progressBar, BorderLayout.EAST);

        add(tabs, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    /** Habilita o deshabilita Deshacer/Rehacer según el historial */
    public void setUndoRedoEnabled(boolean canUndo, boolean canRedo) {
        undoItem.setEnabled(canUndo);
        redoItem.setEnabled(canRedo);
    }

    /** Muestra (o esconde) la barra de progreso con un valor de 0 a 100 */
    public void showProgress(boolean visible, int value) {
        progressBar.setVisible(visible);
        progressBar.setValue(value);
    }

    public void setStatus(String text) {
        statusLabel.setText(text);
    }

    public void setSelectedDifficulty(DifficultyStrategy s) {
        difficultyCombo.setSelectedItem(s);
    }

    public DifficultyStrategy getSelectedDifficulty() {
        return (DifficultyStrategy) difficultyCombo.getSelectedItem();
    }

    /** ¿Está visible la pestaña del juego? */
    public boolean isGameTabSelected() {
        return tabs.getSelectedIndex() == 0;
    }

    /** Índice de la fila seleccionada en la tabla, o -1 si no hay ninguna */
    public int getSelectedRankingRow() {
        return table.getSelectedRow();
    }

    /** Pregunta el nombre del jugador al terminar una partida que entra al ranking */
    public String askPlayerName(int score) {
        return JOptionPane.showInputDialog(this,
                "¡Puntaje: " + score + "! Entraste al ranking.\nEscribe tu nombre:",
                "Nuevo récord", JOptionPane.QUESTION_MESSAGE);
    }

    /** JFileChooser para elegir un CSV a importar */
    public File chooseFileToOpen() {
        JFileChooser fc = csvChooser();
        return fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION ? fc.getSelectedFile() : null;
    }

    /** JFileChooser para elegir dónde exportar */
    public File chooseFileToSave() {
        JFileChooser fc = csvChooser();
        fc.setSelectedFile(new File("ranking.csv"));
        return fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION ? fc.getSelectedFile() : null;
    }

    private JFileChooser csvChooser() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("Archivos CSV (*.csv)", "csv"));
        return fc;
    }

    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Floppy Duck", JOptionPane.INFORMATION_MESSAGE);
    }

    public GamePanel getGamePanel()            { return gamePanel; }
    public RankingTableModel getTableModel()   { return tableModel; }
    public JComboBox<DifficultyStrategy> getDifficultyCombo() { return difficultyCombo; }
    public javax.swing.JCheckBox getCoopBox() { return coopBox; }

    public void setCoopLayout(boolean coop) {
        if ((getExtendedState() & MAXIMIZED_BOTH) == MAXIMIZED_BOTH) {
            return;
        }
        if (coop) {
            setSize((int) (baseSize.width * 1.3), (int) (baseSize.height * 1.3));
        } else {
            setSize(baseSize);
        }
        setLocationRelativeTo(null);
    }

    public JButton getDeleteButton()           { return deleteButton; }
    public JTabbedPane getTabs()               { return tabs; }
    public JMenuItem getImportItem()           { return importItem; }
    public JMenuItem getExportItem()           { return exportItem; }
    public JMenuItem getExitItem()             { return exitItem; }
    public JMenuItem getUndoItem()             { return undoItem; }
    public JMenuItem getRedoItem()             { return redoItem; }
    public JMenuItem getDeleteItem()           { return deleteItem; }
    public JMenuItem getAboutItem()            { return aboutItem; }
}
