package sistemaGestionEventos;

import clases.EstadoEvento;
import clases.Evento;
import clases.GestorSistema;
import clases.LineaEvento;
import clases.Proveedor;
import clases.Servicio;
import clases.TipoEvento;
import clases.UnidadCobro;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

public class RegistroEventoController {

    @FXML
    private Label lblTitulo;
    @FXML
    private TextField txtCodigo;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtCliente;
    @FXML
    private TextField txtContacto;
    @FXML
    private ComboBox<TipoEvento> cbTipo;
    @FXML
    private DatePicker dpFecha;
    @FXML
    private TextField txtHora;
    @FXML
    private TextField txtHoras;
    @FXML
    private TextField txtLugar;
    @FXML
    private TextField txtInvitados;
    @FXML
    private ComboBox<EstadoEvento> cbEstado;
    @FXML
    private ComboBox<Proveedor> cbProveedor;
    @FXML
    private ComboBox<Servicio> cbServicio;
    @FXML
    private TextField txtCantidad;
    @FXML
    private TableView<LineaEvento> tablaLineas;
    @FXML
    private TableColumn<LineaEvento, String> colServicio;
    @FXML
    private TableColumn<LineaEvento, String> colProveedor;
    @FXML
    private TableColumn<LineaEvento, String> colUnidad;
    @FXML
    private TableColumn<LineaEvento, String> colCosto;
    @FXML
    private TableColumn<LineaEvento, String> colCantidad;
    @FXML
    private TableColumn<LineaEvento, String> colSubtotal;
    @FXML
    private Label lblSubtotal;
    @FXML
    private Label lblIsv;
    @FXML
    private Label lblTotal;

    private GestorSistema gestor;
    private Evento eventoOriginal;
    private List<LineaEvento> lineas = new ArrayList<>();
    private DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML
    private void initialize() {
        gestor = App.getGestor();
        eventoOriginal = App.getEventoSeleccionado();

        configurarColumnas();
        configurarFecha();
        cbTipo.getItems().addAll(TipoEvento.values());
        cbEstado.getItems().addAll(EstadoEvento.values());
        cbProveedor.getItems().addAll(gestor.obtenerProveedoresActivos());

        cbProveedor.setOnAction(evento -> cargarServicios());
        cbServicio.setOnAction(evento -> ajustarCantidad());
        txtInvitados.textProperty().addListener((observable, viejo, nuevo) -> actualizarLineas());
        txtHoras.textProperty().addListener((observable, viejo, nuevo) -> actualizarLineas());

        if (eventoOriginal == null) {
            prepararNuevoEvento();
        } else {
            cargarEvento();
        }
        actualizarLineas();
    }

    private void configurarColumnas() {
        colServicio.setCellValueFactory(datos -> new SimpleStringProperty(datos.getValue().getDescripcion()));
        colProveedor.setCellValueFactory(datos -> new SimpleStringProperty(datos.getValue().getNombreProveedor()));
        colUnidad.setCellValueFactory(datos -> new SimpleStringProperty(
                datos.getValue().getUnidadCobro().getEtiqueta()));
        colCosto.setCellValueFactory(datos -> new SimpleStringProperty(
                String.format(Locale.US, "%.2f", datos.getValue().getCostoUnitario())));
        colCantidad.setCellValueFactory(datos -> new SimpleStringProperty(
                String.valueOf(cantidadFacturada(datos.getValue()))));
        colSubtotal.setCellValueFactory(datos -> new SimpleStringProperty(formatoMonto(
                datos.getValue().calcularSubtotal(leerEntero(txtInvitados), leerEntero(txtHoras)))));

        colCosto.setSortable(false);
        colCantidad.setSortable(false);
        colSubtotal.setSortable(false);
        colCosto.setStyle("-fx-alignment: CENTER-RIGHT;");
        colCantidad.setStyle("-fx-alignment: CENTER-RIGHT;");
        colSubtotal.setStyle("-fx-alignment: CENTER-RIGHT;");
        tablaLineas.setPlaceholder(new Label("Aún no se han agregado servicios."));
    }

    private void configurarFecha() {
        dpFecha.setConverter(new StringConverter<LocalDate>() {
            @Override
            public String toString(LocalDate fecha) {
                if (fecha == null) {
                    return "";
                }
                return fecha.format(formatoFecha);
            }

            @Override
            public LocalDate fromString(String texto) {
                if (texto == null || texto.isBlank()) {
                    return null;
                }
                try {
                    return LocalDate.parse(texto.trim(), formatoFecha);
                } catch (DateTimeParseException ex) {
                    return null;
                }
            }
        });
    }

