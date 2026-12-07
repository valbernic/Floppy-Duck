package controlador;

import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;

import modelo.GameModel;
import modelo.GameState;
import modelo.RankingFileException;
import modelo.ScoreEntry;
import modelo.ScoreRepository;
import patrones.command.ChangeDifficultyCommand;
import patrones.command.CommandHistory;
import patrones.command.DeleteScoreCommand;
import patrones.strategy.DifficultyStrategy;
import patrones.strategy.EasyStrategy;
import patrones.strategy.HardStrategy;
import vista.MainFrame;

/** GameController — el CONTROLADOR (la C de MVC) */
public class GameController {
    private static final int FRAME_MS = 16;   // ~60 cuadros por segundo
    private static final Path RANKING_FILE = Paths.get("ranking.csv"); // archivo de persistencia

    private final DifficultyStrategy easy = new EasyStrategy();
    private final DifficultyStrategy hard = new HardStrategy();

    private final GameModel model = new GameModel(easy);
    private final CommandHistory history = new CommandHistory();
    private final ScoreRepository repository = new ScoreRepository(RANKING_FILE);
    private final MainFrame frame;

    private final Timer gameLoop;
    private long lastNanos;

    public GameController() {
        frame = new MainFrame(model, new DifficultyStrategy[] { easy, hard });
        loadRankingFromDisk();
        wireEvents();
        gameLoop = new Timer(FRAME_MS, e -> onTick());
    }

    /** Muestra la ventana y arranca el bucle del juego */
    public void start() {
        frame.setVisible(true);
        frame.getGamePanel().requestFocusInWindow();
        lastNanos = System.nanoTime();
        gameLoop.start();
        refreshUi();
    }

