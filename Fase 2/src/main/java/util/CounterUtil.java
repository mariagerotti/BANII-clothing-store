package util;

import com.mongodb.client.ClientSession;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.ReturnDocument;
import com.mongodb.client.model.Updates;
import org.bson.Document;

/**
 * Gera IDs numéricos sequenciais de forma atômica via coleção {@code counters}.
 * Usa findOneAndUpdate com incremento, evitando duplicações em concorrência.
 */
public class CounterUtil {

    public static final String MARCAS = "marcas";
    public static final String CATEGORIAS = "categorias";
    public static final String CLIENTES = "clientes";
    public static final String FORNECEDORES = "fornecedores";
    public static final String PRODUTOS = "produtos";
    public static final String VENDAS = "vendas";
    public static final String COMPRAS = "compras";

    private CounterUtil() {
    }

    public static int getNextId(String counterName) {
        return getNextId(null, counterName);
    }

    /**
     * Gera o próximo ID. Se {@code session} for informada, participa da transação ativa.
     */
    public static int getNextId(ClientSession session, String counterName) {
        MongoCollection<Document> counters = MongoConnectionFactory.getDatabase().getCollection("counters");

        FindOneAndUpdateOptions options = new FindOneAndUpdateOptions()
                .returnDocument(ReturnDocument.AFTER)
                .upsert(true);

        Document result;
        if (session != null) {
            result = counters.findOneAndUpdate(
                    session,
                    Filters.eq("_id", counterName),
                    Updates.inc("seq", 1),
                    options
            );
        } else {
            result = counters.findOneAndUpdate(
                    Filters.eq("_id", counterName),
                    Updates.inc("seq", 1),
                    options
            );
        }

        if (result == null || result.get("seq") == null) {
            throw new IllegalStateException("Falha ao gerar ID para counter: " + counterName);
        }

        Object seq = result.get("seq");
        if (seq instanceof Number number) {
            return number.intValue();
        }
        throw new IllegalStateException("Valor de seq inválido para counter: " + counterName);
    }
}
