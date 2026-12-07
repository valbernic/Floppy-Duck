package modelo;

/** RankingFileException — EXCEPCIÓN PROPIA del programa */
public class RankingFileException extends Exception {
    private static final long serialVersionUID = 1L;

    private final int line;

    /** Error general de archivo (por ejemplo, no se pudo abrir) */
    public RankingFileException(String message, Throwable cause) {
        this(message, 0, cause);
    }

    /** Error en una línea concreta del archivo (por ejemplo, el puntaje no es un número) */
    public RankingFileException(String message, int line) {
        this(message, line, null);
    }

    public RankingFileException(String message, int line, Throwable cause) {
        super(line > 0 ? message + " (línea " + line + ")" : message, cause);
        this.line = line;
    }

    public int getLine() {
        return line;
    }
}
