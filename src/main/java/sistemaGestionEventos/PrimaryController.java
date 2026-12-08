package sistemaGestionEventos;

import clases.EstadoEvento;
import clases.Evento;
import clases.GestorArchivos;
import clases.GestorSistema;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.stage.FileChooser;

public class PrimaryController {

    @FXML
    private TableView<Evento> tablaEventos;
    @FXML
    private TableColumn<Evento, String> colNombre;
    @FXML
    private TableColumn<Evento, String> colFecha;
    @FXML
    private TableColumn<Evento, String> colTipo;
    @FXML
    private TableColumn<Evento, String> colLugar;
    @FXML
    private TableColumn<Evento, String> colInvitados;
    @FXML
    private TableColumn<Evento, String> colCosto;
    @FXML
    private ComboBox<String> cbMes;
    @FXML
    private Spinner<Integer> spAnio;
    @FXML
    private Label lblCantidadEventos;
    @FXML
    private Label lblMontoTotal;

    private GestorSistema gestor;
    private DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private String pantallaDetalle = "registroEvento";
    private String pantallaRegistroEvento = "registroEvento";
    private String pantallaProveedores = "proveedores";
    private String pantallaReporteria = "secondary";

    @FXML
    private void initialize() {
        gestor = App.getGestor();
        configurarColumnas();
        configurarFilasCanceladas();
        configurarMesYAnio();
        cargarTabla();
    }

    private void configurarColumnas() {
        colNombre.setCellValueFactory(datos -> new SimpleStringProperty(datos.getValue().getNombre()));
        colFecha.setCellValueFactory(datos -> new SimpleStringProperty(
                datos.getValue().getFechaHoraInicio().format(formatoFecha)));
        colTipo.setCellValueFactory(datos -> new SimpleStringProperty(
                String.valueOf(datos.getValue().getTipoEvento())));
        colLugar.setCellValueFactory(datos -> new SimpleStringProperty(datos.getValue().getLugar()));
        colInvitados.setCellValueFactory(datos -> new SimpleStringProperty(
                String.valueOf(datos.getValue().getCantidadInvitados())));
        colCosto.setCellValueFactory(datos -> new SimpleStringProperty(
                formatoMonto(datos.getValue().calcularTotal())));

        colInvitados.setSortable(false);
        colCosto.setSortable(false);
        colCosto.setStyle("-fx-alignment: CENTER-RIGHT;");
        tablaEventos.setPlaceholder(new Label("No hay eventos programados para este mes."));
    }

    private void configurarFilasCanceladas() {
        tablaEventos.setRowFactory(tabla -> new TableRow<Evento>() {
            @Override
            protected void updateItem(Evento evento, boolean vacio) {
                super.updateItem(evento, vacio);
                if (evento != null && evento.getEstado() == EstadoEvento.CANCELADO) {
                    setStyle("-fx-background-color: #f8d7da;");
                } else {
                    setStyle("");
                }
            }
        });
    }

    private void configurarMesYAnio() {
        LocalDate hoy = LocalDate.now();
        cbMes.getItems().addAll("Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
                "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre");
        cbMes.getSelectionModel().select(hoy.getMonthValue() - 1);
        spAnio.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(2000, 2100, hoy.getYear()));

        cbMes.setOnAction(evento -> cargarTabla());
        spAnio.valueProperty().addListener((observable, viejo, nuevo) -> cargarTabla());
    }

    private void cargarTabla() {
        int mes = cbMes.getSelectionModel().getSelectedIndex() + 1;
        int anio = spAnio.getValue();
        List<Evento> eventos = gestor.obtenerEventosPorMesAnio(mes, anio);
        tablaEventos.setItems(FXCollections.observableArrayList(eventos));
        calcularTotales(eventos);
    }

    private void calcularTotales(List<Evento> eventos) {
        int cantidad = 0;
        int cancelados = 0;
        double total = 0;

        for (Evento e : eventos) {
            if (e.getEstado() == EstadoEvento.CANCELADO) {
                cancelados++;
            } else {
                cantidad++;
                total = total + e.calcularTotal();
            }
        }

        String texto = String.valueOf(cantidad);
        if (cancelados > 0) {
            texto = texto + " (cancelados: " + cancelados + ")";
        }
        lblCantidadEventos.setText(texto);
        lblMontoTotal.setText(formatoMonto(total));
    }

    @FXML
    private void verDetalle() {
        Evento evento = tablaEventos.getSelectionModel().getSelectedItem();
        if (evento == null) {
            avisarSinSeleccion();
            return;
        }
        App.setEventoSeleccionado(evento);
        irA(pantallaDetalle);
    }

    @FXML
    private void modificar() {
        Evento evento = tablaEventos.getSelectionModel().getSelectedItem();
        if (evento == null) {
            avisarSinSeleccion();
            return;
        }
        App.setEventoSeleccionado(evento);
        irA(pantallaRegistroEvento);
    }

    @FXML
    private void eliminar() {
        Evento evento = tablaEventos.getSelectionModel().getSelectedItem();
        if (evento == null) {
            avisarSinSeleccion();
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Eliminar evento");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Desea eliminar el evento " + evento.getNombre() + "?");

        if (confirmacion.showAndWait().get() == ButtonType.OK) {
            gestor.getEventos().remove(evento);
            App.guardarDatos();
            cargarTabla();
        }
    }

    @FXML
    private void generarCotizacion() {
        Evento evento = tablaEventos.getSelectionModel().getSelectedItem();
        if (evento == null) {
            avisarSinSeleccion();
            return;
        }
        if (!evento.tieneServicios()) {
            mostrarMensaje(Alert.AlertType.WARNING, "Evento sin servicios",
                    "No se puede cotizar un evento que no tiene productos ni servicios.");
            return;
        }

        FileChooser selector = new FileChooser();
        selector.setTitle("Guardar cotización");
        selector.setInitialFileName("Cotizacion-" + evento.getCodigo() + ".txt");
        selector.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivo de texto", "*.txt"));
        File archivo = selector.showSaveDialog(tablaEventos.getScene().getWindow());
        if (archivo == null) {
            return;
        }
        if (!archivo.getName().toLowerCase().endsWith(".txt")) {
            archivo = new File(archivo.getAbsolutePath() + ".txt");
        }

        try {
            GestorArchivos.generarCotizacionTxt(evento, archivo, null);
            mostrarMensaje(Alert.AlertType.INFORMATION, "Cotización generada",
                    "La cotización se generó correctamente.");
        } catch (Exception ex) {
            mostrarMensaje(Alert.AlertType.ERROR, "Error",
                    "No se pudo guardar el archivo. Revise que la carpeta exista y tenga permisos.");
        }
    }

    @FXML
    private void agregarEvento() {
        App.setEventoSeleccionado(null);
        irA(pantallaRegistroEvento);
    }

    @FXML
    private void agregarProveedor() {
        irA(pantallaProveedores);
    }

    @FXML
    private void abrirReporteria() {
        irA(pantallaReporteria);
    }

    private void irA(String pantalla) {
        try {
            App.setRoot(pantalla);
        } catch (Exception ex) {
            mostrarMensaje(Alert.AlertType.ERROR, "Error",
                    "No se pudo abrir la pantalla " + pantalla + ".");
        }
    }

    private void avisarSinSeleccion() {
        mostrarMensaje(Alert.AlertType.INFORMATION, "Seleccione un evento",
                "Primero seleccione un evento de la tabla.");
    }

    private void mostrarMensaje(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private String formatoMonto(double monto) {
        return String.format(Locale.US, "L %,.2f", monto);
    }

}

