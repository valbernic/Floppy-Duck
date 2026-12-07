package patrones.strategy;

/** EasyStrategy — estrategia FÁCIL (Strategy concreta) */
public class EasyStrategy implements DifficultyStrategy {
    @Override
    public String name() {
        return "Fácil";
    }

    @Override
    public double speed(int score) {
        return 150;
    }

    @Override
    public double gapSize() {
        return 190;
    }

    @Override
    public double pipeInterval() {
        return 1.9;
    }

    @Override
    public String toString() {
        return name();
    }
}
