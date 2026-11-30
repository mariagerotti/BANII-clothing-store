package dao;

import com.mongodb.MongoException;
import com.mongodb.client.ClientSession;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import model.Categoria;
import model.Marca;
import model.Produto;
import org.bson.Document;
import util.CounterUtil;
import util.MoneyUtil;
import util.MongoConnectionFactory;

import java.util.ArrayList;
import java.util.List;

public class ProdutoDAO {

    private final MarcaDAO marcaDAO = new MarcaDAO();
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();

    private MongoCollection<Document> collection() {
        return MongoConnectionFactory.getDatabase().getCollection("produtos");
    }

    private MongoCollection<Document> vendas() {
        return MongoConnectionFactory.getDatabase().getCollection("vendas");
    }

    private MongoCollection<Document> compras() {
        return MongoConnectionFactory.getDatabase().getCollection("compras");
    }

    public boolean inserir(Produto produto) {
        try {
            Marca marca = marcaDAO.buscarPorId(produto.getIdMarca());
            Categoria categoria = categoriaDAO.buscarPorId(produto.getIdCategoria());
            if (marca == null || categoria == null) {
                return false;
            }

            int id = CounterUtil.getNextId(CounterUtil.PRODUTOS);
            produto.setIdProduto(id);
            produto.setNomeMarca(marca.getNome());
            produto.setNomeCategoria(categoria.getNome());

            collection().insertOne(toDocument(produto));
            return true;
        } catch (MongoException e) {
            System.err.println("Erro ao inserir produto: " + e.getMessage());
            return false;
        }
    }

    public Produto buscarPorId(int id) {
        return buscarPorId(null, id);
    }

    public Produto buscarPorId(ClientSession session, int id) {
        Document doc;
        if (session != null) {
            doc = collection().find(session, Filters.eq("_id", id)).first();
        } else {
            doc = collection().find(Filters.eq("_id", id)).first();
        }
        return doc == null ? null : fromDocument(doc);
    }

    public List<Produto> listarTodos() {
        List<Produto> lista = new ArrayList<>();
        for (Document doc : collection().find().sort(new Document("_id", 1))) {
            lista.add(fromDocument(doc));
        }
        return lista;
    }

    public boolean atualizar(Produto produto) {
        try {
            Marca marca = marcaDAO.buscarPorId(produto.getIdMarca());
            Categoria categoria = categoriaDAO.buscarPorId(produto.getIdCategoria());
            if (marca == null || categoria == null) {
                return false;
            }
            produto.setNomeMarca(marca.getNome());
            produto.setNomeCategoria(categoria.getNome());

            UpdateResult result = collection().updateOne(
                    Filters.eq("_id", produto.getIdProduto()),
                    Updates.combine(
                            Updates.set("nome", produto.getNome()),
                            Updates.set("descricao", produto.getDescricao()),
                            Updates.set("preco", MoneyUtil.toDecimal128(produto.getPreco())),
                            Updates.set("tamanho", produto.getTamanho()),
                            Updates.set("quantidade_estoque", produto.getQuantidadeEstoque()),
                            Updates.set("cor", produto.getCor()),
                            Updates.set("marca", new Document("id", marca.getIdMarca()).append("nome", marca.getNome())),
                            Updates.set("categoria", new Document("id", categoria.getIdCategoria()).append("nome", categoria.getNome()))
                    )
            );
            return result.getMatchedCount() > 0;
        } catch (MongoException e) {
            System.err.println("Erro ao atualizar produto: " + e.getMessage());
            return false;
        }
    }

    public boolean excluir(int id) {
        try {
            long emVendas = vendas().countDocuments(Filters.eq("itens.produto_id", id));
            long emCompras = compras().countDocuments(Filters.eq("itens.produto_id", id));
            if (emVendas > 0 || emCompras > 0) {
                return false;
            }
            DeleteResult result = collection().deleteOne(Filters.eq("_id", id));
            return result.getDeletedCount() > 0;
        } catch (MongoException e) {
            System.err.println("Erro ao excluir produto: " + e.getMessage());
            return false;
        }
    }

    /**
     * Atualiza o estoque dentro de uma transação (compra/venda).
     */
    public void atualizarEstoque(ClientSession session, int idProduto, int novaQuantidade) {
        collection().updateOne(
                session,
                Filters.eq("_id", idProduto),
                Updates.set("quantidade_estoque", novaQuantidade)
        );
    }

    public List<Produto> listarPorCategoria(int idCategoria) {
        List<Produto> lista = new ArrayList<>();
        for (Document doc : collection().find(Filters.eq("categoria.id", idCategoria)).sort(new Document("nome", 1))) {
            lista.add(fromDocument(doc));
        }
        return lista;
    }

    public List<Produto> listarPorMarca(int idMarca) {
        List<Produto> lista = new ArrayList<>();
        for (Document doc : collection().find(Filters.eq("marca.id", idMarca)).sort(new Document("nome", 1))) {
            lista.add(fromDocument(doc));
        }
        return lista;
    }

    public List<Produto> listarComEstoqueAbaixoDe(int quantidade) {
        List<Produto> lista = new ArrayList<>();
        for (Document doc : collection().find(Filters.lt("quantidade_estoque", quantidade)).sort(new Document("nome", 1))) {
            lista.add(fromDocument(doc));
        }
        return lista;
    }

    private Document toDocument(Produto produto) {
        return new Document("_id", produto.getIdProduto())
                .append("nome", produto.getNome())
                .append("descricao", produto.getDescricao())
                .append("preco", MoneyUtil.toDecimal128(produto.getPreco()))
                .append("tamanho", produto.getTamanho())
                .append("quantidade_estoque", produto.getQuantidadeEstoque())
                .append("cor", produto.getCor())
                .append("marca", new Document("id", produto.getIdMarca()).append("nome", produto.getNomeMarca()))
                .append("categoria", new Document("id", produto.getIdCategoria()).append("nome", produto.getNomeCategoria()));
    }

    private Produto fromDocument(Document doc) {
        Produto produto = new Produto();
        produto.setIdProduto(doc.getInteger("_id"));
        produto.setNome(doc.getString("nome"));
        produto.setDescricao(doc.getString("descricao"));
        produto.setPreco(MoneyUtil.toBigDecimal(doc.get("preco")));
        produto.setTamanho(doc.getString("tamanho"));
        produto.setQuantidadeEstoque(doc.getInteger("quantidade_estoque"));
        produto.setCor(doc.getString("cor"));

        Document marca = doc.get("marca", Document.class);
        if (marca != null) {
            produto.setIdMarca(marca.getInteger("id"));
            produto.setNomeMarca(marca.getString("nome"));
        }

        Document categoria = doc.get("categoria", Document.class);
        if (categoria != null) {
            produto.setIdCategoria(categoria.getInteger("id"));
            produto.setNomeCategoria(categoria.getString("nome"));
        }
        return produto;
    }
}
