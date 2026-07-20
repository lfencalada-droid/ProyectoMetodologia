package org.example.config;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

public class MongoDBConfig {
    private static MongoClient mongoClient = null;
    private static MongoDatabase database = null;

    // Cadena de conexión oficial de Atlas con tu usuario y contraseña integrada
    private static final String CONNECTION_URI = "mongodb+srv://limberenca:Proyecto2026@cluster1.hl7ftgo.mongodb.net/?appName=Cluster1";
    private static final String DATABASE_NAME = "ProyectoMetodologiaDB";

    public static MongoDatabase getDatabase() {
        if (database == null) {
            try {
                mongoClient = MongoClients.create(CONNECTION_URI);
                database = mongoClient.getDatabase(DATABASE_NAME);
                System.out.println("Conexión exitosa a MongoDB Atlas (" + DATABASE_NAME + ").");
            } catch (Exception e) {
                System.err.println("Error crítico al conectar a MongoDB Atlas: " + e.getMessage());
            }
        }
        return database;
    }

    public static void closeConnection() {
        if (mongoClient != null) {
            mongoClient.close();
            System.out.println("Conexión a MongoDB cerrada.");
        }
    }
}