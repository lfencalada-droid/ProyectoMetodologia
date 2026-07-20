package org.example.controller;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import org.bson.Document;
import org.example.config.MongoDBConfig;
import org.example.view.ConsultaClientesView;
import org.example.view.RegistroClientesView;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

public class ClienteController {
    private RegistroClientesView vistaRegistro;
    private ConsultaClientesView vistaConsulta;
    private MongoCollection<Document> coleccionClientes;

    public ClienteController(RegistroClientesView vistaRegistro, ConsultaClientesView vistaConsulta) {
        this.vistaRegistro = vistaRegistro;
        this.vistaConsulta = vistaConsulta;

        try {
            // Conexión directa a Atlas usando la nueva configuración
            this.coleccionClientes = MongoDBConfig.getDatabase().getCollection("clientes");
            System.out.println("Colección 'clientes' obtenida correctamente.");
        } catch (Exception e) {
            System.err.println("Error al obtener la colección en el Controlador: " + e.getMessage());
        }

        this.vistaRegistro.registrarAccionGuardar(e -> procesarRegistro());

        this.vistaConsulta.escucharBusqueda(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                procesarFiltrado();
            }
        });

        this.vistaConsulta.escucharBotonRegresar(e -> {
            vistaConsulta.setVisible(false);
            vistaRegistro.setVisible(true);
        });

        // Carga inicial de datos desde Atlas al arrancar
        procesarFiltrado();
    }

    private void procesarRegistro() {
        String nombre = vistaRegistro.getNombre();
        String cedula = vistaRegistro.getCedula();
        String telefono = vistaRegistro.getTelefono();
        String direccion = vistaRegistro.getDireccion();

        if (nombre.isEmpty() || cedula.length() < 10 || telefono.isEmpty()) {
            vistaRegistro.mostrarMensajeError("Por favor, complete correctamente los datos requeridos.");
            return;
        }

        try {
            Document documentoCliente = new Document("cedula", cedula)
                    .append("nombre", nombre)
                    .append("telefono", telefono)
                    .append("direccion", direccion);

            // Inserción real en la nube
            coleccionClientes.insertOne(documentoCliente);
            System.out.println("¡Documento insertado con éxito en MongoDB Atlas!");

            vistaRegistro.mostrarMensajeExito("Cliente guardado exitosamente en MongoDB.");
            vistaRegistro.limpiarFormulario();

            vistaRegistro.setVisible(false);
            procesarFiltrado();
            vistaConsulta.setVisible(true);

        } catch (Exception e) {
            System.err.println("Error grave al insertar el cliente en Atlas: " + e.getMessage());
            vistaRegistro.mostrarMensajeError("Error de conexión al guardar: " + e.getMessage());
        }
    }

    private void procesarFiltrado() {
        String filtro = vistaConsulta.getTextoBusqueda();
        List<Object[]> filasEstablecidas = new ArrayList<>();

        try {
            var query = Filters.or(
                    Filters.regex("nombre", ".*" + filtro + ".*", "i"),
                    Filters.regex("cedula", ".*" + filtro + ".*")
            );

            for (Document doc : coleccionClientes.find(query)) {
                filasEstablecidas.add(new Object[]{
                        doc.getString("cedula"),
                        doc.getString("nombre"),
                        doc.getString("telefono"),
                        doc.getString("direccion")
                });
            }
        } catch (Exception e) {
            System.err.println("Error al consultar datos de Atlas: " + e.getMessage());
        }

        Object[][] datosMatriz = filasEstablecidas.toArray(new Object[0][0]);
        vistaConsulta.actualizarTabla(datosMatriz);
    }
}