package dao;

import com.mongodb.MongoException;
import com.mongodb.client.ClientSession;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import model.Compra;
import model.ItemCompra;
import org.bson.Document;
import util.CounterUtil;
import util.DateUtil;
import util.MoneyUtil;
import util.MongoConnectionFactory;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class CompraDAO {

    private MongoCollection<Document> collection() {
        return MongoConnectionFactory.getDatabase().getCollection("compras");
    }

    public int inserir(ClientSession session, Compra compra) {
        int id = CounterUtil.getNextId(session, CounterUtil.COMPRAS);
        compra.setIdCompra(id);
        Document doc = toDocument(compra);
        if (session != null) {
            collection().insertOne(session, doc);
        } else {
            collection().insertOne(doc);
        }
        return id;
    }

    public Compra buscarPorId(int id) {
        Document doc = collection().find(Filters.eq("_id", id)).first();
        return doc == null ? null : fromDocument(doc);
    }

    public List<Compra> listarTodos() {
        List<Compra> lista = new ArrayList<>();
        for (Document doc : collection().find().sort(new Document("_id", 1))) {
            lista.add(fromDocument(doc));
        }
        return lista;
    }

    public List<Compra> listarPorPeriodo(LocalDate inicio, LocalDate fim) {
        Date dInicio = DateUtil.toDate(inicio);
        Date dFim = DateUtil.toDate(fim.plusDays(1));
        List<Compra> lista = new ArrayList<>();
        for (Document doc : collection()
                .find(Filters.and(
                        Filters.gte("data_compra", dInicio),
                        Filters.lt("data_compra", dFim)
                ))
                .sort(new Document("data_compra", 1).append("_id", 1))) {
            lista.add(fromDocument(doc));
        }
        return lista;
    }

    public List<Compra> listarPorFornecedor(int idFornecedor) {
        List<Compra> lista = new ArrayList<>();
        for (Document doc : collection()
                .find(Filters.eq("fornecedor.id", idFornecedor))
                .sort(new Document("data_compra", 1).append("_id", 1))) {
            lista.add(fromDocument(doc));
        }
        return lista;
    }

    public boolean atualizar(Compra compra) {
        try {
            UpdateResult result = collection().updateOne(
                    Filters.eq("_id", compra.getIdCompra()),
                    Updates.combine(
                            Updates.set("data_compra", DateUtil.toDate(compra.getDataCompra())),
                            Updates.set("fornecedor", new Document("id", compra.getIdFornecedor())
                                    .append("nome", compra.getNomeFornecedor()))
                    )
            );
            return result.getMatchedCount() > 0;
        } catch (MongoException e) {
            System.err.println("Erro ao atualizar compra: " + e.getMessage());
            return false;
        }
    }

    public boolean excluir(int id) {
        try {
            DeleteResult result = collection().deleteOne(Filters.eq("_id", id));
            return result.getDeletedCount() > 0;
        } catch (MongoException e) {
            System.err.println("Erro ao excluir compra: " + e.getMessage());
            return false;
        }
    }

    private Document toDocument(Compra compra) {
        List<Document> itensDocs = new ArrayList<>();
        for (ItemCompra item : compra.getItens()) {
            itensDocs.add(new Document("produto_id", item.getIdProduto())
                    .append("produto_nome", item.getProdutoNome())
                    .append("qtd_comprada", item.getQtdComprada())
                    .append("preco_unitario", MoneyUtil.toDecimal128(item.getPrecoUnitario())));
        }
        return new Document("_id", compra.getIdCompra())
                .append("data_compra", DateUtil.toDate(compra.getDataCompra()))
                .append("valor_total", MoneyUtil.toDecimal128(compra.getValorTotal()))
                .append("fornecedor", new Document("id", compra.getIdFornecedor())
                        .append("nome", compra.getNomeFornecedor()))
                .append("itens", itensDocs);
    }

    private Compra fromDocument(Document doc) {
        Compra compra = new Compra();
        compra.setIdCompra(doc.getInteger("_id"));
        compra.setDataCompra(DateUtil.toLocalDate(doc.getDate("data_compra")));
        compra.setValorTotal(MoneyUtil.toBigDecimal(doc.get("valor_total")));

        Document fornecedor = doc.get("fornecedor", Document.class);
        if (fornecedor != null) {
            compra.setIdFornecedor(fornecedor.getInteger("id"));
            compra.setNomeFornecedor(fornecedor.getString("nome"));
        }

        List<ItemCompra> itens = new ArrayList<>();
        List<Document> itensDocs = doc.getList("itens", Document.class);
        if (itensDocs != null) {
            for (Document itemDoc : itensDocs) {
                ItemCompra item = new ItemCompra();
                item.setIdProduto(itemDoc.getInteger("produto_id"));
                item.setProdutoNome(itemDoc.getString("produto_nome"));
                item.setQtdComprada(itemDoc.getInteger("qtd_comprada"));
                item.setPrecoUnitario(MoneyUtil.toBigDecimal(itemDoc.get("preco_unitario")));
                itens.add(item);
            }
        }
        compra.setItens(itens);
        return compra;
    }
}