    private void prepararNuevoEvento() {
        lblTitulo.setText("Registrar evento");
        txtCodigo.setText(generarCodigo());
        cbTipo.getSelectionModel().selectFirst();
        cbEstado.setValue(EstadoEvento.COTIZADO);
        dpFecha.setValue(LocalDate.now());
        txtHora.setText("18:00");
        txtCantidad.setText("1");
        txtHoras.setText("4");

    }

    private void cargarEvento() {
        lblTitulo.setText("Modificar evento");
        txtCodigo.setText(eventoOriginal.getCodigo());
        txtNombre.setText(eventoOriginal.getNombre());
        txtCliente.setText(eventoOriginal.getNombreCliente());
        txtContacto.setText(eventoOriginal.getContactoCliente());
        cbTipo.setValue(eventoOriginal.getTipoEvento());
        dpFecha.setValue(eventoOriginal.getFechaHoraInicio().toLocalDate());
        txtHora.setText(eventoOriginal.getFechaHoraInicio().format(DateTimeFormatter.ofPattern("HH:mm")));
        txtHoras.setText(String.valueOf(eventoOriginal.getHorasDuracion()));
        txtLugar.setText(eventoOriginal.getLugar());
        txtInvitados.setText(String.valueOf(eventoOriginal.getCantidadInvitados()));
        cbEstado.setValue(eventoOriginal.getEstado());

        for (LineaEvento l : eventoOriginal.getLineas()) {
            lineas.add(new LineaEvento(l.getCodigoServicio(), l.getNombreProveedor(), l.getDescripcion(),
                    l.getUnidadCobro(), l.getCostoUnitario(), l.getCantidad()));
        }
    }

    private String generarCodigo() {
        int numero = gestor.getEventos().size() + 1;
        String codigo = "EVT-" + String.format("%03d", numero);
        while (existeCodigo(codigo)) {
            numero++;
            codigo = "EVT-" + String.format("%03d", numero);
        }
        return codigo;
    }

    private boolean existeCodigo(String codigo) {
        for (Evento e : gestor.getEventos()) {
            if (e.getCodigo().equalsIgnoreCase(codigo)) {
                return true;
            }
        }
        return false;
    }

    private void cargarServicios() {
        cbServicio.setValue(null);
        cbServicio.getItems().clear();
        Proveedor proveedor = cbProveedor.getValue();
        if (proveedor == null) {
            return;
        }
        for (Servicio s : proveedor.getServicios()) {
            if (s.isActivo()) {
                cbServicio.getItems().add(s);
            }
        }
    }

    private void ajustarCantidad() {
        Servicio servicio = cbServicio.getValue();
        if (servicio != null && !servicio.getUnidadCobro().usaCantidad()) {
            txtCantidad.setText("1");
            txtCantidad.setDisable(true);
        } else {
            txtCantidad.setDisable(false);
        }
    }

    @FXML
    private void agregarServicio() {
        Proveedor proveedor = cbProveedor.getValue();
        Servicio servicio = cbServicio.getValue();
        if (proveedor == null || servicio == null) {
            mostrarMensaje(Alert.AlertType.WARNING, "Falta información", "Seleccione un proveedor y un servicio.");
            return;
        }

        int cantidad = leerEntero(txtCantidad);
        if (cantidad < 1) {
            mostrarMensaje(Alert.AlertType.WARNING, "Cantidad inválida",
                    "La cantidad debe ser un número entero mayor que cero.");
            return;
        }

        LineaEvento existente = buscarLinea(servicio.getCodigo());
        if (existente != null) {
            if (!servicio.getUnidadCobro().usaCantidad()) {
                mostrarMensaje(Alert.AlertType.INFORMATION, "Servicio repetido",
                        "Este servicio ya está agregado al evento. Se cobra por invitado o por hora, así que no tiene cantidad que modificar.");
                return;
            }
            Alert pregunta = new Alert(Alert.AlertType.CONFIRMATION);
            pregunta.setTitle("Servicio repetido");
            pregunta.setHeaderText(null);
            pregunta.setContentText("Este servicio ya está agregado al evento. ¿Desea modificar la cantidad de la línea existente?");
            if (pregunta.showAndWait().get() == ButtonType.OK) {
                existente.setCantidad(cantidad);
                actualizarLineas();
            }
            return;
        }

        lineas.add(new LineaEvento(servicio.getCodigo(), proveedor.getNombre(), servicio.getDescripcion(),
                servicio.getUnidadCobro(), servicio.getCostoUnitario(), cantidad));
        actualizarLineas();
    }

