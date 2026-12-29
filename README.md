# Kata 6 — SQLite Persistence and Hexagonal Architecture

Java application for querying and summarizing a movie catalog while decoupling domain logic from persistence through a **Ports and Adapters (Hexagonal)** architecture. It demonstrates how to swap between **SQLite** and an **in-memory** adapter without modifying the domain model or use case.

- **Explanatory video:** [Video](https://drive.google.com/file/d/19CEycuQrrxDbkPuMcJDvTI-_GmB5xoX7/view?usp=sharing)

## Objective

Demonstrate that a clean separation between domain and infrastructure makes it possible to introduce SQLite persistence (JDBC connection, parameterized `PreparedStatement` queries, `ResultSet`-to-domain mapping, safe resource closing, and explicit error handling) without leaking database concerns into the application core.

## Requirements and Dependencies

- **JDK:** OpenJDK 24 (`maven.compiler.source` / `target` = `24`)
- **Build tool:** Maven 3.9+ (or IntelliJ IDEA's bundled Maven)
- **SQLite JDBC driver:** `org.xerial:sqlite-jdbc:3.47.1.0` (configured in `pom.xml`)

## Project Structure and Main Classes

```text
kata6/
├── database/
│   ├── schema.sql                # SQL script to create and seed the movies table (8 records)
│   └── movies.db                 # Ready-to-run SQLite database file
├── pom.xml                       # Maven configuration and sqlite-jdbc dependency
├── README.md
└── src/main/java/software/ulpgc/kata6/
    ├── Main.java                                 # Entry point: runs and compares both adapters
    ├── domain/
    │   ├── MovieCatalogService.java              # Use case (depends only on the MovieRepository port)
    │   └── model/
    │       └── Movie.java                        # Domain entity (pure record with no SQL dependencies)
    ├── ports/
    │   ├── MovieRepository.java                  # Output port shared by all persistence adapters
    │   └── RepositoryException.java              # Controlled persistence exception
    └── adapters/
        ├── SqliteMovieRepository.java            # SQLite adapter (PreparedStatement, try-with-resources, private mapping)
        ├── InMemoryMovieRepository.java          # Secondary in-memory adapter implementing the same port
        └── SqliteDatabaseInitializer.java        # Helper to regenerate database/movies.db from schema.sql
```

### Design Decisions

- **`MovieRepository`** acts as the **output port**; `MovieCatalogService` never imports `java.sql.*` and has no knowledge of SQLite.
- **`ResultSet` never leaves the adapter:** `SqliteMovieRepository` maps each row to a `Movie` via the private `mapRow(ResultSet)` method.
- **Parameterized queries:** `findByGenre` and `findByMinRating` use `PreparedStatement` with `?` placeholders (`setString` / `setDouble`) rather than string concatenation.
- **Resource management and error handling:** `Connection`, `PreparedStatement`, and `ResultSet` are always closed via `try-with-resources`. Any `SQLException` or missing `.db` file throws a descriptive `RepositoryException` instead of silently returning empty lists or accidentally creating an empty database file.
- **Swapping storage:** replacing SQLite with another database, file format, or external source only requires adding a new class that implements `MovieRepository` and changing the instantiation line in `Main`.

## Deliberate Repetitions

The kata was repeated in three clearly identifiable iterations in the Git history, keeping the same hexagonal structure with small, controlled variations:

1. **Repetition 1 (baseline):** created the `Movie` model, `MovieRepository` port, `MovieCatalogService` use case, initial `movies` table (5 records in `database/schema.sql`), SQLite adapter (`findAll`), and in-memory adapter.
2. **Repetition 2 (parameterized query and expanded dataset):** expanded the dataset to 8 movies and added a parameterized genre query (`findByGenre`) using `PreparedStatement`.
3. **Repetition 3 (final evaluable version):** added a numeric parameterized query (`findByMinRating`), explicit existence check for the `.db` file before opening JDBC connections, and automatic equivalence verification between both adapters in `Main`.

## Verification

1. **Querying the included SQLite database (`database/movies.db`):**
   - Running `Main` via `SqliteMovieRepository` returns all 8 movies ordered by `id` (average rating `8.51`), the 3 `Sci-Fi` movies ordered by rating descending (`Inception`, `Interstellar`, `Blade Runner 2049`), and the 5 movies rated `>= 8.5`.
2. **Adapter comparison (SQLite vs. In-Memory):**
   - `Main` runs the same `MovieCatalogService` against both `SqliteMovieRepository` and `InMemoryMovieRepository`, confirming identical results (`Results match: true`).
3. **Controlled connection failure (missing database file):**
   - Temporarily renaming `database/movies.db` to `database/movies.db.bak` and running `Main` triggers a controlled `RepositoryException` without creating an empty `.db` file:
     ```text
     Controlled persistence error: SQLite database file not found at: database/movies.db
     ```
   - The application handles the error gracefully and `InMemoryMovieRepository` continues working normally. After verification, `database/movies.db` was restored.
