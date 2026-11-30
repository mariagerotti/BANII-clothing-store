package util;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

/**
 * Fábrica de conexão com o MongoDB (replica set local).
 */
public class MongoConnectionFactory {

    private static final String URI = "mongodb://localhost:27017/?replicaSet=rs0";
    private static final String DATABASE = "loja_roupas";

    private static MongoClient client;

    private MongoConnectionFactory() {
    }

    public static synchronized MongoClient getClient() {
        if (client == null) {
            client = MongoClients.create(URI);
        }
        return client;
    }

    public static MongoDatabase getDatabase() {
        return getClient().getDatabase(DATABASE);
    }

    public static synchronized void close() {
        if (client != null) {
            client.close();
            client = null;
        }
    }
}
