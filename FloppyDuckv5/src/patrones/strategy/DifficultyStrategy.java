package patrones.strategy;

/** DifficultyStrategy — INTERFAZ del patrón STRATEGY (rol */
public interface DifficultyStrategy {
    /** Nombre que se muestra al usuario en el combo ("Fácil", "Difícil") */
    String name();

    /** Velocidad de las tuberías (píxeles/segundo) según el puntaje actual */
    double speed(int score);

    /** Alto del hueco por donde pasa el pato (píxeles) */
    double gapSize();

    /** Segundos que pasan entre una tubería y la siguiente */
    double pipeInterval();
}
