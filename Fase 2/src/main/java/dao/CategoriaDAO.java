package dao;

import com.mongodb.MongoException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import model.Categoria;
import org.bson.Document;
import util.CounterUtil;
import util.MongoConnectionFactory;

import java.util.ArrayList;
import java.util.List;

public class CategoriaDAO {

    private MongoCollection<Document> collection() {
        return MongoConnectionFactory.getDatabase().getCollection("categorias");
    }

    private MongoCollection<Document> produtos() {
        return MongoConnectionFactory.getDatabase().getCollection("produtos");
    }

    public boolean inserir(Categoria categoria) {
        try {
            int id = CounterUtil.getNextId(CounterUtil.CATEGORIAS);
            categoria.setIdCategoria(id);
            collection().insertOne(new Document("_id", id)
                    .append("nome", categoria.getNome())
                    .append("descricao", categoria.getDescricao()));
            return true;
        } catch (MongoException e) {
            System.err.println("Erro ao inserir categoria: " + e.getMessage());
            return false;
        }
    }

    public Categoria buscarPorId(int id) {
        Document doc = collection().find(Filters.eq("_id", id)).first();
        return doc == null ? null : fromDocument(doc);
    }

    public List<Categoria> listarTodos() {
        List<Categoria> lista = new ArrayList<>();
        for (Document doc : collection().find().sort(new Document("_id", 1))) {
            lista.add(fromDocument(doc));
        }
        return lista;
    }

    public boolean atualizar(Categoria categoria) {
        try {
            UpdateResult result = collection().updateOne(
                    Filters.eq("_id", categoria.getIdCategoria()),
                    Updates.combine(
                            Updates.set("nome", categoria.getNome()),
                            Updates.set("descricao", categoria.getDescricao())
                    )
            );
            if (result.getMatchedCount() == 0) {
                return false;
            }
            produtos().updateMany(
                    Filters.eq("categoria.id", categoria.getIdCategoria()),
                    Updates.set("categoria.nome", categoria.getNome())
            );
            return true;
        } catch (MongoException e) {
            System.err.println("Erro ao atualizar categoria: " + e.getMessage());
            return false;
        }
    }

    public boolean excluir(int id) {
        try {
            long vinculados = produtos().countDocuments(Filters.eq("categoria.id", id));
            if (vinculados > 0) {
                return false;
            }
            DeleteResult result = collection().deleteOne(Filters.eq("_id", id));
            return result.getDeletedCount() > 0;
        } catch (MongoException e) {
            System.err.println("Erro ao excluir categoria: " + e.getMessage());
            return false;
        }
    }

    private Categoria fromDocument(Document doc) {
        Categoria categoria = new Categoria();
        categoria.setIdCategoria(doc.getInteger("_id"));
        categoria.setNome(doc.getString("nome"));
        categoria.setDescricao(doc.getString("descricao"));
        return categoria;
    }
}
