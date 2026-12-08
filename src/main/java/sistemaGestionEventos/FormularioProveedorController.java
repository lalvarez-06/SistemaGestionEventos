package sistemaGestionEventos;

import clases.GestorSistema;
import clases.Proveedor;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Formulario (ventana modal) para registrar o modificar un proveedor.
 * Las reglas de validacion viven en Proveedor y GestorSistema; aqui solo se
 * leen los campos y se muestra el mensaje cuando algo no es valido.
 */
public class FormularioProveedorController {

    @FXML
    private Label lblTitulo;
    @FXML
    private TextField txtCodigo;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtTelefono;
    @FXML
    private TextField txtCorreo;
    @FXML
    private Label lblError;
    @FXML
    private Button btnGuardar;

    private GestorSistema gestor;
    private Proveedor proveedor;
    private boolean guardado;

    @FXML
    private void initialize() {
        gestor = App.getGestor();
    }

    /** Prepara el formulario para registrar un proveedor nuevo. */
    public void prepararNuevo() {
        proveedor = null;
        lblTitulo.setText("Nuevo proveedor");
        txtCodigo.setText(gestor.generarCodigoProveedor());
        txtCodigo.setDisable(false);
    }

    /** Prepara el formulario para modificar un proveedor existente (el codigo no se cambia). */
    public void prepararEdicion(Proveedor existente) {
        proveedor = existente;
        lblTitulo.setText("Modificar proveedor");
        txtCodigo.setText(existente.getCodigo());
        txtCodigo.setDisable(true);
        txtNombre.setText(existente.getNombre());
        txtTelefono.setText(existente.getTelefono());
        txtCorreo.setText(existente.getCorreo());
    }

    public boolean isGuardado() {
        return guardado;
    }

    /** Proveedor que se creo o modifico (null si el usuario cancelo). */
    public Proveedor getProveedor() {
        return guardado ? proveedor : null;
    }

    @FXML
    private void guardar() {
        try {
            String nombre = txtNombre.getText();
            String telefono = txtTelefono.getText();
            String correo = txtCorreo.getText();

            if (proveedor == null) {
                Proveedor nuevo = new Proveedor(txtCodigo.getText().trim().toUpperCase(),
                        nombre == null ? "" : nombre.trim(),
                        telefono == null ? "" : telefono.trim(),
                        correo == null ? "" : correo.trim(), true);
                gestor.agregarProveedor(nuevo);
                proveedor = nuevo;
            } else {
                gestor.modificarProveedor(proveedor, nombre, telefono, correo);
            }
            guardado = true;
            cerrar();
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        } catch (Exception ex) {
            mostrarError("Ocurrió un problema inesperado al guardar el proveedor. Intente de nuevo.");
        }
    }

    @FXML
    private void cancelar() {
        cerrar();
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
