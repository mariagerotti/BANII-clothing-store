package service;

import dao.CategoriaDAO;
import dao.CompraDAO;
import dao.FornecedorDAO;
import dao.MarcaDAO;
import dao.ProdutoDAO;
import dao.VendaDAO;
import model.Categoria;
import model.Compra;
import model.Fornecedor;
import model.ItemCompra;
import model.ItemVenda;
import model.Marca;
import model.Produto;
import model.Venda;
import util.InputUtil;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Relatórios equivalentes à Fase 1, usando documentos embutidos
 * (sem JOINs SQL). Os nomes exibidos vêm dos snapshots históricos.
 */
public class RelatorioService {

    private final VendaDAO vendaDAO = new VendaDAO();
    private final CompraDAO compraDAO = new CompraDAO();
    private final ProdutoDAO produtoDAO = new ProdutoDAO();
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();
    private final MarcaDAO marcaDAO = new MarcaDAO();
    private final FornecedorDAO fornecedorDAO = new FornecedorDAO();

    public void relatorioVendasPorPeriodo() {
        System.out.println("\n--- RELATÓRIO: VENDAS POR PERÍODO ---");
        LocalDate dtInicio = InputUtil.lerData("Informe a data de início (dd/MM/yyyy): ");
        LocalDate dtFim = InputUtil.lerData("Informe a data de fim (dd/MM/yyyy): ");

        List<Venda> vendas = vendaDAO.listarPorPeriodo(dtInicio, dtFim);
        if (vendas.isEmpty()) {
            System.out.println("Nenhuma venda encontrada no período.");
            return;
        }

        System.out.println(String.format("\n%-5s | %-12s | %-20s | %-20s | %-4s | %-12s | %-12s",
                "ID", "DATA", "CLIENTE", "PRODUTO", "QTD", "PREÇO UNIT.", "SUBTOTAL"));
        System.out.println("------------------------------------------------------------------------------------------------------");

        BigDecimal totalGeral = BigDecimal.ZERO;
        for (Venda v : vendas) {
            String cliente = v.getNomeCliente() != null ? v.getNomeCliente() : "Desconhecido";
            for (ItemVenda iv : v.getItens()) {
                BigDecimal subtotal = iv.getPrecoUnitario().multiply(BigDecimal.valueOf(iv.getQtdVendida()));
                System.out.println(String.format("%-5d | %-12s | %-20s | %-20s | %-4d | R$ %-9.2f | R$ %-9.2f",
                        v.getIdVenda(), v.getDataVenda(), cliente, iv.getProdutoNome(),
                        iv.getQtdVendida(), iv.getPrecoUnitario(), subtotal));
            }
            totalGeral = totalGeral.add(v.getValorTotal());
        }
        System.out.println("------------------------------------------------------------------------------------------------------");
        System.out.println("Total Geral (Soma das vendas): R$ " + totalGeral);
    }

