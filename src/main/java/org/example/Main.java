package org.example;

import com.mongodb.client.MongoDatabase;
import org.example.config.MongoDBConfig;
import org.example.controller.VentaController;
import org.example.dao.ProductoDAO;
import org.example.dao.VentaDAO;
import org.example.view.VentaView;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            try {
                MongoDatabase database = MongoDBConfig.getDatabase();

                ProductoDAO productoDAO = new ProductoDAO(database);
                VentaDAO ventaDAO = new VentaDAO(database);

                VentaView ventaView = new VentaView();
                VentaController ventaController = new VentaController(ventaDAO, productoDAO);

                ventaController.setVistaVenta(ventaView);
                ventaView.setVisible(true);

            } catch (Exception e) {
                JOptionPane.showMessageDialog(
                        null,
                        "Error al iniciar el punto de venta:\n" + e.getMessage(),
                        "Error de Conexión",
                        JOptionPane.ERROR_MESSAGE
                );
                e.printStackTrace();
            }
        });
    }
}