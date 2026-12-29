package software.ulpgc.kata6.adapters;

import software.ulpgc.kata6.domain.model.Movie;
import software.ulpgc.kata6.ports.MovieRepository;
import software.ulpgc.kata6.ports.RepositoryException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SqliteMovieRepository implements MovieRepository {
    private final String jdbcUrl;

    public SqliteMovieRepository(String databasePath) {
        this.jdbcUrl = "jdbc:sqlite:" + databasePath;
    }

    @Override
    public List<Movie> findAll() {
        String sql = "SELECT id, title, genre, release_year, rating FROM movies ORDER BY id";
        List<Movie> movies = new ArrayList<>();

        try (Connection connection = DriverManager.getConnection(jdbcUrl);
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                movies.add(mapRow(resultSet));
            }
            return movies;
        } catch (SQLException e) {
            throw new RepositoryException("Error reading movies from SQLite (" + jdbcUrl + "): " + e.getMessage(), e);
        }
    }

    @Override
    public List<Movie> findByGenre(String genre) {
        String sql = """
                SELECT id, title, genre, release_year, rating
                FROM movies
                WHERE LOWER(genre) = LOWER(?)
                ORDER BY rating DESC, title ASC
                """;
        List<Movie> movies = new ArrayList<>();

        try (Connection connection = DriverManager.getConnection(jdbcUrl);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, genre);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    movies.add(mapRow(resultSet));
                }
            }
            return movies;
        } catch (SQLException e) {
            throw new RepositoryException("Error filtering movies by genre '" + genre + "': " + e.getMessage(), e);
        }
    }

    private Movie mapRow(ResultSet rs) throws SQLException {
        return new Movie(
                rs.getInt("id"),
                rs.getString("title"),
                rs.getString("genre"),
                rs.getInt("release_year"),
                rs.getDouble("rating")
        );
    }
}
