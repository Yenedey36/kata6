package software.ulpgc.kata6;

import software.ulpgc.kata6.adapters.InMemoryMovieRepository;
import software.ulpgc.kata6.adapters.SqliteMovieRepository;
import software.ulpgc.kata6.domain.MovieCatalogService;
import software.ulpgc.kata6.domain.model.Movie;
import software.ulpgc.kata6.ports.MovieRepository;
import software.ulpgc.kata6.ports.RepositoryException;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        String dbPath = args.length > 0 ? args[0] : "database/movies.db";
        String genreFilter = args.length > 1 ? args[1] : "Sci-Fi";
        double minRating = args.length > 2 ? Double.parseDouble(args[2]) : 8.5;

        MovieRepository sqliteRepository = new SqliteMovieRepository(dbPath);
        MovieRepository inMemoryRepository = new InMemoryMovieRepository();

        System.out.println("=== Adapter 1: SQLite (" + dbPath + ") ===");
        List<Movie> sqliteResult = runCatalog(sqliteRepository, genreFilter, minRating);

        System.out.println("=== Adapter 2: In-Memory ===");
        List<Movie> inMemoryResult = runCatalog(inMemoryRepository, genreFilter, minRating);

        if (sqliteResult != null && inMemoryResult != null) {
            boolean matches = sqliteResult.equals(inMemoryResult);
            System.out.println("=== Adapter Comparison (SQLite vs In-Memory) ===");
            System.out.println("Results match: " + matches);
        }
    }

    private static List<Movie> runCatalog(MovieRepository repository, String genreFilter, double minRating) {
        MovieCatalogService service = new MovieCatalogService(repository);
        try {
            System.out.println(service.buildSummary());
            System.out.println(service.buildGenreSummary(genreFilter));
            System.out.println(service.buildTopRatedSummary(minRating));
            return service.getAllMovies();
        } catch (RepositoryException e) {
            System.out.flush();
            System.err.println("Controlled persistence error: " + e.getMessage());
            System.err.println();
            return null;
        }
    }
}
