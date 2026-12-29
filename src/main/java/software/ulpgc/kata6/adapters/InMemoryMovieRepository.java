package software.ulpgc.kata6.adapters;

import software.ulpgc.kata6.domain.model.Movie;
import software.ulpgc.kata6.ports.MovieRepository;

import java.util.List;

public class InMemoryMovieRepository implements MovieRepository {
    private final List<Movie> movies = List.of(
            new Movie(1, "Inception", "Sci-Fi", 2010, 8.8),
            new Movie(2, "Interstellar", "Sci-Fi", 2014, 8.7),
            new Movie(3, "The Dark Knight", "Action", 2008, 9.0),
            new Movie(4, "Parasite", "Thriller", 2019, 8.5),
            new Movie(5, "Spirited Away", "Animation", 2001, 8.6)
    );

    @Override
    public List<Movie> findAll() {
        return movies;
    }
}