    private void wireEvents() {
        JComponent panel = frame.getGamePanel();
        panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
             .put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "flap");
        panel.getActionMap().put("flap", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { onFlap(0); }
        });
        panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
             .put(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0), "flap2");
        panel.getActionMap().put("flap2", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { onFlap(1); }
        });
        panel.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { onFlap(0); }
        });

        frame.getDifficultyCombo().addActionListener(e -> onDifficultyChosen());

        frame.getCoopBox().addActionListener(e -> {
            model.setCoop(frame.getCoopBox().isSelected());
            frame.setCoopLayout(model.isCoop());
            frame.getGamePanel().requestFocusInWindow();
        });

        frame.getUndoItem().addActionListener(e -> { history.undo(); refreshUi(); });
        frame.getRedoItem().addActionListener(e -> { history.redo(); refreshUi(); });
        frame.getDeleteItem().addActionListener(e -> onDeleteSelected());
        frame.getDeleteButton().addActionListener(e -> onDeleteSelected());

        frame.getImportItem().addActionListener(e -> onImport());
        frame.getExportItem().addActionListener(e -> onExport());
        frame.getExitItem().addActionListener(e -> System.exit(0));
        frame.getAboutItem().addActionListener(e -> frame.showInfo(
                "Floppy Duck\nTrabajo Final - Lenguajes de Programación III\nUCSM - Grupo 04"));

        frame.getTabs().addChangeListener(e -> {
            if (frame.isGameTabSelected()) {
                frame.getGamePanel().requestFocusInWindow();
            }
        });
    }

    //  GAME LOOP

    /** Se ejecuta cada ~16 ms en el hilo de Swing */
    private void onTick() {
        long now = System.nanoTime();
        double dt = (now - lastNanos) / 1_000_000_000.0;
        lastNanos = now;
        dt = Math.min(dt, 0.05);   // si hubo una pausa larga, no "teletransportar" el pato

        if (!frame.isGameTabSelected()) {
            return;
        }

        GameState before = model.getState();
        model.tick(dt);

        if (before == GameState.PLAYING && model.getState() == GameState.GAME_OVER) {
            onGameOver();
        }
    }

    private void onFlap(int player) {
        if (frame.isGameTabSelected()) {
            model.flap(player);
        }
    }

    /** Pide el nombre (si el puntaje entra al top) y guarda el ranking en el archivo */
    private void onGameOver() {
        int score = model.getScore();
        if (score > 0 && model.qualifiesForRanking(score)) {
            gameLoop.stop();
            String name = frame.askPlayerName(score);
            if (name != null) {
                model.addEntry(new ScoreEntry(name, score));
                history.clear();
                saveRankingToDisk();
                refreshUi();
            }
            lastNanos = System.nanoTime();
            gameLoop.start();
        }
    }

    private void onDifficultyChosen() {
        DifficultyStrategy chosen = frame.getSelectedDifficulty();
        if (chosen == model.getStrategy()) {
            return;
        }
        history.run(new ChangeDifficultyCommand(model, chosen));
        refreshUi();
        frame.getGamePanel().requestFocusInWindow();
    }

    private void onDeleteSelected() {
        int row = frame.getSelectedRankingRow();
        if (row < 0) {
            frame.showInfo("Selecciona primero un puntaje en la tabla.");
            return;
        }
        ScoreEntry entry = frame.getTableModel().getEntryAt(row);
        history.run(new DeleteScoreCommand(model, entry));
        saveRankingToDisk();
        refreshUi();
    }

    /** Sincroniza la vista con el estado del controlador */
    private void refreshUi() {
        frame.setSelectedDifficulty(model.getStrategy());
        frame.setUndoRedoEnabled(history.canUndo(), history.canRedo());
    }

    private void loadRankingFromDisk() {
        try {
            model.setRanking(repository.load());
        } catch (RankingFileException ex) {
            frame.showError("No se pudo leer el ranking guardado:\n" + ex.getMessage());
        }
    }

    private void saveRankingToDisk() {
        try {
            repository.save(new ArrayList<ScoreEntry>(model.getRanking()));
        } catch (RankingFileException ex) {
            frame.showError("No se pudo guardar el ranking:\n" + ex.getMessage());
        }
    }

    private void onImport() {
        File f = frame.chooseFileToOpen();
        if (f != null) {
            new RankingFileWorker(true, f.toPath(), null).execute();
        }
    }

    private void onExport() {
        File f = frame.chooseFileToSave();
        if (f != null) {
            new RankingFileWorker(false, f.toPath(),
                    new ArrayList<ScoreEntry>(model.getRanking())).execute();
        }
    }

    private class RankingFileWorker extends SwingWorker<List<ScoreEntry>, Integer> {
        private final boolean importing;
        private final Path path;
        private final List<ScoreEntry> toExport;

        RankingFileWorker(boolean importing, Path path, List<ScoreEntry> toExport) {
            this.importing = importing;
            this.path = path;
            this.toExport = toExport;
            frame.setStatus(importing ? "Importando ranking..." : "Exportando ranking...");
            frame.showProgress(true, 0);
        }

        @Override
        protected List<ScoreEntry> doInBackground() throws Exception {   // HILO DE FONDO
            java.util.function.IntConsumer progress = p -> {
                publish(p);
                try { Thread.sleep(40); } catch (InterruptedException ignored) { }
            };
            if (importing) {
                return repository.load(path, progress);
            }
            repository.save(path, toExport, progress);
            return null;
        }

        @Override
        protected void process(List<Integer> chunks) {
            frame.showProgress(true, chunks.get(chunks.size() - 1));   // último valor recibido
        }

        @Override
        protected void done() {
            frame.showProgress(false, 0);
            try {
                List<ScoreEntry> result = get();
                if (importing) {
                    model.setRanking(result);
                    history.clear();
                    saveRankingToDisk();
                    refreshUi();
                    frame.setStatus("Ranking importado (" + result.size() + " puntajes).");
                } else {
                    frame.setStatus("Ranking exportado correctamente.");
                }
            } catch (ExecutionException ex) {
                frame.setStatus(" ");
                Throwable cause = ex.getCause();
                frame.showError(cause instanceof RankingFileException
                        ? cause.getMessage()
                        : "Error inesperado: " + cause);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
