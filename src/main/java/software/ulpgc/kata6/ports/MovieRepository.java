package software.ulpgc.kata6.ports;

import software.ulpgc.kata6.domain.model.Movie;

import java.util.List;

public interface MovieRepository {
    List<Movie> findAll();
}
