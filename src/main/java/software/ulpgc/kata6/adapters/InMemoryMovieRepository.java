package software.ulpgc.kata6.adapters;

import software.ulpgc.kata6.domain.model.Movie;
import software.ulpgc.kata6.ports.MovieRepository;

import java.util.Comparator;
import java.util.List;

public class InMemoryMovieRepository implements MovieRepository {
    private final List<Movie> movies = List.of(
            new Movie(1, "Inception", "Sci-Fi", 2010, 8.8),
            new Movie(2, "Interstellar", "Sci-Fi", 2014, 8.7),
            new Movie(3, "The Dark Knight", "Action", 2008, 9.0),
            new Movie(4, "Parasite", "Thriller", 2019, 8.5),
            new Movie(5, "Spirited Away", "Animation", 2001, 8.6),
            new Movie(6, "Blade Runner 2049", "Sci-Fi", 2017, 8.0),
            new Movie(7, "Mad Max: Fury Road", "Action", 2015, 8.1),
            new Movie(8, "Your Name", "Animation", 2016, 8.4)
    );

    @Override
    public List<Movie> findAll() {
        return movies;
    }

    @Override
    public List<Movie> findByGenre(String genre) {
        return movies.stream()
                .filter(movie -> movie.genre().equalsIgnoreCase(genre))
                .sorted(Comparator.comparingDouble(Movie::rating).reversed()
                        .thenComparing(Movie::title))
                .toList();
    }

    @Override
    public List<Movie> findByMinRating(double minRating) {
        return movies.stream()
                .filter(movie -> movie.rating() >= minRating)
                .sorted(Comparator.comparingDouble(Movie::rating).reversed()
                        .thenComparing(Movie::title))
                .toList();
    }
}
