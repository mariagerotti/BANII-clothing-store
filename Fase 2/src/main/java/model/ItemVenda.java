package model;

import java.math.BigDecimal;

/**
 * Item de uma venda. Embutido no documento da venda (snapshot histórico).
 */
public class ItemVenda {
    private int idProduto;
    private String produtoNome;
    private int qtdVendida;
    private BigDecimal precoUnitario;

    public ItemVenda() {
    }

    public ItemVenda(int idProduto, String produtoNome, int qtdVendida, BigDecimal precoUnitario) {
        this.idProduto = idProduto;
        this.produtoNome = produtoNome;
        this.qtdVendida = qtdVendida;
        this.precoUnitario = precoUnitario;
    }

    public int getIdProduto() {
        return idProduto;
    }

    public void setIdProduto(int idProduto) {
        this.idProduto = idProduto;
    }

    public String getProdutoNome() {
        return produtoNome;
    }

    public void setProdutoNome(String produtoNome) {
        this.produtoNome = produtoNome;
    }

    public int getQtdVendida() {
        return qtdVendida;
    }

    public void setQtdVendida(int qtdVendida) {
        this.qtdVendida = qtdVendida;
    }

    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    public void setPrecoUnitario(BigDecimal precoUnitario) {
        this.precoUnitario = precoUnitario;
    }
}
