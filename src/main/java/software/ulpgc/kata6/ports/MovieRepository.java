package software.ulpgc.kata6.ports;

import software.ulpgc.kata6.domain.model.Movie;

import java.util.List;

public interface MovieRepository {
    List<Movie> findAll();
    List<Movie> findByGenre(String genre);
    List<Movie> findByMinRating(double minRating);
}
