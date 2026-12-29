package software.ulpgc.kata6.adapters;

import software.ulpgc.kata6.domain.model.Movie;
import software.ulpgc.kata6.ports.MovieRepository;
import software.ulpgc.kata6.ports.RepositoryException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SqliteMovieRepository implements MovieRepository {
    private final Path databasePath;
    private final String jdbcUrl;

    public SqliteMovieRepository(String databasePath) {
        this.databasePath = Path.of(databasePath);
        this.jdbcUrl = "jdbc:sqlite:" + this.databasePath;
    }

    @Override
    public List<Movie> findAll() {
        String sql = "SELECT id, title, genre, release_year, rating FROM movies ORDER BY id";
        List<Movie> movies = new ArrayList<>();

        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                movies.add(mapRow(resultSet));
            }
            return movies;
        } catch (SQLException e) {
            throw new RepositoryException("SQL error reading all movies from SQLite (" + databasePath + "): " + e.getMessage(), e);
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

        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, genre);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    movies.add(mapRow(resultSet));
                }
            }
            return movies;
        } catch (SQLException e) {
            throw new RepositoryException("SQL error filtering movies by genre '" + genre + "': " + e.getMessage(), e);
        }
    }

    @Override
    public List<Movie> findByMinRating(double minRating) {
        String sql = """
                SELECT id, title, genre, release_year, rating
                FROM movies
                WHERE rating >= ?
                ORDER BY rating DESC, title ASC
                """;
        List<Movie> movies = new ArrayList<>();

        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setDouble(1, minRating);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    movies.add(mapRow(resultSet));
                }
            }
            return movies;
        } catch (SQLException e) {
            throw new RepositoryException("SQL error filtering movies with rating >= " + minRating + ": " + e.getMessage(), e);
        }
    }

    private Connection openConnection() throws SQLException {
        if (!Files.exists(databasePath)) {
            throw new RepositoryException("SQLite database file not found at: " + databasePath);
        }
        return DriverManager.getConnection(jdbcUrl);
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
