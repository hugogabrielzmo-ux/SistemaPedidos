import java.sql.SQLException;

public class PedidoThread implements Runnable {
    private final int id;
    private final PedidoDAO dao;

    public PedidoThread(int id, PedidoDAO dao) {
        this.id = id;
        this.dao = dao;
    }

    @Override
    public void run() {
        String nome = "[" + Thread.currentThread().getName() + "] ";
        try {
            if (!dao.mudarStatus(id, "PENDENTE", "EM PREPARO")) return;
            System.out.println(nome + "Preparando pedido " + id);
            // Simula o tempo de preparo sem bloquear a thread principal.
            Thread.sleep(5000);
            if (dao.mudarStatus(id, "EM PREPARO", "CONCLUIDO"))
                System.out.println(nome + "Pedido " + id + " concluido!");
        } catch (InterruptedException e) {
            try { dao.mudarStatus(id, "EM PREPARO", "PENDENTE"); }
            catch (SQLException erro) { System.out.println(nome + erro.getMessage()); }
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            System.out.println(nome + "Erro JDBC: " + e.getMessage());
        }
    }
}
