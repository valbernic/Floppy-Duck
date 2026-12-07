package patrones.strategy;

/** HardStrategy — estrategia DIFÍCIL (Strategy concreta) */
public class HardStrategy implements DifficultyStrategy {
    @Override
    public String name() {
        return "Difícil";
    }

    @Override
    public double speed(int score) {
        return Math.min(220 + 5.0 * score, 320);
    }

    @Override
    public double gapSize() {
        return 120;
    }

    @Override
    public double pipeInterval() {
        return 1.2;
    }

    @Override
    public String toString() {
        return name();   // ver comentario en EasyStrategy
    }
}
