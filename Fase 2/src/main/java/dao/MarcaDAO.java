package dao;

import com.mongodb.MongoException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import model.Marca;
import org.bson.Document;
import util.CounterUtil;
import util.MongoConnectionFactory;

import java.util.ArrayList;
import java.util.List;

public class MarcaDAO {

    private MongoCollection<Document> collection() {
        return MongoConnectionFactory.getDatabase().getCollection("marcas");
    }

    private MongoCollection<Document> produtos() {
        return MongoConnectionFactory.getDatabase().getCollection("produtos");
    }

    public boolean inserir(Marca marca) {
        try {
            int id = CounterUtil.getNextId(CounterUtil.MARCAS);
            marca.setIdMarca(id);
            collection().insertOne(new Document("_id", id).append("nome", marca.getNome()));
            return true;
        } catch (MongoException e) {
            System.err.println("Erro ao inserir marca: " + e.getMessage());
            return false;
        }
    }

    public Marca buscarPorId(int id) {
        Document doc = collection().find(Filters.eq("_id", id)).first();
        return doc == null ? null : fromDocument(doc);
    }

    public List<Marca> listarTodos() {
        List<Marca> lista = new ArrayList<>();
        for (Document doc : collection().find().sort(new Document("_id", 1))) {
            lista.add(fromDocument(doc));
        }
        return lista;
    }

    public boolean atualizar(Marca marca) {
        try {
            UpdateResult result = collection().updateOne(
                    Filters.eq("_id", marca.getIdMarca()),
                    Updates.set("nome", marca.getNome())
            );
            if (result.getMatchedCount() == 0) {
                return false;
            }
            // Mantém o nome denormalizado nos produtos sincronizado com a marca
            produtos().updateMany(
                    Filters.eq("marca.id", marca.getIdMarca()),
                    Updates.set("marca.nome", marca.getNome())
            );
            return true;
        } catch (MongoException e) {
            System.err.println("Erro ao atualizar marca: " + e.getMessage());
            return false;
        }
    }

    public boolean excluir(int id) {
        try {
            long vinculados = produtos().countDocuments(Filters.eq("marca.id", id));
            if (vinculados > 0) {
                return false;
            }
            DeleteResult result = collection().deleteOne(Filters.eq("_id", id));
            return result.getDeletedCount() > 0;
        } catch (MongoException e) {
            System.err.println("Erro ao excluir marca: " + e.getMessage());
            return false;
        }
    }

    private Marca fromDocument(Document doc) {
        Marca marca = new Marca();
        marca.setIdMarca(doc.getInteger("_id"));
        marca.setNome(doc.getString("nome"));
        return marca;
    }
}
