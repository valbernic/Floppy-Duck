package modelo;

/** ScoreEntry — un renglón del ranking */
public class ScoreEntry implements Comparable<ScoreEntry> {
    public static final String DEFAULT_NAME = "Anónimo";
    public static final int MAX_NAME_LENGTH = 12;

    private final String name;
    private final int score;

    public ScoreEntry(String name, int score) {
        this.name = clean(name);
        this.score = score;
    }

    /** Limpia el nombre antes de guardarlo */
    private static String clean(String raw) {
        if (raw == null) {
            return DEFAULT_NAME;
        }
        String s = raw.replace(',', ' ').replace('\n', ' ').replace('\r', ' ').trim();
        if (s.isEmpty()) {
            return DEFAULT_NAME;
        }
        return s.length() > MAX_NAME_LENGTH ? s.substring(0, MAX_NAME_LENGTH) : s;
    }

    /** Orden natural */
    @Override
    public int compareTo(ScoreEntry other) {
        return Integer.compare(other.score, this.score);   // ojo: other primero => descendente
    }

    /** Convierte la entrada en una línea de texto */
    public String toCsv() {
        return name + "," + score;
    }

    /** Operación inversa de toCsv */
    public static ScoreEntry fromCsv(String line, int lineNumber) throws RankingFileException {
        String[] parts = line.split(",", -1);
        if (parts.length != 2) {
            throw new RankingFileException("Formato inválido, se esperaba nombre,puntaje", lineNumber);
        }
        if (parts[0].trim().isEmpty()) {
            throw new RankingFileException("Falta el nombre del jugador", lineNumber);
        }
        try {
            int score = Integer.parseInt(parts[1].trim());
            if (score < 0) {
                throw new RankingFileException("El puntaje no puede ser negativo", lineNumber);
            }
            return new ScoreEntry(parts[0], score);
        } catch (NumberFormatException e) {
            throw new RankingFileException("El puntaje no es un número", lineNumber, e);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ScoreEntry)) {
            return false;
        }
        ScoreEntry other = (ScoreEntry) o;
        return score == other.score && name.equals(other.name);
    }

    @Override
    public int hashCode() {
        return 31 * name.hashCode() + score;
    }

    public String getName() { return name; }
    public int getScore()   { return score; }
}
