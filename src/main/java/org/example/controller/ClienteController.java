package org.example.controller;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.example.config.MongoDBConfig;
import org.example.model.Cliente;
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
            this.coleccionClientes = MongoDBConfig.getDatabase().getCollection("clientes");
            System.out.println("Colección 'clientes' obtenida correctamente.");
        } catch (Exception e) {
            System.err.println("Error al obtener la colección en el Controlador: " + e.getMessage());
        }

        if (this.vistaRegistro != null) {
            this.vistaRegistro.registrarAccionGuardar(e -> procesarRegistro());

            this.vistaRegistro.registrarAccionVerClientes(e -> {
                vistaRegistro.setVisible(false);
                procesarFiltrado();
                vistaConsulta.setVisible(true);
            });
        }

        if (this.vistaConsulta != null) {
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

            this.vistaConsulta.escucharBotonEditar(e -> {
                Object[] datos = vistaConsulta.getDatosFilaSeleccionada();
                if (datos != null) {
                    vistaConsulta.setVisible(false);
                    vistaRegistro.cargarDatosEdicion(
                            datos[0].toString(),
                            datos[1].toString(),
                            datos[2].toString(),
                            datos[3] != null ? datos[3].toString() : ""
                    );
                    vistaRegistro.setVisible(true);
                } else {
                    vistaConsulta.mostrarMensajeAviso("Por favor, seleccione un cliente de la tabla para editar.");
                }
            });

            this.vistaConsulta.escucharBotonEliminar(e -> {
                Object[] datos = vistaConsulta.getDatosFilaSeleccionada();
                if (datos != null) {
                    String cedula = datos[0].toString();
                    String nombre = datos[1].toString();

                    boolean confirmar = vistaConsulta.mostrarConfirmacion(
                            "¿Está seguro de que desea eliminar de forma permanente al cliente " + nombre + " del registro?",
                            "Confirmar Eliminación"
                    );

                    if (confirmar) {
                        procesarEliminacionLogica(cedula);
                    }
                } else {
                    vistaConsulta.mostrarMensajeAviso("Por favor, seleccione un cliente de la tabla para eliminar.");
                }
            });

            procesarFiltrado();
        }
    }

    public List<Cliente> obtenerTodos() {
        List<Cliente> lista = new ArrayList<>();
        try {
            Bson filtroEstado = Filters.or(
                    Filters.eq("estado", "Active"),
                    Filters.exists("estado", false)
            );

            for (Document doc : coleccionClientes.find(filtroEstado)) {
                String cedula = doc.getString("cedula");
                String nombre = doc.getString("nombre");
                String telefono = doc.getString("telefono");
                String direccion = doc.getString("direccion");

                lista.add(new Cliente(nombre, cedula, telefono, direccion));
            }
        } catch (Exception e) {
            System.err.println("Error al consultar la lista completa de clientes: " + e.getMessage());
        }
        return lista;
    }

    private void procesarRegistro() {
        String nombre = vistaRegistro.getNombre();
        String cedula = vistaRegistro.getCedula();
        String telefono = vistaRegistro.getTelefono();
        String direccion = vistaRegistro.getDireccion();

        if (nombre.isEmpty() || cedula.length() < 10 || telefono.length() < 10) {
            vistaRegistro.mostrarMensajeError("Por favor, complete correctamente los datos requeridos (Cédula y teléfono de 10 dígitos).");
            return;
        }

        try {
            Document clienteExistente = coleccionClientes.find(Filters.eq("cedula", cedula)).first();

            if (clienteExistente != null) {
                Bson actualizaciones = Updates.combine(
                        Updates.set("nombre", nombre),
                        Updates.set("telefono", telefono),
                        Updates.set("direccion", direccion)
                );
                coleccionClientes.updateOne(Filters.eq("cedula", cedula), actualizaciones);
                System.out.println("¡Documento actualizado con éxito en MongoDB Atlas!");
                vistaRegistro.mostrarMensajeExito("Datos del cliente actualizados correctamente.");
            } else {
                Document documentoCliente = new Document("cedula", cedula)
                        .append("nombre", nombre)
                        .append("telefono", telefono)
                        .append("direccion", direccion)
                        .append("estado", "Active");
                coleccionClientes.insertOne(documentoCliente);
                System.out.println("¡Documento insertado con éxito en MongoDB Atlas!");
                vistaRegistro.mostrarMensajeExito("Cliente guardado exitosamente en MongoDB.");
            }

            vistaRegistro.limpiarFormulario();
            vistaRegistro.setVisible(false);
            procesarFiltrado();
            vistaConsulta.setVisible(true);

        } catch (Exception e) {
            System.err.println("Error en la operación de base de datos: " + e.getMessage());
            vistaRegistro.mostrarMensajeError("Error de conexión al procesar la solicitud: " + e.getMessage());
        }
    }

    private void procesarEliminacionLogica(String cedula) {
        try {
            Bson actualizacion = Updates.set("estado", "Inactive");
            coleccionClientes.updateOne(Filters.eq("cedula", cedula), actualizacion);

            System.out.println("¡Borrado lógico ejecutado correctamente en MongoDB Atlas!");
            vistaConsulta.mostrarMensajeExito("Cliente eliminado del registro de forma correcta.");

            procesarFiltrado();
        } catch (Exception e) {
            System.err.println("Error al intentar eliminar lógicamente: " + e.getMessage());
            vistaConsulta.mostrarMensajeError("Error al procesar la eliminación: " + e.getMessage());
        }
    }

    private void procesarFiltrado() {
        if (vistaConsulta == null) return;

        String filtro = vistaConsulta.getTextoBusqueda();
        List<Object[]> filasEstablecidas = new ArrayList<>();

        try {
            Bson filtroEstado = Filters.or(
                    Filters.eq("estado", "Active"),
                    Filters.exists("estado", false)
            );

            Bson filtroBusqueda = Filters.or(
                    Filters.regex("nombre", ".*" + filtro + ".*", "i"),
                    Filters.regex("cedula", ".*" + filtro + ".*")
            );

            Bson queryFinal = Filters.and(filtroEstado, filtroBusqueda);

            for (Document doc : coleccionClientes.find(queryFinal)) {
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