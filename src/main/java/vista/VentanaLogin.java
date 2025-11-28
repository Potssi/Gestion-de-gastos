package vista;

import controlador.Controlador;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class VentanaLogin {
    
    @FXML
    private Button btnIrPrincipal;
    
    @FXML
    private TextField usuario;
    
    @FXML
    private TextField paswword;
    
    private Controlador controlador;
    
    @FXML
    private void initialize() {
        controlador = Controlador.getInstancia();
    }
    
    @FXML
    private void irAVentanaPrincipal() {
        try {
        	String nombreUsuario = usuario.getText();
            String password = paswword.getText();
            
            // Validar campos vacíos
            if (nombreUsuario.isEmpty() || password.isEmpty()) {
                mostrarAlerta("Error", "Por favor, complete todos los campos");
                return;
            }
            
            // Intentar login
            boolean loginExitoso = controlador.logIn(nombreUsuario, password);
            System.out.println("intento loguearme");
            
            if (loginExitoso) {
                // Cerrar la ventana actual
                Stage stage = (Stage) btnIrPrincipal.getScene().getWindow();
                stage.close();
                
                // Abrir VentanaPrincipal
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/VentanaPrincipal.fxml"));
                Parent root = loader.load();
                
                Stage principalStage = new Stage();
                principalStage.setTitle("Ventana Principal - Gestion de Gastos");
                principalStage.setScene(new Scene(root));
                principalStage.show();
            } else {
                mostrarAlerta("Error de login", "Usuario o contraseña incorrectos");
                // Limpiar campo
                paswword.clear();
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "Ocurrió un error al intentar iniciar sesión");
        }
    }
    
    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}