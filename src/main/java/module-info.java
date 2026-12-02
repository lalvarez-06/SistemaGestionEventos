module mavenproject1 {
    requires javafx.controls;
    requires javafx.fxml;

    opens sistemaGestionEventos to javafx.fxml;
    exports sistemaGestionEventos;
}
