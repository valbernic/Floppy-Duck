package modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import patrones.strategy.DifficultyStrategy;
import patrones.observer.GameObserver;

/** GameModel — el "cerebro" del juego (la M de MVC) */
public class GameModel {
    public static final int WIDTH = 400;
    public static final int HEIGHT = 600;
    public static final int GROUND_HEIGHT = 70;
    public static final int GROUND_Y = HEIGHT - GROUND_HEIGHT;   // y donde empieza el suelo

    /** El ranking guarda como máximo este número de puntajes (los mejores) */
    public static final int MAX_RANKING = 10;

    private static final double DUCK_START_X = 90;   // los patos siempre están en esta x
    private static final double DUCK_START_Y = (GROUND_Y - 26) / 2.0;
    private static final double COOP_DUCK_W = 28;
    private static final double COOP_DUCK_H = 21;
    private static final double COOP_GAP_BONUS = 40;
    private static final double PIPE_MARGIN = 60;

    private final List<Duck> ducks = new ArrayList<Duck>();
    private final List<Pipe> pipes = new ArrayList<Pipe>();
    private final List<ScoreEntry> ranking = new ArrayList<ScoreEntry>();
    private final List<GameObserver> observers = new ArrayList<GameObserver>();
    private final Random random;

    private DifficultyStrategy strategy;
    private GameState state = GameState.READY;
    private boolean coop;
    private int score;
    private double spawnTimer;
    private double worldWidth = WIDTH;

    public GameModel(DifficultyStrategy initialStrategy) {
        this(initialStrategy, new Random());
    }

    /** Constructor con Random propio */
    public GameModel(DifficultyStrategy initialStrategy, Random random) {
        this.strategy = initialStrategy;
        this.random = random;
        buildDucks();
    }

    /** Alta */
    public void addObserver(GameObserver o) {
        if (o != null && !observers.contains(o)) {
            observers.add(o);
        }
    }

    /** Baja */
    public void removeObserver(GameObserver o) {
        observers.remove(o);
    }

    /** Avisa a todos los observadores */
    private void notifyObservers() {
        for (GameObserver o : new ArrayList<GameObserver>(observers)) {
            o.onModelChanged(this);
        }
    }

    /** Un "tick" del juego */
    public void tick(double dt) {
        if (state == GameState.GAME_OVER) {
            if (settleDeadDucks(dt)) {
                notifyObservers();
            }
            return;
        }
        if (state != GameState.PLAYING) {
            return;
        }

        for (Duck d : ducks) {
            if (d.isAlive()) {
                d.update(dt);
            }
        }
        settleDeadDucks(dt);

        double speed = strategy.speed(score);
        for (Pipe p : pipes) {
            p.setSpeed(speed);
            p.update(dt);
        }

        spawnTimer += dt;
        if (spawnTimer >= strategy.pipeInterval()) {
            spawnPipe(worldWidth);
            spawnTimer = 0;
        }

        pipes.removeIf(p -> p.isOffScreen());

        // 5) Puntos y choques.
        countScore();
        for (Duck d : ducks) {
            if (d.isAlive() && hasCollision(d)) {
                d.kill();
            }
        }
        if (allDead()) {
            state = GameState.GAME_OVER;
        }

        notifyObservers();
    }

    /** El jugador pulsó la tecla de salto */
    public void flap() {
        flap(0);
    }

    /** Salto del jugador "player" (0 = jugador 1, 1 = jugador 2 en modo cooperativo) */
    public void flap(int player) {
        if (player < 0 || player >= ducks.size()) {
            return;
        }
        switch (state) {
            case READY:
                startGame();
                for (Duck d : ducks) {
                    d.flap();
                }
                notifyObservers();
                break;
            case PLAYING:
                if (ducks.get(player).isAlive()) {
                    ducks.get(player).flap();
                }
                break;
            case GAME_OVER:
                reset();
                break;
            default:
                break;
        }
    }

    /** Deja el juego como al principio */
    public void reset() {
        buildDucks();
        pipes.clear();
        score = 0;
        spawnTimer = 0;
        state = GameState.READY;
        notifyObservers();
    }

    private void startGame() {
        pipes.clear();
        score = 0;
        buildDucks();
        spawnTimer = strategy.pipeInterval();
        double separacion = strategy.speed(0) * strategy.pipeInterval();
        for (double x = WIDTH; x <= worldWidth - separacion; x += separacion) {
            spawnPipe(x);
        }
        state = GameState.PLAYING;
    }

