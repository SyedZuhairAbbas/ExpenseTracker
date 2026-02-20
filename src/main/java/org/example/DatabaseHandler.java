package org.example;

import com.mongodb.client.*;
import org.bson.Document;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class DatabaseHandler {

    private MongoClient mongoClient;
    private MongoDatabase database;
    private MongoCollection<Document> collection;

    public DatabaseHandler() {
        try {
            mongoClient = MongoClients.create("mongodb://localhost:27017");
            database = mongoClient.getDatabase("expensetracker");
            collection = database.getCollection("transactions");
        } catch (Exception e) {
            System.out.println("MongoDB connection failed: " + e.getMessage());
        }
    }

    public void saveTransaction(Transactions t) {
        Document doc = new Document("amount", t.getAmount())
                .append("description", t.getDescription())
                .append("date", t.getDate())
                .append("category", t.getCategory())
                .append("isIncome", t.isIncome());
        collection.insertOne(doc);
        t.setId(doc.getObjectId("_id").toString());
        System.out.println("Transaction saved: " + doc.toJson());
    }

    public ObservableList<Transactions> loadTransactions() {
        ObservableList<Transactions> list = FXCollections.observableArrayList();
        for (Document doc : collection.find()) {
            Transactions t = new Transactions(
                    doc.getDouble("amount"),
                    doc.getString("description"),
                    doc.getString("date"),
                    doc.getString("category"),
                    doc.getBoolean("isIncome")
            );
            t.setId(doc.getObjectId("_id").toString());
            list.add(t);
        }
        return list;
    }

    public void deleteTransaction(String id){
        collection.deleteOne(new Document("_id" , new org.bson.types.ObjectId(id)));
        System.out.println("Transaction deleted: " + id);
    }

    public void close() {
        mongoClient.close();
    }
}