    public void relatorioProdutosEstoque() {
        System.out.println("\n--- RELATÓRIO: PRODUTOS E ESTOQUE ---");
        System.out.println("1 - Todos os produtos");
        System.out.println("2 - Filtrar por categoria");
        System.out.println("3 - Filtrar por marca");
        System.out.println("4 - Produtos com estoque abaixo de...");
        System.out.println("0 - Voltar");

        int opcao = InputUtil.lerInt("Escolha o filtro: ");
        if (opcao == 0) {
            return;
        }

        List<Produto> produtos;
        if (opcao == 1) {
            produtos = produtoDAO.listarTodos();
        } else if (opcao == 2) {
            for (Categoria c : categoriaDAO.listarTodos()) {
                System.out.println(c.getIdCategoria() + " - " + c.getNome());
            }
            int idCategoria = InputUtil.lerInt("Informe o ID da categoria: ");
            produtos = produtoDAO.listarPorCategoria(idCategoria);
        } else if (opcao == 3) {
            for (Marca m : marcaDAO.listarTodos()) {
                System.out.println(m.getIdMarca() + " - " + m.getNome());
            }
            int idMarca = InputUtil.lerInt("Informe o ID da marca: ");
            produtos = produtoDAO.listarPorMarca(idMarca);
        } else if (opcao == 4) {
            int qtdMin = InputUtil.lerInt("Informe a quantidade mínima: ");
            produtos = produtoDAO.listarComEstoqueAbaixoDe(qtdMin);
        } else {
            System.out.println("Opção inválida.");
            return;
        }

        produtos = new ArrayList<>(produtos);
        produtos.sort(Comparator
                .comparing(Produto::getNomeCategoria, Comparator.nullsLast(String::compareToIgnoreCase))
                .thenComparing(Produto::getNome, Comparator.nullsLast(String::compareToIgnoreCase)));

        if (produtos.isEmpty()) {
            System.out.println("Nenhum produto encontrado com os filtros informados.");
            return;
        }

        System.out.println(String.format("\n%-5s | %-25s | %-15s | %-15s | %-8s | %-10s | %-10s | %-8s",
                "ID", "PRODUTO", "MARCA", "CATEGORIA", "TAMANHO", "COR", "PREÇO", "ESTOQUE"));
        System.out.println("-----------------------------------------------------------------------------------------------------------------");

        for (Produto p : produtos) {
            System.out.println(String.format("%-5d | %-25s | %-15s | %-15s | %-8s | %-10s | R$ %-7.2f | %-8d",
                    p.getIdProduto(),
                    p.getNome(),
                    p.getNomeMarca() != null ? p.getNomeMarca() : "",
                    p.getNomeCategoria() != null ? p.getNomeCategoria() : "",
                    p.getTamanho(),
                    p.getCor(),
                    p.getPreco(),
                    p.getQuantidadeEstoque()));
        }
    }

    public void relatorioComprasPorFornecedor() {
        System.out.println("\n--- RELATÓRIO: COMPRAS POR FORNECEDOR ---");
        System.out.println("1 - Por período");
        System.out.println("2 - Por fornecedor");
        System.out.println("0 - Voltar");

        int opcao = InputUtil.lerInt("Escolha o filtro: ");
        if (opcao == 0) {
            return;
        }

        List<Compra> compras;
        if (opcao == 1) {
            LocalDate dtInicio = InputUtil.lerData("Data de início (dd/MM/yyyy): ");
            LocalDate dtFim = InputUtil.lerData("Data de fim (dd/MM/yyyy): ");
            compras = compraDAO.listarPorPeriodo(dtInicio, dtFim);
        } else if (opcao == 2) {
            for (Fornecedor f : fornecedorDAO.listarTodos()) {
                System.out.println(f.getIdFornecedor() + " - " + f.getNome());
            }
            int idFornecedor = InputUtil.lerInt("Informe o ID do fornecedor: ");
            compras = compraDAO.listarPorFornecedor(idFornecedor);
        } else {
            System.out.println("Opção inválida.");
            return;
        }

        compras = new ArrayList<>(compras);
        compras.sort(Comparator
                .comparing(Compra::getNomeFornecedor, Comparator.nullsLast(String::compareToIgnoreCase))
                .thenComparing(Compra::getDataCompra, Comparator.nullsLast(Comparator.naturalOrder())));

        if (compras.isEmpty()) {
            System.out.println("Nenhuma compra encontrada.");
            return;
        }

        System.out.println(String.format("\n%-20s | %-10s | %-12s | %-20s | %-4s | %-12s | %-12s",
                "FORNECEDOR", "ID COMPRA", "DATA", "PRODUTO", "QTD", "PREÇO UNIT.", "SUBTOTAL"));
        System.out.println("------------------------------------------------------------------------------------------------------");

        for (Compra c : compras) {
            String fornecedor = c.getNomeFornecedor() != null ? c.getNomeFornecedor() : "Desconhecido";
            for (ItemCompra ic : c.getItens()) {
                BigDecimal subtotal = ic.getPrecoUnitario().multiply(BigDecimal.valueOf(ic.getQtdComprada()));
                System.out.println(String.format("%-20s | %-10d | %-12s | %-20s | %-4d | R$ %-9.2f | R$ %-9.2f",
                        fornecedor, c.getIdCompra(), c.getDataCompra(),
                        ic.getProdutoNome(), ic.getQtdComprada(), ic.getPrecoUnitario(), subtotal));
            }
        }
    }
}
