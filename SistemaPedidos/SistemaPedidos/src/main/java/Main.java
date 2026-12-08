import java.util.*;
import java.sql.SQLException;


public class Main {
    public static void main(String[] args) {
        try {
            Conexao.criarTabela();
        } catch (Exception e) {
            System.out.println("Erro ao iniciar banco: " + e.getMessage());
            return;
        }
        PedidoDAO dao = new PedidoDAO();
        List<Thread> threads = new ArrayList<>();
        try (Scanner teclado = new Scanner(System.in)) {
            while (true) {
                System.out.println("\n======= SISTEMA DE PEDIDOS =======\n1 - Cadastrar pedido\n2 - Listar pedidos\n3 - Atualizar pedido\n4 - Excluir pedido\n5 - Processar pedidos\n0 - Sair");
                System.out.print("Opcao: ");
                if (!teclado.hasNextLine()) break;
                String opcao = teclado.nextLine();
                if (opcao.equals("0")) break;
                try {
                    switch (opcao) {
                        case "1":
                            dao.cadastrar(ler(teclado, "Descricao: "));
                            System.out.println("[JDBC] Pedido cadastrado!");
                            break;
                        case "2": dao.listar(); break;
                        case "3":
                            int id = Integer.parseInt(ler(teclado, "ID: "));
                            System.out.println(dao.atualizar(id, ler(teclado, "Nova descricao: "))
                                ? "[JDBC] Atualizado!" : "Pedido inexistente ou nao pendente.");
                            break;
                        case "4":
                            System.out.println(dao.excluir(Integer.parseInt(ler(teclado, "ID: ")))
                                ? "[JDBC] Excluido!" : "Pedido inexistente ou em preparo.");
                            break;
                        case "5":
                            List<Integer> pendentes = dao.buscarPendentes();
                            for (int pedido : pendentes) {
                                Thread t = new Thread(new PedidoThread(pedido, dao), "Cozinha-" + pedido);
                                threads.add(t);
                                // start executa o preparo em paralelo ao menu.
                                t.start();
                            }
                            System.out.println("[Principal] Threads iniciadas: " + pendentes.size());
                            break;
                        default: System.out.println("Opcao invalida.");
                    }
                } catch (SQLException e) {
                    System.out.println("[JDBC] Erro: " + e.getMessage());
                } catch (IllegalArgumentException e) {
                    System.out.println("Entrada invalida: " + e.getMessage());
                }
            }
            // Aguarda os preparos antes de encerrar o programa.
            for (Thread t : threads) t.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println("[Principal] Sistema encerrado.");
    }

    private static String ler(Scanner teclado, String mensagem) {
        System.out.print(mensagem);
        return teclado.nextLine();
    }

}
