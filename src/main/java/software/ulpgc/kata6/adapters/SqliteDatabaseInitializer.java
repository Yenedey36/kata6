package software.ulpgc.kata6.adapters;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class SqliteDatabaseInitializer {
    public static void main(String[] args) throws IOException, SQLException {
        Path schemaPath = Path.of("database", "schema.sql");
        Path dbPath = Path.of("database", "movies.db");
        String sqlScript = Files.readString(schemaPath);

        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
             Statement statement = connection.createStatement()) {
            for (String rawStatement : sqlScript.split(";")) {
                String trimmed = rawStatement.trim();
                if (!trimmed.isEmpty()) {
                    statement.execute(trimmed);
                }
            }
        }
        System.out.println("SQLite database created and seeded at: " + dbPath);
    }
}
