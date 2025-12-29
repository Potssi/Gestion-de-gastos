module tu.modulo {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires driverPersistencia;
    
    // Agregar dependencias de Jackson
    requires com.fasterxml.jackson.core;
    requires com.fasterxml.jackson.annotation;
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.datatype.jsr310;
    
    // Abrir los paquetes necesarios para Jackson
    opens modelo to com.fasterxml.jackson.databind;
    opens persistencia.repositorio.impl to com.fasterxml.jackson.databind;
    
    // También es buena idea abrir subpaquetes específicos si es necesario
    opens alerta to com.fasterxml.jackson.databind;
    
    // Abre el paquete de la vista para JavaFX
    opens vista to javafx.fxml;
    
    // Exporta el launcher
    exports launcher;
}