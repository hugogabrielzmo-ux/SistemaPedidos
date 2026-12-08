import java.sql.*;
import java.nio.file.*;
import java.io.IOException;

public class Conexao {
    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite:pedidos.db?busy_timeout=5000");
    }

    public static void criarTabela() throws SQLException, IOException {
        String sql = Files.readString(Path.of("database/schema.sql"));
        try (Connection c = conectar(); Statement s = c.createStatement()) {
            s.executeUpdate(sql);
        }
    }
}
