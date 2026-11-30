package dao;

import com.mongodb.MongoException;
import com.mongodb.MongoWriteException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import model.Cliente;
import org.bson.Document;
import util.CounterUtil;
import util.MongoConnectionFactory;

import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {

    private MongoCollection<Document> collection() {
        return MongoConnectionFactory.getDatabase().getCollection("clientes");
    }

    private MongoCollection<Document> vendas() {
        return MongoConnectionFactory.getDatabase().getCollection("vendas");
    }

    public boolean inserir(Cliente cliente) {
        try {
            int id = CounterUtil.getNextId(CounterUtil.CLIENTES);
            cliente.setIdCliente(id);
            collection().insertOne(toDocument(cliente));
            return true;
        } catch (MongoWriteException e) {
            System.err.println("Erro ao inserir cliente: " + e.getMessage());
            return false;
        } catch (MongoException e) {
            System.err.println("Erro ao inserir cliente: " + e.getMessage());
            return false;
        }
    }

    public Cliente buscarPorId(int id) {
        Document doc = collection().find(Filters.eq("_id", id)).first();
        return doc == null ? null : fromDocument(doc);
    }

    public List<Cliente> listarTodos() {
        List<Cliente> lista = new ArrayList<>();
        for (Document doc : collection().find().sort(new Document("_id", 1))) {
            lista.add(fromDocument(doc));
        }
        return lista;
    }

    public boolean atualizar(Cliente cliente) {
        try {
            UpdateResult result = collection().updateOne(
                    Filters.eq("_id", cliente.getIdCliente()),
                    Updates.combine(
                            Updates.set("nome", cliente.getNome()),
                            Updates.set("cpf", cliente.getCpf()),
                            Updates.set("telefone", cliente.getTelefone()),
                            Updates.set("email", cliente.getEmail()),
                            Updates.set("endereco", cliente.getEndereco())
                    )
            );
            return result.getMatchedCount() > 0;
        } catch (MongoWriteException e) {
            System.err.println("Erro ao atualizar cliente: " + e.getMessage());
            return false;
        } catch (MongoException e) {
            System.err.println("Erro ao atualizar cliente: " + e.getMessage());
            return false;
        }
    }

    public boolean excluir(int id) {
        try {
            long vendasVinculadas = vendas().countDocuments(Filters.eq("cliente.id", id));
            if (vendasVinculadas > 0) {
                return false;
            }
            DeleteResult result = collection().deleteOne(Filters.eq("_id", id));
            return result.getDeletedCount() > 0;
        } catch (MongoException e) {
            System.err.println("Erro ao excluir cliente: " + e.getMessage());
            return false;
        }
    }

    private Document toDocument(Cliente cliente) {
        return new Document("_id", cliente.getIdCliente())
                .append("nome", cliente.getNome())
                .append("cpf", cliente.getCpf())
                .append("telefone", cliente.getTelefone())
                .append("email", cliente.getEmail())
                .append("endereco", cliente.getEndereco());
    }

    private Cliente fromDocument(Document doc) {
        Cliente cliente = new Cliente();
        cliente.setIdCliente(doc.getInteger("_id"));
        cliente.setNome(doc.getString("nome"));
        cliente.setCpf(doc.getString("cpf"));
        cliente.setTelefone(doc.getString("telefone"));
        cliente.setEmail(doc.getString("email"));
        cliente.setEndereco(doc.getString("endereco"));
        return cliente;
    }
}
