module sistemaGestionEventos {
    requires javafx.controls;
    requires javafx.fxml;

    opens sistemaGestionEventos to javafx.fxml;
    
    exports sistemaGestionEventos;
    exports clases;
}
