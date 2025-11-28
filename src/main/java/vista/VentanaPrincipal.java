package vista;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;

public class VentanaPrincipal {
    
    @FXML
    private Button btnVolverLogin;
    
    @FXML
    private void initialize() {
        // Configuración inicial si es necesaria
    	// Aquí puedes cargar datos del usuario actual si es necesario
    }
    
    @FXML
    private void volverALogin() {
        try {
            // Cerrar la ventana actual
            Stage stage = (Stage) btnVolverLogin.getScene().getWindow();
            stage.close();
            
            // Abrir VentanaLogin
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/VentanaLogin.fxml"));
            Parent root = loader.load();
            
            Stage loginStage = new Stage();
            loginStage.setTitle("Login");
            loginStage.setScene(new Scene(root));
            loginStage.show();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}