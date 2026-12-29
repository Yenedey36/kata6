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

    public String buildSummary() {
        List<Movie> movies = repository.findAll();
        double averageRating = movies.stream()
                .mapToDouble(Movie::rating)
                .average()
                .orElse(0.0);

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Total movies: %d | Average rating: %.2f%n", movies.size(), averageRating));
        for (Movie movie : movies) {
            sb.append(String.format("  [%d] %s (%d) - %s | Rating: %.1f%n",
                    movie.id(), movie.title(), movie.releaseYear(), movie.genre(), movie.rating()));
        }
        return sb.toString();
    }
}
