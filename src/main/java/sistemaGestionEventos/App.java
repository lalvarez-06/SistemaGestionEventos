package sistemaGestionEventos;

import clases.Evento;
import clases.GestorArchivos;
import clases.GestorSistema;
import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class App extends Application {

    private static Scene scene;
    private static final GestorSistema gestor = new GestorSistema();
    private static Evento eventoSeleccionado;

    @Override
    public void start(Stage stage) throws IOException {
        boolean cargaCorrecta = cargarDatos();
        scene = new Scene(loadFXML("primary"), 1000, 600);
        stage.setTitle("Gestión de Eventos");
        stage.setScene(scene);
        stage.setOnCloseRequest(evento -> guardarDatos());
        stage.show();
        if (!cargaCorrecta) {
            mostrarError("Datos guardados",
                    "No se pudieron cargar los datos guardados. Se cargaron los datos de ejemplo.");
        }
    }

    private static boolean cargarDatos() {
        try {
            GestorArchivos.cargarDatos(gestor);
            return true;
        } catch (Exception ex) {
            gestor.datosPrecargados();
            return false;
        }
    }

    public static void guardarDatos() {
        try {
            GestorArchivos.guardarDatos(gestor);
        } catch (Exception ex) {
            mostrarError("Error al guardar",
                    "No se pudieron guardar los datos. Verifique que la carpeta del programa tenga permisos de escritura.");
        }
    }

    private static void mostrarError(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    public static GestorSistema getGestor() {
        return gestor;
    }

    public static Evento getEventoSeleccionado() {
        return eventoSeleccionado;
    }

    public static void setEventoSeleccionado(Evento evento) {
        eventoSeleccionado = evento;
    }

    public static void main(String[] args) {
        launch();
    }

}