    /** Crea una tubería en la posición x con el hueco en una altura al azar */
    private void spawnPipe(double x) {
        double gap = strategy.gapSize() + (coop ? COOP_GAP_BONUS : 0);
        double minTop = PIPE_MARGIN;
        double maxTop = GROUND_Y - PIPE_MARGIN - gap;
        double gapY = minTop + random.nextDouble() * (maxTop - minTop);
        pipes.add(new Pipe(x, gapY, gap));
    }

    private void countScore() {
        for (Pipe p : pipes) {
            if (!p.isPassed() && p.getX() + p.getWidth() < ducks.get(0).getX()) {
                p.markPassed();
                score++;
            }
        }
    }

    /** ¿Este pato chocó con el techo, el suelo o alguna tubería? */
    private boolean hasCollision(Duck duck) {
        if (duck.getY() < 0 || duck.getY() + duck.getHeight() > GROUND_Y) {
            return true;
        }
        for (Pipe p : pipes) {
            if (p.intersects(duck)) {
                return true;
            }
        }
        return false;
    }

    private boolean allDead() {
        for (Duck d : ducks) {
            if (d.isAlive()) {
                return false;
            }
        }
        return true;
    }

    /** Hace caer a los patos muertos hasta el suelo */
    private boolean settleDeadDucks(double dt) {
        boolean moved = false;
        for (Duck d : ducks) {
            if (d.isAlive()) {
                continue;
            }
            if (d.getY() + d.getHeight() < GROUND_Y) {
                d.update(dt);
                moved = true;
            }
            if (d.getY() + d.getHeight() >= GROUND_Y - 0.01
                    && (Math.abs(d.getY() + d.getHeight() - GROUND_Y) > 0.01 || d.getVelocityY() != 0)) {
                d.landOn(GROUND_Y);
                moved = true;
            }
        }
        return moved;
    }

    /** Crea los patos de una partida nueva */
    private void buildDucks() {
        ducks.clear();
        if (coop) {
            double mid = GROUND_Y / 2.0;
            ducks.add(new Duck(DUCK_START_X, mid - 48, COOP_DUCK_W, COOP_DUCK_H));
            ducks.add(new Duck(DUCK_START_X, mid + 10, COOP_DUCK_W, COOP_DUCK_H));
        } else {
            ducks.add(new Duck(DUCK_START_X, DUCK_START_Y));
        }
    }

    //  MODO COOPERATIVO

    /** Activa o desactiva el modo de 2 jugadores */
    public void setCoop(boolean coop) {
        this.coop = coop;
        reset();
    }

    /** La vista informa cuánto ancho se ve; nunca es menor que WIDTH */
    public void setWorldWidth(double width) {
        this.worldWidth = Math.max(WIDTH, width);
    }

    public double getWorldWidth() {
        return worldWidth;
    }

    public boolean isCoop() {
        return coop;
    }

    /** Cambia la dificultad en caliente */
    public void setStrategy(DifficultyStrategy s) {
        this.strategy = s;
        notifyObservers();
    }

    /** ¿Este puntaje merece entrar al ranking? */
    public boolean qualifiesForRanking(int score) {
        return ranking.size() < MAX_RANKING
            || score > ranking.get(ranking.size() - 1).getScore();
    }

    /** Agrega una entrada, reordena y recorta a los MAX_RANKING mejores */
    public void addEntry(ScoreEntry e) {
        ranking.add(e);
        sortAndTrim();
        notifyObservers();
    }

    /** Quita una entrada del ranking */
    public boolean removeEntry(ScoreEntry e) {
        boolean removed = ranking.remove(e);
        if (removed) {
            notifyObservers();
        }
        return removed;
    }

    public void insertEntry(int index, ScoreEntry e) {
        int i = Math.max(0, Math.min(index, ranking.size()));
        ranking.add(i, e);
        notifyObservers();
    }

    /** Reemplaza todo el ranking (al cargar el archivo o al importar uno) */
    public void setRanking(List<ScoreEntry> newRanking) {
        ranking.clear();
        ranking.addAll(newRanking);
        sortAndTrim();
        notifyObservers();
    }

    private void sortAndTrim() {
        Collections.sort(ranking);
        while (ranking.size() > MAX_RANKING) {
            ranking.remove(ranking.size() - 1);
        }
    }

    public Duck getDuck()                  { return ducks.get(0); }
    public List<Duck> getDucks()           { return Collections.unmodifiableList(ducks); }
    public List<Pipe> getPipes()           { return Collections.unmodifiableList(pipes); }
    public List<ScoreEntry> getRanking()   { return Collections.unmodifiableList(ranking); }
    public GameState getState()            { return state; }
    public int getScore()                  { return score; }
    public DifficultyStrategy getStrategy(){ return strategy; }
}