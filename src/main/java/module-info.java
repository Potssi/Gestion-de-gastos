module tu.modulo {
    requires javafx.controls;
    requires javafx.fxml;
    
    opens vista to javafx.fxml;
    exports launcher;
}