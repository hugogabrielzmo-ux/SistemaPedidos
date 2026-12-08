import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAO {
    public void cadastrar(String descricao) throws SQLException {
        String sql = "INSERT INTO pedidos (descricao) VALUES (?)";
        try (Connection c = Conexao.conectar(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, descricao);
            p.executeUpdate();
        }
    }

    public void listar() throws SQLException {
        try (Connection c = Conexao.conectar();
             PreparedStatement p = c.prepareStatement("SELECT * FROM pedidos ORDER BY id");
             ResultSet r = p.executeQuery()) {
            while (r.next()) {
                System.out.printf("%d | %s | %s%n", r.getInt("id"),
                    r.getString("descricao"), r.getString("status"));
            }
        }
    }

    public boolean atualizar(int id, String descricao) throws SQLException {
        try (Connection c = Conexao.conectar(); PreparedStatement p = c.prepareStatement(
                "UPDATE pedidos SET descricao=? WHERE id=? AND status='PENDENTE'")) {
            p.setString(1, descricao);
            p.setInt(2, id);
            return p.executeUpdate() > 0;
        }
    }

    public boolean excluir(int id) throws SQLException {
        try (Connection c = Conexao.conectar(); PreparedStatement p = c.prepareStatement(
                "DELETE FROM pedidos WHERE id=? AND status <> 'EM PREPARO'")) {
            p.setInt(1, id);
            return p.executeUpdate() > 0;
        }
    }

    public List<Integer> buscarPendentes() throws SQLException {
        List<Integer> ids = new ArrayList<>();
        try (Connection c = Conexao.conectar(); PreparedStatement p = c.prepareStatement(
                "SELECT id FROM pedidos WHERE status='PENDENTE' ORDER BY id"); ResultSet r = p.executeQuery()) {
            while (r.next()) ids.add(r.getInt("id"));
        }
        return ids;
    }

    // A condição no UPDATE impede que duas threads assumam o mesmo pedido.
    public boolean mudarStatus(int id, String anterior, String novo) throws SQLException {
        try (Connection c = Conexao.conectar(); PreparedStatement p = c.prepareStatement(
                "UPDATE pedidos SET status=? WHERE id=? AND status=?")) {
            p.setString(1, novo);
            p.setInt(2, id);
            p.setString(3, anterior);
            return p.executeUpdate() > 0;
        }
    }
}
