package dao;

import com.mongodb.MongoException;
import com.mongodb.client.ClientSession;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import model.ItemVenda;
import model.Venda;
import org.bson.Document;
import util.CounterUtil;
import util.DateUtil;
import util.MoneyUtil;
import util.MongoConnectionFactory;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class VendaDAO {

    private MongoCollection<Document> collection() {
        return MongoConnectionFactory.getDatabase().getCollection("vendas");
    }

    public int inserir(ClientSession session, Venda venda) {
        int id = CounterUtil.getNextId(session, CounterUtil.VENDAS);
        venda.setIdVenda(id);
        Document doc = toDocument(venda);
        if (session != null) {
            collection().insertOne(session, doc);
        } else {
            collection().insertOne(doc);
        }
        return id;
    }

    public Venda buscarPorId(int id) {
        Document doc = collection().find(Filters.eq("_id", id)).first();
        return doc == null ? null : fromDocument(doc);
    }

    public List<Venda> listarTodos() {
        List<Venda> lista = new ArrayList<>();
        for (Document doc : collection().find().sort(new Document("_id", 1))) {
            lista.add(fromDocument(doc));
        }
        return lista;
    }

    public List<Venda> listarPorPeriodo(LocalDate inicio, LocalDate fim) {
        Date dInicio = DateUtil.toDate(inicio);
        Date dFim = DateUtil.toDate(fim.plusDays(1)); // exclusivo no fim do dia
        List<Venda> lista = new ArrayList<>();
        for (Document doc : collection()
                .find(Filters.and(
                        Filters.gte("data_venda", dInicio),
                        Filters.lt("data_venda", dFim)
                ))
                .sort(new Document("data_venda", 1).append("_id", 1))) {
            lista.add(fromDocument(doc));
        }
        return lista;
    }

    public boolean atualizar(Venda venda) {
        try {
            UpdateResult result = collection().updateOne(
                    Filters.eq("_id", venda.getIdVenda()),
                    Updates.combine(
                            Updates.set("data_venda", DateUtil.toDate(venda.getDataVenda())),
                            Updates.set("cliente", new Document("id", venda.getIdCliente())
                                    .append("nome", venda.getNomeCliente()))
                    )
            );
            return result.getMatchedCount() > 0;
        } catch (MongoException e) {
            System.err.println("Erro ao atualizar venda: " + e.getMessage());
            return false;
        }
    }

    public boolean excluir(int id) {
        try {
            DeleteResult result = collection().deleteOne(Filters.eq("_id", id));
            return result.getDeletedCount() > 0;
        } catch (MongoException e) {
            System.err.println("Erro ao excluir venda: " + e.getMessage());
            return false;
        }
    }

    private Document toDocument(Venda venda) {
        List<Document> itensDocs = new ArrayList<>();
        for (ItemVenda item : venda.getItens()) {
            itensDocs.add(new Document("produto_id", item.getIdProduto())
                    .append("produto_nome", item.getProdutoNome())
                    .append("qtd_vendida", item.getQtdVendida())
                    .append("preco_unitario", MoneyUtil.toDecimal128(item.getPrecoUnitario())));
        }
        return new Document("_id", venda.getIdVenda())
                .append("data_venda", DateUtil.toDate(venda.getDataVenda()))
                .append("valor_total", MoneyUtil.toDecimal128(venda.getValorTotal()))
                .append("cliente", new Document("id", venda.getIdCliente()).append("nome", venda.getNomeCliente()))
                .append("itens", itensDocs);
    }

    private Venda fromDocument(Document doc) {
        Venda venda = new Venda();
        venda.setIdVenda(doc.getInteger("_id"));
        venda.setDataVenda(DateUtil.toLocalDate(doc.getDate("data_venda")));
        venda.setValorTotal(MoneyUtil.toBigDecimal(doc.get("valor_total")));

        Document cliente = doc.get("cliente", Document.class);
        if (cliente != null) {
            venda.setIdCliente(cliente.getInteger("id"));
            venda.setNomeCliente(cliente.getString("nome"));
        }

        List<ItemVenda> itens = new ArrayList<>();
        List<Document> itensDocs = doc.getList("itens", Document.class);
        if (itensDocs != null) {
            for (Document itemDoc : itensDocs) {
                ItemVenda item = new ItemVenda();
                item.setIdProduto(itemDoc.getInteger("produto_id"));
                item.setProdutoNome(itemDoc.getString("produto_nome"));
                item.setQtdVendida(itemDoc.getInteger("qtd_vendida"));
                item.setPrecoUnitario(MoneyUtil.toBigDecimal(itemDoc.get("preco_unitario")));
                itens.add(item);
            }
        }
        venda.setItens(itens);
        return venda;
    }
}
