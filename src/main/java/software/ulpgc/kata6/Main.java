package software.ulpgc.kata6;

import software.ulpgc.kata6.adapters.InMemoryMovieRepository;
import software.ulpgc.kata6.adapters.SqliteMovieRepository;
import software.ulpgc.kata6.domain.MovieCatalogService;
import software.ulpgc.kata6.ports.MovieRepository;
import software.ulpgc.kata6.ports.RepositoryException;

public class Main {
    public static void main(String[] args) {
        String dbPath = args.length > 0 ? args[0] : "database/movies.db";

        System.out.println("=== Adapter 1: SQLite (" + dbPath + ") ===");
        runCatalog(new SqliteMovieRepository(dbPath));

        System.out.println("=== Adapter 2: In-Memory ===");
        runCatalog(new InMemoryMovieRepository());
    }

    private static void runCatalog(MovieRepository repository) {
        MovieCatalogService service = new MovieCatalogService(repository);
        try {
            System.out.println(service.buildSummary());
        } catch (RepositoryException e) {
            System.err.println("Controlled persistence error: " + e.getMessage());
        }
    }
}
