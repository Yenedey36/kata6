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

    public List<Movie> getMoviesWithMinRating(double minRating) {
        if (minRating < 0.0 || minRating > 10.0) {
            throw new IllegalArgumentException("Minimum rating must be between 0.0 and 10.0");
        }
        return repository.findByMinRating(minRating);
    }

    public String buildSummary() {
        return formatMovies("All movies", getAllMovies());
    }

    public String buildGenreSummary(String genre) {
        return formatMovies("Genre: " + genre, getMoviesByGenre(genre));
    }

    public String buildTopRatedSummary(double minRating) {
        return formatMovies(String.format("Rating >= %.1f", minRating), getMoviesWithMinRating(minRating));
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
