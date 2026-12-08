package sistemaGestionEventos;

import clases.CategoriaServicio;
import clases.GestorSistema;
import clases.Proveedor;
import clases.Servicio;
import clases.UnidadCobro;
import java.util.Locale;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Formulario (ventana modal) para registrar o modificar un producto o servicio
 * del catalogo de un proveedor. Las reglas de validacion viven en Servicio y
 * GestorSistema; aqui solo se convierte el texto del costo a numero y se
 * muestran los mensajes.
 */
public class FormularioServicioController {

    // Valores de ejemplo para mostrar como se calcularia el monto de cada unidad de cobro
    private static final int INVITADOS_EJEMPLO = 100;
    private static final int HORAS_EJEMPLO = 5;

    @FXML
    private Label lblTitulo;
    @FXML
    private Label lblProveedor;
    @FXML
    private TextField txtCodigo;
    @FXML
    private TextField txtDescripcion;
    @FXML
    private ComboBox<CategoriaServicio> cbCategoria;
    @FXML
    private ComboBox<UnidadCobro> cbUnidad;
    @FXML
    private TextField txtCosto;
    @FXML
    private Label lblAyudaCobro;
    @FXML
    private Label lblEjemplo;
    @FXML
    private Label lblNotaEdicion;
    @FXML
    private Label lblError;
    @FXML
    private Button btnGuardar;

    private GestorSistema gestor;
    private Proveedor proveedor;
    private Servicio servicio;
    private boolean guardado;

    @FXML
    private void initialize() {
        gestor = App.getGestor();
        cbCategoria.getItems().setAll(CategoriaServicio.values());
        cbUnidad.getItems().setAll(UnidadCobro.values());
        cbUnidad.valueProperty().addListener((observable, viejo, nuevo) -> actualizarAyuda());
        txtCosto.textProperty().addListener((observable, viejo, nuevo) -> actualizarAyuda());
        actualizarAyuda();
    }

    /** Prepara el formulario para agregar un servicio al catalogo del proveedor. */
    public void prepararNuevo(Proveedor dueño) {
        proveedor = dueño;
        servicio = null;
        lblTitulo.setText("Nuevo servicio");
        lblProveedor.setText("Proveedor: " + dueño.getNombre());
        txtCodigo.setText(gestor.generarCodigoServicio());
        txtCodigo.setDisable(false);
        lblNotaEdicion.setVisible(false);
        lblNotaEdicion.setManaged(false);
    }

    /** Prepara el formulario para modificar un servicio existente (el codigo no se cambia). */
    public void prepararEdicion(Servicio existente) {
        servicio = existente;
        proveedor = gestor.buscarProveedorDeServicio(existente);
        lblTitulo.setText("Modificar servicio");
        lblProveedor.setText("Proveedor: " + (proveedor == null ? "" : proveedor.getNombre()));
        txtCodigo.setText(existente.getCodigo());
        txtCodigo.setDisable(true);
        txtDescripcion.setText(existente.getDescripcion());
        cbCategoria.setValue(existente.getCategoria());
        cbUnidad.setValue(existente.getUnidadCobro());
        txtCosto.setText(String.format(Locale.US, "%.2f", existente.getCostoUnitario()));
        lblNotaEdicion.setVisible(true);
        lblNotaEdicion.setManaged(true);
    }

    public boolean isGuardado() {
        return guardado;
    }

    /** Servicio que se creo o modifico (null si el usuario cancelo). */
    public Servicio getServicio() {
        return guardado ? servicio : null;
    }

    @FXML
    private void guardar() {
        try {
            double costo = leerCosto();
            String descripcion = txtDescripcion.getText() == null ? "" : txtDescripcion.getText().trim();
            CategoriaServicio categoria = cbCategoria.getValue();
            UnidadCobro unidad = cbUnidad.getValue();

            if (servicio == null) {
                Servicio nuevo = new Servicio(txtCodigo.getText().trim().toUpperCase(),
                        descripcion, categoria, costo, unidad, true);
                gestor.agregarServicio(proveedor, nuevo);
                servicio = nuevo;
            } else {
                gestor.modificarServicio(servicio, descripcion, categoria, costo, unidad);
            }
            guardado = true;
            cerrar();
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        } catch (Exception ex) {
            mostrarError("Ocurrió un problema inesperado al guardar el servicio. Intente de nuevo.");
        }
    }

    @FXML
    private void cancelar() {
        cerrar();
    }

    /**
     * Convierte el texto del costo a numero. Acepta un prefijo "L" o "Lps." y comas
     * como separador de miles (1,200.50). Los decimales van con punto y son maximo dos.
     */
    private double leerCosto() throws IllegalArgumentException {
        String texto = (txtCosto.getText() == null) ? "" : txtCosto.getText().trim();
        texto = texto.replaceAll("(?i)^(lps\\.?|l\\.?)\\s*", "");
        if (texto.matches("\\d{1,3}(,\\d{3})+(\\.\\d+)?")) {
            texto = texto.replace(",", "");
        }
        if (texto.isEmpty()) {
            throw new IllegalArgumentException("Escriba el costo unitario del servicio.");
        }
        if (!texto.matches("\\d+(\\.\\d{1,2})?")) {
            throw new IllegalArgumentException("El costo debe ser un número con hasta dos decimales, "
                    + "usando punto para los decimales. Ejemplo: 600 o 1250.50.");
        }
        try {
            return Double.parseDouble(texto);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("El costo no es un número válido.");
        }
    }

    private void actualizarAyuda() {
        UnidadCobro unidad = cbUnidad.getValue();
        if (unidad == null) {
            lblAyudaCobro.setText("Elija la unidad de cobro para ver cómo se calcula el monto en un evento.");
            lblEjemplo.setText("");
            return;
        }
        lblAyudaCobro.setText(unidad.getEtiqueta() + ": " + unidad.getExplicacion());
        try {
            double costo = leerCosto();
            if (costo > 0) {
                double monto = unidad.calcularMonto(costo, INVITADOS_EJEMPLO, HORAS_EJEMPLO);
                lblEjemplo.setText(String.format(Locale.US,
                        "Ejemplo con %d invitados y %d horas de evento: L %,.2f",
                        INVITADOS_EJEMPLO, HORAS_EJEMPLO, monto));
            } else {
                lblEjemplo.setText("");
            }
        } catch (IllegalArgumentException ex) {
            lblEjemplo.setText("");
        }
    }

    private void mostrarError(String mensaje) {
        lblError.setText(mensaje);
        lblError.setVisible(true);
        lblError.setManaged(true);
    }

    private void cerrar() {
        ((Stage) btnGuardar.getScene().getWindow()).close();
    }

}
