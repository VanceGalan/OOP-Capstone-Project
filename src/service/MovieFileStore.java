package service;

import model.Movie;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class MovieFileStore {
    private static final Path DEFAULT_MOVIES_FILE = Paths.get("data", "movies.txt");
    private final Path moviesFile;

    public MovieFileStore() {
        this(DEFAULT_MOVIES_FILE);
    }

    public MovieFileStore(Path moviesFile) {
        this.moviesFile = moviesFile;
    }

    public List<Movie> loadMovies() {
        List<Movie> movies = new ArrayList<>();
        if (!Files.exists(moviesFile)) {
            return movies;
        }

        try {
            List<String> lines = Files.readAllLines(moviesFile, StandardCharsets.UTF_8);
            for (String line : lines) {
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = line.split("\\|", -1);
                if (parts.length < 7) {
                    continue;
                }
                int durationMins;
                try {
                    durationMins = Integer.parseInt(parts[3].trim());
                } catch (NumberFormatException e) {
                    continue;
                }

                movies.add(new Movie(
                        parts[0].trim(),
                        parts[1].trim(),
                        parts[2].trim(),
                        durationMins,
                        parts[4].trim(),
                        parts[5].trim(),
                        parts[6].trim()
                ));
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to read movies file: " + moviesFile, e);
        }

        return movies;
    }

    public void saveMovies(List<Movie> movies) {
        try {
            if (moviesFile.getParent() != null) {
                Files.createDirectories(moviesFile.getParent());
            }

            List<String> lines = new ArrayList<>();
            for (Movie movie : movies) {
                lines.add(String.join("|",
                        safe(movie.getMovieId()),
                        safe(movie.getTitle()),
                        safe(movie.getGenre()),
                        String.valueOf(movie.getDurationMins()),
                        safe(movie.getMtrcbRating()),
                        safe(movie.getDescription()),
                        safe(movie.getPoster())
                ));
            }

            Files.write(moviesFile, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write movies file: " + moviesFile, e);
        }
    }

    private String safe(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("|", "")
                .replace("\r\n", " ")
                .replace("\n", " ")
                .replace("\r", " ")
                .trim();
    }
}
