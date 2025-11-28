package vista;

import controlador.Controlador;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class VentanaPrincipal {
    
    @FXML
    private Label lblBienvenida;
    
    private Controlador controlador;
    
    @FXML
    private void initialize() {
        controlador = Controlador.getInstancia();
        
        // Mostrar el nombre del usuario actual
        if (controlador.getUsuarioActual() != null) {
            lblBienvenida.setText("¡Bienvenido " + controlador.getUsuarioActual().getNombre() + "!");
        }
    }
    
    @FXML
    private void abrirNuevoGasto() {
    	 System.out.println("Abriendo estadísticas...");
    	/*
        try {
        	FXMLLoader loader = new FXMLLoader(getClass().getResource("/VentanaNuevoGasto.fxml"));
            Parent root = loader.load();
            
            Stage nuevoGastoStage = new Stage();
            nuevoGastoStage.setTitle("Nuevo Gasto");
            nuevoGastoStage.setScene(new Scene(root));
            nuevoGastoStage.show();
            
        } catch (Exception e) {
            e.printStackTrace();
        }*/
    }
    
    @FXML
    private void verEstadisticas() {
        // TODO: Implementar ventana de estadísticas
        System.out.println("Abriendo estadísticas...");
    }
    
    @FXML
    private void abrirConfiguracion() {
        // TODO: Implementar ventana de configuración
        System.out.println("Abriendo configuración...");
    }
}