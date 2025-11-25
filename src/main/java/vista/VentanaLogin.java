package vista;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;

public class VentanaLogin {
    
    @FXML
    private Button btnIrPrincipal;
    
    @FXML
    private void initialize() {
        // Configuración inicial si es necesaria
    }
    
    @FXML
    private void irAVentanaPrincipal() {
        try {
            // Cerrar la ventana actual
            Stage stage = (Stage) btnIrPrincipal.getScene().getWindow();
            stage.close();
            
            // Abrir VentanaPrincipal
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/VentanaPrincipal.fxml"));
            Parent root = loader.load();
            
            Stage principalStage = new Stage();
            principalStage.setTitle("Ventana Principal");
            principalStage.setScene(new Scene(root));
            principalStage.show();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}