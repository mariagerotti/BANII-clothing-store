package dao;

import com.mongodb.MongoException;
import com.mongodb.MongoWriteException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import model.Fornecedor;
import org.bson.Document;
import util.CounterUtil;
import util.MongoConnectionFactory;

import java.util.ArrayList;
import java.util.List;

public class FornecedorDAO {

    private MongoCollection<Document> collection() {
        return MongoConnectionFactory.getDatabase().getCollection("fornecedores");
    }

    private MongoCollection<Document> compras() {
        return MongoConnectionFactory.getDatabase().getCollection("compras");
    }

    public boolean inserir(Fornecedor fornecedor) {
        try {
            int id = CounterUtil.getNextId(CounterUtil.FORNECEDORES);
            fornecedor.setIdFornecedor(id);
            collection().insertOne(toDocument(fornecedor));
            return true;
        } catch (MongoWriteException e) {
            System.err.println("Erro ao inserir fornecedor: " + e.getMessage());
            return false;
        } catch (MongoException e) {
            System.err.println("Erro ao inserir fornecedor: " + e.getMessage());
            return false;
        }
    }

    public Fornecedor buscarPorId(int id) {
        Document doc = collection().find(Filters.eq("_id", id)).first();
        return doc == null ? null : fromDocument(doc);
    }

    public List<Fornecedor> listarTodos() {
        List<Fornecedor> lista = new ArrayList<>();
        for (Document doc : collection().find().sort(new Document("_id", 1))) {
            lista.add(fromDocument(doc));
        }
        return lista;
    }

    public boolean atualizar(Fornecedor fornecedor) {
        try {
            UpdateResult result = collection().updateOne(
                    Filters.eq("_id", fornecedor.getIdFornecedor()),
                    Updates.combine(
                            Updates.set("nome", fornecedor.getNome()),
                            Updates.set("cnpj", fornecedor.getCnpj()),
                            Updates.set("telefone", fornecedor.getTelefone()),
                            Updates.set("email", fornecedor.getEmail()),
                            Updates.set("endereco", fornecedor.getEndereco())
                    )
            );
            return result.getMatchedCount() > 0;
        } catch (MongoWriteException e) {
            System.err.println("Erro ao atualizar fornecedor: " + e.getMessage());
            return false;
        } catch (MongoException e) {
            System.err.println("Erro ao atualizar fornecedor: " + e.getMessage());
            return false;
        }
    }

    public boolean excluir(int id) {
        try {
            long comprasVinculadas = compras().countDocuments(Filters.eq("fornecedor.id", id));
            if (comprasVinculadas > 0) {
                return false;
            }
            DeleteResult result = collection().deleteOne(Filters.eq("_id", id));
            return result.getDeletedCount() > 0;
        } catch (MongoException e) {
            System.err.println("Erro ao excluir fornecedor: " + e.getMessage());
            return false;
        }
    }

    private Document toDocument(Fornecedor fornecedor) {
        return new Document("_id", fornecedor.getIdFornecedor())
                .append("nome", fornecedor.getNome())
                .append("cnpj", fornecedor.getCnpj())
                .append("telefone", fornecedor.getTelefone())
                .append("email", fornecedor.getEmail())
                .append("endereco", fornecedor.getEndereco());
    }

    private Fornecedor fromDocument(Document doc) {
        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setIdFornecedor(doc.getInteger("_id"));
        fornecedor.setNome(doc.getString("nome"));
        fornecedor.setCnpj(doc.getString("cnpj"));
        fornecedor.setTelefone(doc.getString("telefone"));
        fornecedor.setEmail(doc.getString("email"));
        fornecedor.setEndereco(doc.getString("endereco"));
        return fornecedor;
    }
}