    @FXML
    private void quitarServicio() {
        LineaEvento seleccionada = tablaLineas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarMensaje(Alert.AlertType.INFORMATION, "Seleccione un servicio",
                    "Seleccione de la tabla el servicio que desea quitar.");
            return;
        }
        lineas.remove(seleccionada);
        actualizarLineas();
    }

    private LineaEvento buscarLinea(String codigoServicio) {
        for (LineaEvento l : lineas) {
            if (l.getCodigoServicio().equalsIgnoreCase(codigoServicio)) {
                return l;
            }
        }
        return null;
    }

    private void actualizarLineas() {
        tablaLineas.setItems(FXCollections.observableArrayList(lineas));

        Evento calculo = new Evento("", "", "", "", null, null, leerEntero(txtHoras), "",
                leerEntero(txtInvitados), null);
        calculo.setLineas(lineas);
        lblSubtotal.setText(formatoMonto(calculo.calcularSubtotal()));
        lblIsv.setText(formatoMonto(calculo.calcularISV()));
        lblTotal.setText(formatoMonto(calculo.calcularTotal()));
    }

    private int cantidadFacturada(LineaEvento linea) {
        return linea.cantidadFacturada(leerEntero(txtInvitados), leerEntero(txtHoras));
    }

    @FXML
    private void guardar() {
        String nombre = txtNombre.getText().trim();
        String cliente = txtCliente.getText().trim();
        String contacto = txtContacto.getText().trim();
        String lugar = txtLugar.getText().trim();

        if (nombre.isEmpty() || cliente.isEmpty() || contacto.isEmpty() || lugar.isEmpty()) {
            mostrarMensaje(Alert.AlertType.WARNING, "Datos incompletos",
                    "Complete el nombre del evento, el cliente, el contacto y el lugar.");
            return;
        }
        if (cbTipo.getValue() == null || cbEstado.getValue() == null) {
            mostrarMensaje(Alert.AlertType.WARNING, "Datos incompletos",
                    "Seleccione el tipo y el estado del evento.");
            return;
        }

        LocalDate fecha = dpFecha.getValue();
        if (fecha == null) {
            mostrarMensaje(Alert.AlertType.WARNING, "Fecha inválida",
                    "Seleccione una fecha válida con el formato dd/MM/yyyy.");
            return;
        }

        LocalTime hora;
        try {
            hora = LocalTime.parse(txtHora.getText().trim(), DateTimeFormatter.ofPattern("H:mm"));
        } catch (DateTimeParseException ex) {
            mostrarMensaje(Alert.AlertType.WARNING, "Hora inválida",
                    "La hora debe tener el formato HH:mm, por ejemplo 18:30.");
            return;
        }

        int horas;
        try {
            horas = Integer.parseInt(txtHoras.getText().trim());
        } catch (NumberFormatException ex) {
            mostrarMensaje(Alert.AlertType.WARNING, "Duración inválida",
                    "La duración debe ser un número entero de horas.");
            return;
        }

        int invitados;
        try {
            invitados = Integer.parseInt(txtInvitados.getText().trim());
        } catch (NumberFormatException ex) {
            mostrarMensaje(Alert.AlertType.WARNING, "Invitados inválidos",
                    "La cantidad de invitados debe ser un número entero.");
            return;
        }

        Evento evento = new Evento(txtCodigo.getText(), nombre, cliente, contacto, cbTipo.getValue(),
                LocalDateTime.of(fecha, hora), horas, lugar, invitados, cbEstado.getValue());
        evento.setLineas(new ArrayList<>(lineas));

        try {
            if (eventoOriginal == null) {
                gestor.registrarEvento(evento);
            } else {
                gestor.validarEvento(evento, false);
                int posicion = gestor.getEventos().indexOf(eventoOriginal);
                if (posicion >= 0) {
                    gestor.getEventos().set(posicion, evento);
                } else {
                    gestor.getEventos().add(evento);
                }
            }
        } catch (IllegalArgumentException ex) {
            mostrarMensaje(Alert.AlertType.WARNING, "No se pudo guardar el evento", ex.getMessage());
            return;
        }

        App.guardarDatos();
        mostrarMensaje(Alert.AlertType.INFORMATION, "Evento guardado", "El evento se guardó correctamente.");
        volver();
    }

    @FXML
    private void cancelar() {
        volver();
    }

    private void volver() {
        App.setEventoSeleccionado(null);
        try {
            App.setRoot("primary");
        } catch (Exception ex) {
            mostrarMensaje(Alert.AlertType.ERROR, "Error", "No se pudo volver a la pantalla principal.");
        }
    }

    private int leerEntero(TextField campo) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException ex) {
            return 0;
        }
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
