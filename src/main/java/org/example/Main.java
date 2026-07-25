package org.example;

import com.mongodb.client.MongoDatabase;
import org.example.config.MongoDBConfig;
import org.example.controller.ProductoController;
import org.example.dao.ProductoDAO;
import org.example.view.InventarioView;
import org.example.view.RegistroProductoView;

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

                InventarioView inventarioView = new InventarioView();
                ProductoController productoController = new ProductoController(productoDAO);
                productoController.setVistaInventario(inventarioView);

                inventarioView.escucharBotonNuevo(e -> {
                    RegistroProductoView modalRegistro = new RegistroProductoView(
                            inventarioView,
                            productoDAO,
                            productoController::cargarProductos
                    );
                    modalRegistro.setVisible(true);
                });

                inventarioView.setVisible(true);

            } catch (Exception e) {
                JOptionPane.showMessageDialog(
                        null,
                        "Error al iniciar el módulo de inventario:\n" + e.getMessage(),
                        "Error de Conexión",
                        JOptionPane.ERROR_MESSAGE
                );
                e.printStackTrace();
            }
        });
    }
}