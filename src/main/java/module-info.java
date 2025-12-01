module tu.modulo {
    requires javafx.controls;
    requires javafx.fxml;
	requires javafx.graphics;
    
    opens vista to javafx.fxml;
    exports launcher;
}