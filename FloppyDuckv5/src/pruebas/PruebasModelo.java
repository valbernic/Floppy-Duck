package pruebas;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import modelo.GameModel;
import modelo.GameState;
import modelo.RankingFileException;
import modelo.ScoreEntry;
import modelo.ScoreRepository;
import patrones.command.ChangeDifficultyCommand;
import patrones.command.CommandHistory;
import patrones.command.DeleteScoreCommand;
import patrones.strategy.EasyStrategy;
import patrones.strategy.HardStrategy;

/** Pruebas rápidas SIN ventana */
public class PruebasModelo {
    private static int fallos = 0;

    public static void main(String[] args) throws Exception {
        pruebaPartida();
        pruebaObserver();
        pruebaStrategy();
        pruebaCommand();
        pruebaRanking();
        pruebaCsv();
        pruebaCoop();
        System.out.println(fallos == 0 ? "TODAS LAS PRUEBAS OK" : "FALLOS: " + fallos);
        System.exit(fallos == 0 ? 0 : 1);
    }

    private static void check(String nombre, boolean ok) {
        System.out.println((ok ? "  [OK]    " : "  [FALLO] ") + nombre);
        if (!ok) fallos++;
    }

    private static void pruebaCoop() {
        System.out.println("Cooperativo:");
        GameModel m = new GameModel(new EasyStrategy(), new Random(1));
        m.setCoop(true);
        check("hay 2 patos y empiezan a distinta altura",
                m.getDucks().size() == 2 && m.getDucks().get(0).getY() < m.getDucks().get(1).getY());
        m.flap(1);
        check("el jugador 2 también puede iniciar la partida", m.getState() == GameState.PLAYING);
        for (int i = 0; i < 600 && m.getState() == GameState.PLAYING; i++) m.tick(0.016);
        check("sin saltar mueren los dos y termina", m.getState() == GameState.GAME_OVER);
        for (int i = 0; i < 100; i++) m.tick(0.016);
        check("los patos muertos quedan apoyados en el suelo",
                Math.abs(m.getDucks().get(0).getY() + m.getDucks().get(0).getHeight() - GameModel.GROUND_Y) < 0.01);
        m.setCoop(false);
        check("al desactivar vuelve a 1 pato", m.getDucks().size() == 1);
    }

    private static void pruebaPartida() {
        System.out.println("Partida:");
        GameModel m = new GameModel(new EasyStrategy(), new Random(1));
        check("inicia en READY", m.getState() == GameState.READY);
        m.flap();
        check("flap inicia la partida", m.getState() == GameState.PLAYING);
        for (int i = 0; i < 200 && m.getState() == GameState.PLAYING; i++) m.tick(0.016);
        check("sin saltar el pato choca (GAME_OVER)", m.getState() == GameState.GAME_OVER);
        m.flap();
        check("flap en GAME_OVER reinicia", m.getState() == GameState.READY && m.getScore() == 0);
    }

    private static void pruebaObserver() {
        System.out.println("Observer:");
        GameModel m = new GameModel(new EasyStrategy());
        final int[] avisos = { 0 };
        patrones.observer.GameObserver o = mm -> avisos[0]++;
        m.addObserver(o);
        m.flap();
        check("el observador recibe avisos", avisos[0] > 0);
        m.removeObserver(o);
        int antes = avisos[0];
        m.tick(0.016);
        check("tras removeObserver ya no recibe", avisos[0] == antes);
    }

    private static void pruebaStrategy() {
        System.out.println("Strategy:");
        check("Difícil es más rápida", new HardStrategy().speed(0) > new EasyStrategy().speed(0));
        check("Difícil tiene hueco menor", new HardStrategy().gapSize() < new EasyStrategy().gapSize());
    }

    private static void pruebaCommand() {
        System.out.println("Command:");
        GameModel m = new GameModel(new EasyStrategy());
        CommandHistory h = new CommandHistory();
        HardStrategy hard = new HardStrategy();
        h.run(new ChangeDifficultyCommand(m, hard));
        check("execute cambia la dificultad", m.getStrategy() == hard);
        h.undo();
        check("undo la restaura", m.getStrategy() instanceof EasyStrategy);
        h.redo();
        check("redo la vuelve a aplicar", m.getStrategy() == hard);

        m.setRanking(lista(50, 30, 10));
        ScoreEntry medio = m.getRanking().get(1);
        h.run(new DeleteScoreCommand(m, medio));
        check("borrar quita la entrada", m.getRanking().size() == 2);
        h.undo();
        check("undo la devuelve en su posición", m.getRanking().get(1).equals(medio));
    }

    private static void pruebaRanking() {
        System.out.println("Ranking:");
        GameModel m = new GameModel(new EasyStrategy());
        for (int i = 1; i <= 12; i++) m.addEntry(new ScoreEntry("J" + i, i));
        check("máximo 10 entradas", m.getRanking().size() == GameModel.MAX_RANKING);
        check("ordenado de mayor a menor", m.getRanking().get(0).getScore() == 12);
        check("puntaje 2 ya no califica", !m.qualifiesForRanking(2));
    }

    private static void pruebaCsv() throws Exception {
        System.out.println("CSV y excepciones:");
        Path tmp = Files.createTempFile("ranking", ".csv");
        ScoreRepository repo = new ScoreRepository(tmp);
        repo.save(lista(9, 4));
        List<ScoreEntry> leido = repo.load();
        check("guardar y leer conserva los datos", leido.size() == 2 && leido.get(0).getScore() == 9);

        Files.write(tmp, "nombre,puntaje\nAna,abc\n".getBytes("UTF-8"));
        boolean lanzo = false;
        try {
            repo.load();
        } catch (RankingFileException e) {
            lanzo = e.getLine() == 2;
        }
        check("línea inválida lanza RankingFileException con nº de línea", lanzo);
        Files.delete(tmp);
    }

    private static List<ScoreEntry> lista(int... puntajes) {
        List<ScoreEntry> l = new ArrayList<ScoreEntry>();
        for (int p : puntajes) l.add(new ScoreEntry("J" + p, p));
        return l;
    }
}
