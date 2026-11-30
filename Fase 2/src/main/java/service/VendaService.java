package service;

import com.mongodb.MongoException;
import com.mongodb.client.ClientSession;
import dao.ClienteDAO;
import dao.ProdutoDAO;
import dao.VendaDAO;
import model.Cliente;
import model.ItemVenda;
import model.Produto;
import model.Venda;
import util.InputUtil;
import util.MongoConnectionFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VendaService {

    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final ProdutoDAO produtoDAO = new ProdutoDAO();
    private final VendaDAO vendaDAO = new VendaDAO();

    public void realizarVenda() {
        System.out.println("--- REALIZAR VENDA ---");
        List<Cliente> clientes = clienteDAO.listarTodos();
        if (clientes.isEmpty()) {
            System.out.println("Nenhum cliente cadastrado. Cadastre um cliente primeiro.");
            return;
        }

        System.out.println("Clientes disponíveis:");
        for (Cliente c : clientes) {
            System.out.println(c.getIdCliente() + " - " + c.getNome());
        }

        int idCliente = InputUtil.lerInt("Informe o ID do cliente: ");
        Cliente cliente = clienteDAO.buscarPorId(idCliente);
        if (cliente == null) {
            System.out.println("Cliente não encontrado.");
            return;
        }

        List<ItemVenda> itens = new ArrayList<>();
        Map<Integer, Integer> qtdReservada = new HashMap<>();
        boolean continuar = true;

        while (continuar) {
            List<Produto> produtos = produtoDAO.listarTodos();
            if (produtos.isEmpty()) {
                System.out.println("Nenhum produto cadastrado no momento.");
                return;
            }

            System.out.println("\nProdutos disponíveis:");
            System.out.println(String.format("%-5s | %-30s | %-10s | %-10s", "ID", "NOME", "PREÇO", "ESTOQUE"));
            for (Produto p : produtos) {
                int disponivel = p.getQuantidadeEstoque() - qtdReservada.getOrDefault(p.getIdProduto(), 0);
                System.out.println(String.format("%-5d | %-30s | R$ %-7.2f | %-10d",
                        p.getIdProduto(), p.getNome(), p.getPreco(), disponivel));
            }

            int idProduto = InputUtil.lerInt("\nInforme o ID do produto: ");
            Produto produto = produtoDAO.buscarPorId(idProduto);
            if (produto == null) {
                System.out.println("Produto não encontrado.");
                continue;
            }

            int qtd = InputUtil.lerIntPositivo("Informe a quantidade: ");
            int disponivel = produto.getQuantidadeEstoque() - qtdReservada.getOrDefault(idProduto, 0);
            if (disponivel < qtd) {
                System.out.println("Estoque insuficiente. Quantidade disponível: " + disponivel);
                continue;
            }

            ItemVenda item = new ItemVenda();
            item.setIdProduto(produto.getIdProduto());
            item.setProdutoNome(produto.getNome());
            item.setQtdVendida(qtd);
            item.setPrecoUnitario(produto.getPreco());
            itens.add(item);
            qtdReservada.merge(idProduto, qtd, Integer::sum);

            System.out.println("Produto adicionado à venda.");

            String resposta = InputUtil.lerString("Deseja adicionar mais produtos? (s/n): ");
            if (!resposta.equalsIgnoreCase("s")) {
                continuar = false;
            }
        }

        if (itens.isEmpty()) {
            System.out.println("Nenhum produto foi adicionado. Venda cancelada.");
            return;
        }

        System.out.println("\n--- RESUMO DA VENDA ---");
        System.out.println("Cliente: " + cliente.getNome());
        System.out.println("Data: " + LocalDate.now());
        System.out.println("Itens:");

        BigDecimal totalGeral = BigDecimal.ZERO;
        for (ItemVenda iv : itens) {
            BigDecimal subtotal = iv.getPrecoUnitario().multiply(BigDecimal.valueOf(iv.getQtdVendida()));
            totalGeral = totalGeral.add(subtotal);
            System.out.println(String.format("- %s | Qtd: %d | Preço Unit: R$ %.2f | Subtotal: R$ %.2f",
                    iv.getProdutoNome(), iv.getQtdVendida(), iv.getPrecoUnitario(), subtotal));
        }
        System.out.println("Total da Venda: R$ " + totalGeral);

        String conf = InputUtil.lerString("Confirma a venda? (s/n): ");
        if (!conf.equalsIgnoreCase("s")) {
            System.out.println("Venda cancelada.");
            return;
        }

        try (ClientSession session = MongoConnectionFactory.getClient().startSession()) {
            session.startTransaction();
            try {
                for (ItemVenda iv : itens) {
                    Produto p = produtoDAO.buscarPorId(session, iv.getIdProduto());
                    if (p == null) {
                        throw new IllegalStateException("Produto não encontrado durante a transação: " + iv.getIdProduto());
                    }
                    if (p.getQuantidadeEstoque() < iv.getQtdVendida()) {
                        throw new IllegalStateException("Estoque insuficiente para o produto: " + p.getNome());
                    }
                    int novoEstoque = p.getQuantidadeEstoque() - iv.getQtdVendida();
                    produtoDAO.atualizarEstoque(session, p.getIdProduto(), novoEstoque);
                }

                Venda venda = new Venda();
                venda.setDataVenda(LocalDate.now());
                venda.setValorTotal(totalGeral);
                venda.setIdCliente(cliente.getIdCliente());
                venda.setNomeCliente(cliente.getNome());
                venda.setItens(itens);

                int idVenda = vendaDAO.inserir(session, venda);
                session.commitTransaction();
                System.out.println("Venda registrada com sucesso! ID da venda: " + idVenda + ", Total: R$ " + totalGeral);
            } catch (Exception e) {
                session.abortTransaction();
                System.out.println("Erro na transação. Rollback executado.");
                System.out.println("Erro ao registrar a venda: " + e.getMessage());
            }
        } catch (MongoException e) {
            System.out.println("Erro ao iniciar a transação de venda: " + e.getMessage());
            System.out.println("Verifique se o MongoDB está em replica set (rs0).");
        }
    }

    public void consultarVendas() {
        System.out.println("--- CONSULTAR VENDAS ---");
        List<Venda> vendas = vendaDAO.listarTodos();
        if (vendas.isEmpty()) {
            System.out.println("Nenhuma venda registrada.");
            return;
        }

        System.out.println("1 - Listar todas as vendas");
        System.out.println("2 - Buscar venda por ID");
        int op = InputUtil.lerInt("Escolha uma opção: ");

        if (op == 1) {
            System.out.println(String.format("%-5s | %-12s | %-30s | %-15s", "ID", "DATA", "CLIENTE", "VALOR TOTAL"));
            for (Venda v : vendas) {
                String nomeCliente = v.getNomeCliente() != null ? v.getNomeCliente() : "Desconhecido";
                System.out.println(String.format("%-5d | %-12s | %-30s | R$ %-12.2f",
                        v.getIdVenda(), v.getDataVenda(), nomeCliente, v.getValorTotal()));
            }
        } else if (op == 2) {
            int idBusca = InputUtil.lerInt("Informe o ID da venda: ");
            Venda v = vendaDAO.buscarPorId(idBusca);
            if (v != null) {
                System.out.println("\n--- DETALHES DA VENDA ---");
                System.out.println("ID: " + v.getIdVenda());
                System.out.println("Data: " + v.getDataVenda());
                System.out.println("Cliente: " + (v.getNomeCliente() != null ? v.getNomeCliente() : "Desconhecido"));
                System.out.println("Valor Total: R$ " + v.getValorTotal());
                System.out.println("Itens:");
                for (ItemVenda iv : v.getItens()) {
                    System.out.println("- " + iv.getProdutoNome()
                            + " | Qtd: " + iv.getQtdVendida()
                            + " | Preço Unit: R$ " + iv.getPrecoUnitario());
                }
            } else {
                System.out.println("Venda não encontrada.");
            }
        } else {
            System.out.println("Opção inválida.");
        }
    }
}
