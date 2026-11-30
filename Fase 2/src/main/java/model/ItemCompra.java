package model;

import java.math.BigDecimal;

/**
 * Item de uma compra. Embutido no documento da compra (snapshot histórico).
 */
public class ItemCompra {
    private int idProduto;
    private String produtoNome;
    private int qtdComprada;
    private BigDecimal precoUnitario;

    public ItemCompra() {
    }

    public ItemCompra(int idProduto, String produtoNome, int qtdComprada, BigDecimal precoUnitario) {
        this.idProduto = idProduto;
        this.produtoNome = produtoNome;
        this.qtdComprada = qtdComprada;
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

    public int getQtdComprada() {
        return qtdComprada;
    }

    public void setQtdComprada(int qtdComprada) {
        this.qtdComprada = qtdComprada;
    }

    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    public void setPrecoUnitario(BigDecimal precoUnitario) {
        this.precoUnitario = precoUnitario;
    }
}
