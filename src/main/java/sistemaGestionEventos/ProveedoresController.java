package sistemaGestionEventos;

import clases.GestorSistema;
import clases.Proveedor;
import clases.Servicio;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Pantalla de proveedores y catalogo: a la izquierda los proveedores, a la
 * derecha los productos o servicios del proveedor seleccionado. Permite agregar,
 * consultar, modificar y dar de baja (o reactivar) ambos. Las reglas de negocio
 * estan en GestorSistema; este controlador solo coordina la pantalla.
 */
public class ProveedoresController {

    @FXML
    private TextField txtBuscar;
    @FXML
    private TableView<Proveedor> tablaProveedores;
    @FXML
    private TableColumn<Proveedor, String> colPrvCodigo;
    @FXML
    private TableColumn<Proveedor, String> colPrvNombre;
    @FXML
    private TableColumn<Proveedor, String> colPrvContacto;
    @FXML
    private TableColumn<Proveedor, String> colPrvEstado;
    @FXML
    private Button btnModificarProveedor;
    @FXML
    private Button btnBajaProveedor;

    @FXML
    private Label lblServiciosTitulo;
    @FXML
    private TableView<Servicio> tablaServicios;
    @FXML
    private TableColumn<Servicio, String> colSrvCodigo;
    @FXML
    private TableColumn<Servicio, String> colSrvDescripcion;
    @FXML
    private TableColumn<Servicio, String> colSrvCategoria;
    @FXML
    private TableColumn<Servicio, String> colSrvUnidad;
    @FXML
    private TableColumn<Servicio, String> colSrvCosto;
    @FXML
    private TableColumn<Servicio, String> colSrvEstado;
    @FXML
    private Button btnNuevoServicio;
    @FXML
    private Button btnModificarServicio;
    @FXML
    private Button btnBajaServicio;

    @FXML
    private Label lblResumen;

    private GestorSistema gestor;
    private final ObservableList<Proveedor> listaProveedores = FXCollections.observableArrayList();
    private final ObservableList<Servicio> listaServicios = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        gestor = App.getGestor();
        configurarTablaProveedores();
        configurarTablaServicios();

        txtBuscar.textProperty().addListener((observable, viejo, nuevo) -> cargarProveedores());
        tablaProveedores.getSelectionModel().selectedItemProperty().addListener(
                (observable, viejo, nuevo) -> proveedorSeleccionadoCambio());
        tablaServicios.getSelectionModel().selectedItemProperty().addListener(
                (observable, viejo, nuevo) -> actualizarBotones());

