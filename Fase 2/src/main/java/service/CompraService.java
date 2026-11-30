package service;

import com.mongodb.MongoException;
import com.mongodb.client.ClientSession;
import dao.CompraDAO;
import dao.FornecedorDAO;
import dao.ProdutoDAO;
import model.Compra;
import model.Fornecedor;
import model.ItemCompra;
import model.Produto;
import util.InputUtil;
import util.MongoConnectionFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CompraService {

    private final FornecedorDAO fornecedorDAO = new FornecedorDAO();
    private final ProdutoDAO produtoDAO = new ProdutoDAO();
    private final CompraDAO compraDAO = new CompraDAO();

    public void registrarCompra() {
        System.out.println("--- REGISTRAR COMPRA ---");
        List<Fornecedor> fornecedores = fornecedorDAO.listarTodos();
        if (fornecedores.isEmpty()) {
            System.out.println("Nenhum fornecedor cadastrado. Cadastre um fornecedor primeiro.");
            return;
        }

        System.out.println("Fornecedores disponíveis:");
        for (Fornecedor f : fornecedores) {
            System.out.println(f.getIdFornecedor() + " - " + f.getNome() + " (CNPJ: " + f.getCnpj() + ")");
        }

        int idFornecedor = InputUtil.lerInt("Informe o ID do fornecedor: ");
        Fornecedor fornecedor = fornecedorDAO.buscarPorId(idFornecedor);
        if (fornecedor == null) {
            System.out.println("Fornecedor não encontrado.");
            return;
        }

        List<ItemCompra> itens = new ArrayList<>();
        boolean continuar = true;

        while (continuar) {
            List<Produto> produtos = produtoDAO.listarTodos();
            if (produtos.isEmpty()) {
                System.out.println("Nenhum produto cadastrado no momento.");
                return;
            }

            System.out.println("\nProdutos disponíveis:");
            System.out.println(String.format("%-5s | %-30s | %-10s", "ID", "NOME", "ESTOQUE ATUAL"));
            for (Produto p : produtos) {
                System.out.println(String.format("%-5d | %-30s | %-10d",
                        p.getIdProduto(), p.getNome(), p.getQuantidadeEstoque()));
            }

            int idProduto = InputUtil.lerInt("\nInforme o ID do produto: ");
            Produto produto = produtoDAO.buscarPorId(idProduto);
            if (produto == null) {
                System.out.println("Produto não encontrado.");
                continue;
            }

            int qtd = InputUtil.lerIntPositivo("Informe a quantidade comprada: ");
            BigDecimal precoUnit = InputUtil.lerBigDecimal("Informe o preço unitário (atacado): ");

            ItemCompra item = new ItemCompra();
            item.setIdProduto(produto.getIdProduto());
            item.setProdutoNome(produto.getNome());
            item.setQtdComprada(qtd);
            item.setPrecoUnitario(precoUnit);
            itens.add(item);

            System.out.println("Produto adicionado à compra.");

            String resposta = InputUtil.lerString("Deseja adicionar mais produtos? (s/n): ");
            if (!resposta.equalsIgnoreCase("s")) {
                continuar = false;
            }
        }

        if (itens.isEmpty()) {
            System.out.println("Nenhum produto foi adicionado. Compra cancelada.");
            return;
        }

        System.out.println("\n--- RESUMO DA COMPRA ---");
        System.out.println("Fornecedor: " + fornecedor.getNome());
        System.out.println("Data: " + LocalDate.now());
        System.out.println("Itens:");

        BigDecimal totalGeral = BigDecimal.ZERO;
        for (ItemCompra ic : itens) {
            BigDecimal subtotal = ic.getPrecoUnitario().multiply(BigDecimal.valueOf(ic.getQtdComprada()));
            totalGeral = totalGeral.add(subtotal);
            System.out.println(String.format("- %s | Qtd: %d | Preço Unit: R$ %.2f | Subtotal: R$ %.2f",
                    ic.getProdutoNome(), ic.getQtdComprada(), ic.getPrecoUnitario(), subtotal));
        }
        System.out.println("Total da Compra: R$ " + totalGeral);

        String conf = InputUtil.lerString("Confirma a compra? (s/n): ");
        if (!conf.equalsIgnoreCase("s")) {
            System.out.println("Compra cancelada.");
            return;
        }

        try (ClientSession session = MongoConnectionFactory.getClient().startSession()) {
            session.startTransaction();
            try {
                for (ItemCompra ic : itens) {
                    Produto p = produtoDAO.buscarPorId(session, ic.getIdProduto());
                    if (p == null) {
                        throw new IllegalStateException("Produto não encontrado durante a transação: " + ic.getIdProduto());
                    }
                    int novoEstoque = p.getQuantidadeEstoque() + ic.getQtdComprada();
                    produtoDAO.atualizarEstoque(session, p.getIdProduto(), novoEstoque);
                }

                Compra compra = new Compra();
                compra.setDataCompra(LocalDate.now());
                compra.setValorTotal(totalGeral);
                compra.setIdFornecedor(fornecedor.getIdFornecedor());
                compra.setNomeFornecedor(fornecedor.getNome());
                compra.setItens(itens);

                int idCompra = compraDAO.inserir(session, compra);
                session.commitTransaction();
                System.out.println("Compra registrada com sucesso! ID da compra: " + idCompra + ", Total: R$ " + totalGeral);
            } catch (Exception e) {
                session.abortTransaction();
                System.out.println("Erro na transação. Rollback executado.");
                System.out.println("Erro ao registrar a compra: " + e.getMessage());
            }
        } catch (MongoException e) {
            System.out.println("Erro ao iniciar a transação de compra: " + e.getMessage());
            System.out.println("Verifique se o MongoDB está em replica set (rs0).");
        }
    }

    public void consultarCompras() {
        System.out.println("--- CONSULTAR COMPRAS ---");
        List<Compra> compras = compraDAO.listarTodos();
        if (compras.isEmpty()) {
            System.out.println("Nenhuma compra registrada.");
            return;
        }

        System.out.println("1 - Listar todas as compras");
        System.out.println("2 - Buscar compra por ID");
        int op = InputUtil.lerInt("Escolha uma opção: ");

        if (op == 1) {
            System.out.println(String.format("%-5s | %-12s | %-30s | %-15s", "ID", "DATA", "FORNECEDOR", "VALOR TOTAL"));
            for (Compra c : compras) {
                String nomeFornecedor = c.getNomeFornecedor() != null ? c.getNomeFornecedor() : "Desconhecido";
                System.out.println(String.format("%-5d | %-12s | %-30s | R$ %-12.2f",
                        c.getIdCompra(), c.getDataCompra(), nomeFornecedor, c.getValorTotal()));
            }
        } else if (op == 2) {
            int idBusca = InputUtil.lerInt("Informe o ID da compra: ");
            Compra c = compraDAO.buscarPorId(idBusca);
            if (c != null) {
                System.out.println("\n--- DETALHES DA COMPRA ---");
                System.out.println("ID: " + c.getIdCompra());
                System.out.println("Data: " + c.getDataCompra());
                System.out.println("Fornecedor: " + (c.getNomeFornecedor() != null ? c.getNomeFornecedor() : "Desconhecido"));
                System.out.println("Valor Total: R$ " + c.getValorTotal());
                System.out.println("Itens:");
                for (ItemCompra ic : c.getItens()) {
                    System.out.println("- " + ic.getProdutoNome()
                            + " | Qtd: " + ic.getQtdComprada()
                            + " | Preço Unit: R$ " + ic.getPrecoUnitario());
                }
            } else {
                System.out.println("Compra não encontrada.");
            }
        } else {
            System.out.println("Opção inválida.");
        }
    }
}
