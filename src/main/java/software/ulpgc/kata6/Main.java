package software.ulpgc.kata6;

import software.ulpgc.kata6.adapters.InMemoryMovieRepository;
import software.ulpgc.kata6.adapters.SqliteMovieRepository;
import software.ulpgc.kata6.domain.MovieCatalogService;
import software.ulpgc.kata6.ports.MovieRepository;
import software.ulpgc.kata6.ports.RepositoryException;

public class Main {
    public static void main(String[] args) {
        String dbPath = args.length > 0 ? args[0] : "database/movies.db";
        String genreFilter = args.length > 1 ? args[1] : "Sci-Fi";

        System.out.println("=== Adapter 1: SQLite (" + dbPath + ") ===");
        runCatalog(new SqliteMovieRepository(dbPath), genreFilter);

        System.out.println("=== Adapter 2: In-Memory ===");
        runCatalog(new InMemoryMovieRepository(), genreFilter);
    }

    private static void runCatalog(MovieRepository repository, String genreFilter) {
        MovieCatalogService service = new MovieCatalogService(repository);
        try {
            System.out.println(service.buildSummary());
            System.out.println(service.buildGenreSummary(genreFilter));
        } catch (RepositoryException e) {
            System.err.println("Controlled persistence error: " + e.getMessage());
        }
    }
}
