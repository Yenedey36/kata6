package software.ulpgc.kata6.domain;

import software.ulpgc.kata6.domain.model.Movie;
import software.ulpgc.kata6.ports.MovieRepository;

import java.util.List;

public class MovieCatalogService {
    private final MovieRepository repository;

    public MovieCatalogService(MovieRepository repository) {
        this.repository = repository;
    }

    public List<Movie> getAllMovies() {
        return repository.findAll();
    }

    public List<Movie> getMoviesByGenre(String genre) {
        if (genre == null || genre.isBlank()) {
            throw new IllegalArgumentException("Genre must not be blank");
        }
        return repository.findByGenre(genre.trim());
    }

    public String buildSummary() {
        return formatMovies("All movies", repository.findAll());
    }

    public String buildGenreSummary(String genre) {
        return formatMovies("Genre: " + genre, getMoviesByGenre(genre));
    }

    private String formatMovies(String header, List<Movie> movies) {
        double averageRating = movies.stream()
                .mapToDouble(Movie::rating)
                .average()
                .orElse(0.0);

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%s | Total: %d | Average rating: %.2f%n", header, movies.size(), averageRating));
        for (Movie movie : movies) {
            sb.append(String.format("  [%d] %s (%d) - %s | Rating: %.1f%n",
                    movie.id(), movie.title(), movie.releaseYear(), movie.genre(), movie.rating()));
        }
        return sb.toString();
    }
}