        cargarProveedores();
    }

    // ---------------------------------------------------------------- configuracion

    private void configurarTablaProveedores() {
        colPrvCodigo.setCellValueFactory(datos -> new SimpleStringProperty(datos.getValue().getCodigo()));
        colPrvNombre.setCellValueFactory(datos -> new SimpleStringProperty(datos.getValue().getNombre()));
        colPrvContacto.setCellValueFactory(datos -> new SimpleStringProperty(contacto(datos.getValue())));
        colPrvEstado.setCellValueFactory(datos -> new SimpleStringProperty(
                datos.getValue().isActivo() ? "Activo" : "Inactivo"));

        tablaProveedores.setItems(listaProveedores);
        tablaProveedores.setRowFactory(tabla -> new TableRow<Proveedor>() {
            @Override
            protected void updateItem(Proveedor proveedor, boolean vacio) {
                super.updateItem(proveedor, vacio);
                // Los inactivos se muestran atenuados; la columna Estado lo dice con palabras
                if (!vacio && proveedor != null && !proveedor.isActivo()) {
                    setStyle("-fx-opacity: 0.55;");
                } else {
                    setStyle("");
                }
            }
        });
    }

    private void configurarTablaServicios() {
        colSrvCodigo.setCellValueFactory(datos -> new SimpleStringProperty(datos.getValue().getCodigo()));
        colSrvDescripcion.setCellValueFactory(datos -> new SimpleStringProperty(datos.getValue().getDescripcion()));
        colSrvCategoria.setCellValueFactory(datos -> new SimpleStringProperty(
                String.valueOf(datos.getValue().getCategoria())));
        colSrvUnidad.setCellValueFactory(datos -> new SimpleStringProperty(
                String.valueOf(datos.getValue().getUnidadCobro())));
        colSrvCosto.setCellValueFactory(datos -> new SimpleStringProperty(
                formatoMonto(datos.getValue().getCostoUnitario())));
        colSrvEstado.setCellValueFactory(datos -> new SimpleStringProperty(
                datos.getValue().isActivo() ? "Activo" : "De baja"));

        colSrvCosto.setSortable(false);
        colSrvCosto.setStyle("-fx-alignment: CENTER-RIGHT;");

        tablaServicios.setItems(listaServicios);
        tablaServicios.setRowFactory(tabla -> new TableRow<Servicio>() {
            @Override
            protected void updateItem(Servicio servicio, boolean vacio) {
                super.updateItem(servicio, vacio);
                if (!vacio && servicio != null && !servicio.isActivo()) {
                    setStyle("-fx-opacity: 0.55;");
                } else {
                    setStyle("");
                }
            }
        });
    }

    // ---------------------------------------------------------------- carga de datos

    private void cargarProveedores() {
        Proveedor anterior = proveedorSeleccionado();
        List<Proveedor> encontrados = gestor.buscarProveedores(txtBuscar.getText());
        listaProveedores.setAll(encontrados);
        tablaProveedores.refresh();

        if (anterior != null && encontrados.contains(anterior)) {
            tablaProveedores.getSelectionModel().select(anterior);
        } else if (!encontrados.isEmpty()) {
            tablaProveedores.getSelectionModel().selectFirst();
        }
        proveedorSeleccionadoCambio();
        actualizarResumen();
    }

    private void proveedorSeleccionadoCambio() {
        cargarServicios();
        actualizarBotones();
    }

    private void cargarServicios() {
        Proveedor proveedor = proveedorSeleccionado();
        Servicio anterior = servicioSeleccionado();

        if (proveedor == null) {
            listaServicios.clear();
            lblServiciosTitulo.setText("Servicios del proveedor");
            tablaServicios.setPlaceholder(new Label("Seleccione un proveedor para ver sus servicios."));
            return;
        }

        listaServicios.setAll(proveedor.getServicios());
        tablaServicios.refresh();
        lblServiciosTitulo.setText("Servicios de " + proveedor.getNombre()
                + (proveedor.isActivo() ? "" : " (proveedor inactivo)"));
        tablaServicios.setPlaceholder(new Label("Este proveedor aún no tiene servicios. Use \"Nuevo servicio\"."));

        if (anterior != null && listaServicios.contains(anterior)) {
            tablaServicios.getSelectionModel().select(anterior);
        }
    }

    private void actualizarBotones() {
        Proveedor proveedor = proveedorSeleccionado();
        Servicio servicio = servicioSeleccionado();

        btnModificarProveedor.setDisable(proveedor == null);
        btnBajaProveedor.setDisable(proveedor == null);
        btnBajaProveedor.setText(proveedor != null && !proveedor.isActivo() ? "Reactivar" : "Dar de baja");

        btnNuevoServicio.setDisable(proveedor == null);
        btnModificarServicio.setDisable(servicio == null);
        btnBajaServicio.setDisable(servicio == null);
        btnBajaServicio.setText(servicio != null && !servicio.isActivo() ? "Reactivar" : "Dar de baja");
    }

    private void actualizarResumen() {
        int proveedoresActivos = 0;
        int servicios = 0;
        int serviciosActivos = 0;
        for (Proveedor p : gestor.getProveedores()) {
            if (p.isActivo()) {
                proveedoresActivos++;
            }
            for (Servicio s : p.getServicios()) {
                servicios++;
                if (s.isActivo()) {
                    serviciosActivos++;
                }
            }
        }
        lblResumen.setText("Proveedores: " + gestor.getProveedores().size()
                + " (" + proveedoresActivos + " activos)     Servicios: " + servicios
                + " (" + serviciosActivos + " activos)");
    }

    // ---------------------------------------------------------------- acciones: proveedores

    @FXML
    private void nuevoProveedor() {
        FormularioProveedorController formulario = abrirFormulario("formularioProveedor", "Nuevo proveedor",
                (FormularioProveedorController controlador) -> controlador.prepararNuevo());
        if (formulario != null && formulario.isGuardado()) {
            App.guardarDatos();
            txtBuscar.clear();
            cargarProveedores();
            tablaProveedores.getSelectionModel().select(formulario.getProveedor());
        }
    }

    @FXML
    private void modificarProveedor() {
        Proveedor proveedor = proveedorSeleccionado();
        if (proveedor == null) {
            avisarSinSeleccion("proveedor");
            return;
        }
        FormularioProveedorController formulario = abrirFormulario("formularioProveedor", "Modificar proveedor",
                (FormularioProveedorController controlador) -> controlador.prepararEdicion(proveedor));
        if (formulario != null && formulario.isGuardado()) {
            App.guardarDatos();
            cargarProveedores();
        }
    }

    @FXML
    private void cambiarEstadoProveedor() {
        Proveedor proveedor = proveedorSeleccionado();
        if (proveedor == null) {
            avisarSinSeleccion("proveedor");
            return;
        }
        try {
            if (proveedor.isActivo()) {
                boolean confirmado = confirmar("Dar de baja proveedor",
                        "¿Desea dar de baja a " + proveedor.getNombre() + "?\n\n"
                        + "Ya no aparecerá al armar eventos nuevos. Los eventos que ya lo incluyen "
                        + "conservan su información y podrá reactivarlo cuando quiera.");
                if (!confirmado) {
                    return;
                }
                gestor.darDeBajaProveedor(proveedor);
            } else {
                gestor.reactivarProveedor(proveedor);
            }
            App.guardarDatos();
            cargarProveedores();
        } catch (IllegalArgumentException ex) {
            mostrarMensaje(Alert.AlertType.WARNING, "No se pudo cambiar el estado", ex.getMessage());
        } catch (Exception ex) {
            mostrarMensaje(Alert.AlertType.ERROR, "Error", "Ocurrió un problema inesperado. Intente de nuevo.");
        }
    }

    // ---------------------------------------------------------------- acciones: servicios

    @FXML
    private void nuevoServicio() {
        Proveedor proveedor = proveedorSeleccionado();
        if (proveedor == null) {
            avisarSinSeleccion("proveedor");
            return;
        }
        FormularioServicioController formulario = abrirFormulario("formularioServicio", "Nuevo servicio",
                (FormularioServicioController controlador) -> controlador.prepararNuevo(proveedor));
        if (formulario != null && formulario.isGuardado()) {
            App.guardarDatos();
            cargarServicios();
            actualizarResumen();
            tablaServicios.getSelectionModel().select(formulario.getServicio());
        }
    }

    @FXML
    private void modificarServicio() {
        Servicio servicio = servicioSeleccionado();
        if (servicio == null) {
            avisarSinSeleccion("servicio");
            return;
        }
        FormularioServicioController formulario = abrirFormulario("formularioServicio", "Modificar servicio",
                (FormularioServicioController controlador) -> controlador.prepararEdicion(servicio));
        if (formulario != null && formulario.isGuardado()) {
            App.guardarDatos();
            cargarServicios();
            actualizarResumen();
        }
    }

    @FXML
    private void cambiarEstadoServicio() {
        Servicio servicio = servicioSeleccionado();
        if (servicio == null) {
            avisarSinSeleccion("servicio");
            return;
        }
        try {
            if (servicio.isActivo()) {
                boolean confirmado = confirmar("Dar de baja servicio",
                        "¿Desea dar de baja \"" + servicio.getDescripcion() + "\"?\n\n"
                        + "Ya no aparecerá al armar eventos nuevos. Los eventos que ya lo incluyen "
                        + "conservan su información y podrá reactivarlo cuando quiera.");
                if (!confirmado) {
                    return;
                }
                gestor.darDeBajaServicio(servicio);
            } else {
                gestor.reactivarServicio(servicio);
            }
            App.guardarDatos();
            cargarServicios();
            actualizarBotones();
            actualizarResumen();
        } catch (IllegalArgumentException ex) {
            mostrarMensaje(Alert.AlertType.WARNING, "No se pudo cambiar el estado", ex.getMessage());
        } catch (Exception ex) {
            mostrarMensaje(Alert.AlertType.ERROR, "Error", "Ocurrió un problema inesperado. Intente de nuevo.");
        }
    }

    @FXML
    private void volver() {
        try {
            App.setRoot("primary");
        } catch (IOException ex) {
            mostrarMensaje(Alert.AlertType.ERROR, "Error", "No se pudo volver a la pantalla principal.");
        }
    }

    // ---------------------------------------------------------------- utilidades

    /**
     * Abre un formulario FXML en una ventana modal y espera a que se cierre.
     * Devuelve su controlador para consultar el resultado, o null si no se pudo abrir.
     */
    private <T> T abrirFormulario(String fxml, String titulo, Consumer<T> preparar) {
        try {
            FXMLLoader cargador = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
            Parent raiz = cargador.load();
            T controlador = cargador.getController();
            preparar.accept(controlador);

            Stage ventana = new Stage();
            ventana.initOwner(tablaProveedores.getScene().getWindow());
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.setTitle(titulo);
            ventana.setScene(new Scene(raiz));
            ventana.setResizable(false);
            ventana.showAndWait();
            return controlador;
        } catch (IOException | RuntimeException ex) {
            mostrarMensaje(Alert.AlertType.ERROR, "Error", "No se pudo abrir el formulario.");
            return null;
        }
    }

    private Proveedor proveedorSeleccionado() {
        return tablaProveedores.getSelectionModel().getSelectedItem();
    }

    private Servicio servicioSeleccionado() {
        return tablaServicios.getSelectionModel().getSelectedItem();
    }

    private String contacto(Proveedor proveedor) {
        String telefono = proveedor.getTelefono() == null ? "" : proveedor.getTelefono().trim();
        String correo = proveedor.getCorreo() == null ? "" : proveedor.getCorreo().trim();
        if (!telefono.isEmpty() && !correo.isEmpty()) {
            return telefono + " / " + correo;
        }
        return telefono.isEmpty() ? correo : telefono;
    }

    private String formatoMonto(double monto) {
        return String.format(Locale.US, "L %,.2f", monto);
    }

    private void avisarSinSeleccion(String que) {
        mostrarMensaje(Alert.AlertType.INFORMATION, "Seleccione un " + que,
                "Primero seleccione un " + que + " de la tabla.");
    }

    private boolean confirmar(String titulo, String mensaje) {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle(titulo);
        confirmacion.setHeaderText(null);
        confirmacion.setContentText(mensaje);
        return confirmacion.showAndWait().filter(boton -> boton == ButtonType.OK).isPresent();
    }

    private void mostrarMensaje(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

}
