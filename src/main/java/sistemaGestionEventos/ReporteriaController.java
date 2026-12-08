package sistemaGestionEventos;

import clases.Evento;
import clases.GestorSistema;
import clases.TipoEvento;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

/**
 *
 * @author luisa
 */

public class ReporteriaController {

    @FXML private TabPane tabPaneReportes;
    @FXML private DatePicker dpFechaInicio;
    @FXML private DatePicker dpFechaFin;
    @FXML private Label lblPeriodo;
    @FXML private Label lblMensajeVacio;

    //Reporte por fecha
    @FXML private TableView<Evento> tablaEventosFecha;
    @FXML private TableColumn<Evento, String> colNombreEvento;
    @FXML private TableColumn<Evento, LocalDate> colFechaEvento;
    @FXML private TableColumn<Evento, Double> colCostoEvento;
    @FXML private Label lblCantidadEventos;
    @FXML private Label lblMontoFacturado;

    //Reporte por tipo de evento
    @FXML private TableView<GestorSistema.ResumenTipoEvento> tablaPorTipo;
    @FXML private TableColumn<GestorSistema.ResumenTipoEvento, TipoEvento> colTipoEvento;
    @FXML private TableColumn<GestorSistema.ResumenTipoEvento, Integer> colCantidadTipo;
    @FXML private TableColumn<GestorSistema.ResumenTipoEvento, Double> colMontoTipo;
    @FXML private TableColumn<GestorSistema.ResumenTipoEvento, Double> colPromedioTipo;

    private GestorSistema gestor;
    private final DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public void setGestor(GestorSistema gestor) {
        this.gestor = gestor;
    }

    @FXML
    public void initialize() {
        colNombreEvento.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colFechaEvento.setCellValueFactory(cellData ->
            new ReadOnlyObjectWrapper<>(
                cellData.getValue().getFechaHoraInicio() != null
                        ? cellData.getValue().getFechaHoraInicio().toLocalDate()
                        : null
            )
        );

        colCostoEvento.setCellValueFactory(cellData ->
            new ReadOnlyObjectWrapper<>(cellData.getValue().calcularTotal())
        );

        colTipoEvento.setCellValueFactory(new PropertyValueFactory<>("tipoEvento"));
        colCantidadTipo.setCellValueFactory(new PropertyValueFactory<>("cantidadEventos"));
        colMontoTipo.setCellValueFactory(new PropertyValueFactory<>("montoTotal"));
        colPromedioTipo.setCellValueFactory(new PropertyValueFactory<>("costoPromedio"));

        ocultarAvisoVacio();
    }

    @FXML
    private void generarReporte() {
        try {
            LocalDate inicio = dpFechaInicio.getValue();
            LocalDate fin = dpFechaFin.getValue();

            if (inicio == null || fin == null) {
                mostrarAlerta("Selecciona tanto la fecha de inicio como la fecha final.");
                return;
            }
            if (inicio.isAfter(fin)) {
                mostrarAlerta("La fecha de inicio no puede ser posterior a la fecha final.");
                return;
            }

            lblPeriodo.setText("Período consultado: " + inicio.format(formatoFecha) + " al " + fin.format(formatoFecha));

            List<Evento> eventosRango = gestor.obtenerEventosPorRango(inicio, fin);
            if (eventosRango.isEmpty()) {
                mostrarAvisoVacio("No hay eventos registrados en el período seleccionado.");
                return;
            }

            ocultarAvisoVacio();

            int pestanaActiva = tabPaneReportes.getSelectionModel().getSelectedIndex();
            if (pestanaActiva == 0) {
                tablaEventosFecha.setItems(FXCollections.observableArrayList(eventosRango));
                lblCantidadEventos.setText(String.valueOf(eventosRango.size()));
                lblMontoFacturado.setText(String.format("%.2f", gestor.calcularMontoTotalEventos(eventosRango)));
            } else {
                List<GestorSistema.ResumenTipoEvento> resumenTipos = gestor.generarReportePorTipo(inicio, fin);
                tablaPorTipo.setItems(FXCollections.observableArrayList(resumenTipos));
            }

        } catch (Exception e) {
            mostrarAlerta("Ocurrió un error al generar el reporte: " + e.getMessage());
        }
    }

    /*@FXML
    private void volver() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vista/Principal.fxml")); // ajusta la ruta de tu FXML
            Parent root = loader.load();

            PrimaryController primaryController = loader.getController();
            primaryController.setGestor(this.gestor); // pasa la misma instancia

            Stage stage = (Stage) ((Node) dpFechaInicio).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Gestión de Eventos");
            stage.show();
        } catch (IOException e) {
            mostrarAlerta("No se pudo volver a la pantalla principal: " + e.getMessage());
        }
    }*/

    private void mostrarAvisoVacio(String mensaje) {
        lblMensajeVacio.setText(mensaje);
        lblMensajeVacio.setVisible(true);
        lblMensajeVacio.setManaged(true);

        tablaEventosFecha.getItems().clear();
        tablaEventosFecha.setVisible(false);
        tablaEventosFecha.setManaged(false);

        tablaPorTipo.getItems().clear();
        tablaPorTipo.setVisible(false);
        tablaPorTipo.setManaged(false);

        lblCantidadEventos.setText("0");
        lblMontoFacturado.setText("0.00");
    }

    private void ocultarAvisoVacio() {
        lblMensajeVacio.setText("");
        lblMensajeVacio.setVisible(false);
        lblMensajeVacio.setManaged(false);

        tablaEventosFecha.setVisible(true);
        tablaEventosFecha.setManaged(true);

        tablaPorTipo.setVisible(true);
        tablaPorTipo.setManaged(true);
    }

    private void mostrarAlerta(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Aviso de Reportería");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
