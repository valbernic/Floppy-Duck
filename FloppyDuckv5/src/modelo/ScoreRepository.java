package modelo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

/** ScoreRepository — guarda y lee el ranking en un archivo de TEXTO (CSV) */
public class ScoreRepository {
    public static final String HEADER = "nombre,puntaje";

    private final Path file;   // archivo "por defecto" donde vive el ranking del juego

    public ScoreRepository(Path file) {
        this.file = file;
    }

    /** Lee el ranking guardado */
    public List<ScoreEntry> load() throws RankingFileException {
        if (!Files.exists(file)) {
            return new ArrayList<ScoreEntry>();
        }
        return load(file, p -> { });   // "p -> { }" = ignorar el progreso
    }

    /** Guarda el ranking en el archivo por defecto */
    public void save(List<ScoreEntry> ranking) throws RankingFileException {
        save(file, ranking, p -> { });
    }

    /** Lee un archivo CSV cualquiera */
    public List<ScoreEntry> load(Path source, IntConsumer progress) throws RankingFileException {
        List<String> lines;
        try {
            lines = Files.readAllLines(source, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RankingFileException("No se pudo leer el archivo \"" + source.getFileName() + "\"", e);
        }

        List<ScoreEntry> result = new ArrayList<ScoreEntry>();
        int total = lines.size();
        for (int i = 0; i < total; i++) {
            String line = lines.get(i).trim();
            if (i == 0 && line.startsWith("﻿")) {
                line = line.substring(1).trim();
            }
            boolean esEncabezado = (i == 0 && line.equalsIgnoreCase(HEADER));
            if (!line.isEmpty() && !esEncabezado) {
                result.add(ScoreEntry.fromCsv(line, i + 1));   // i + 1: las líneas se cuentan desde 1
            }
            progress.accept((i + 1) * 100 / total);
        }
        return result;
    }

    /** Escribe el ranking en un archivo CSV cualquiera (se reemplaza si ya existía) */
    public void save(Path target, List<ScoreEntry> ranking, IntConsumer progress) throws RankingFileException {
        List<String> lines = new ArrayList<String>();
        lines.add(HEADER);
        int total = ranking.size();
        for (int i = 0; i < total; i++) {
            lines.add(ranking.get(i).toCsv());
            progress.accept((i + 1) * 100 / total);
        }
        try {
            Files.write(target, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RankingFileException("No se pudo escribir el archivo \"" + target.getFileName() + "\"", e);
        }
        progress.accept(100);
    }
}
