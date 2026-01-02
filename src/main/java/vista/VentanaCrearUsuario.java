package vista;

import controlador.Controlador;
import controlador.ControladorAnimaciones;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class VentanaCrearUsuario {

    @FXML
    private GridPane gridPane;
    
    @FXML
    private TextField txtUsuario;
    
    @FXML
    private PasswordField txtPassword;
    
    @FXML
    private PasswordField txtConfirmarPassword;
    
    @FXML
    private Button btnCrearUsuario;
    
    @FXML
    private Button btnCancelar;
    
    private Controlador controlador;
    private ControladorAnimaciones animaciones;
    
    @FXML
    private void initialize() {
        controlador = Controlador.getInstancia();
        animaciones = ControladorAnimaciones.getInstancia();
        
        // Configurar animaciones cuando la UI esté lista
        Platform.runLater(() -> {
            configurarAnimacionesEntrada();
            agregarEfectosInteractivos();
        });
    }
    
    private void configurarAnimacionesEntrada() {
        try {
            // Animación de entrada para todo el gridPane
            animaciones.animarEntrada(gridPane);
            
            // Animación secuencial para los elementos
            if (gridPane != null && !gridPane.getChildren().isEmpty()) {
                for (int i = 1; i < gridPane.getChildren().size(); i++) {
                    Node node = gridPane.getChildren().get(i);
                    if (node != null) {
                        animaciones.animarEntradaConSlide(node, i * 100);
                    }
                }
            }
            
        } catch (Exception e) {
            System.err.println("Error configurando animaciones de entrada: " + e.getMessage());
        }
    }
    
    private void agregarEfectosInteractivos() {
        try {
            // Efecto hover para los botones
            animaciones.aplicarEfectoHoverBoton(btnCrearUsuario);
            animaciones.aplicarEfectoHoverBoton(btnCancelar);
            
            // Animaciones de foco para campos de texto
            animaciones.configurarAnimacionesFoco(txtUsuario, "#FF6B6B", "#96CEB4");
            animaciones.configurarAnimacionesFoco(txtPassword, "#FF6B6B", "#96CEB4");
            animaciones.configurarAnimacionesFoco(txtConfirmarPassword, "#FF6B6B", "#96CEB4");
            
        } catch (Exception e) {
            System.err.println("Error agregando efectos interactivos: " + e.getMessage());
        }
    }
    
    @FXML
    private void crearUsuario() {
        try {
            String nombreUsuario = txtUsuario.getText().trim();
            String password = txtPassword.getText();
            String confirmarPassword = txtConfirmarPassword.getText();
            
            // Validar campos
            if (nombreUsuario.isEmpty() || password.isEmpty() || confirmarPassword.isEmpty()) {
                mostrarAlerta("Error", "Por favor, complete todos los campos", Alert.AlertType.ERROR);
                animaciones.animarShake(gridPane);
                return;
            }
            
            // Validar que las contraseñas coincidan
            if (!password.equals(confirmarPassword)) {
                mostrarAlerta("Error", "Las contraseñas no coinciden", Alert.AlertType.ERROR);
                animaciones.animarShake(txtConfirmarPassword);
                txtPassword.clear();
                txtConfirmarPassword.clear();
                return;
            }
            
            // Validar longitud mínima de contraseña
            if (password.length() < 4) {
                mostrarAlerta("Error", "La contraseña debe tener al menos 4 caracteres", Alert.AlertType.ERROR);
                animaciones.animarShake(txtPassword);
                return;
            }
            
            // Crear el usuario llamando al controlador
            boolean usuarioCreado = controlador.crearUsuario(nombreUsuario, password);
            
            if (usuarioCreado) {
                // Animación de éxito
                animaciones.animarPulsacionSutil(btnCrearUsuario);
                
                // Mostrar mensaje de éxito
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Éxito");
                alert.setHeaderText(null);
                alert.setContentText("Usuario creado correctamente\nAhora puedes iniciar sesión");
                
                animaciones.animarAlerta(alert);
                alert.showAndWait();
                
                // Cerrar esta ventana y abrir el login
                    volverALogin();
               
                
            } else {
                // Animación de error
                animaciones.animarShake(gridPane);
                mostrarAlerta("Error", "No se pudo crear el usuario\nEl nombre de usuario ya existe", Alert.AlertType.ERROR);
                txtUsuario.clear();
                txtPassword.clear();
                txtConfirmarPassword.clear();
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "Ocurrió un error al crear el usuario: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }
    
    @FXML
    private void cancelar() {
        try {
            // Animación de salida
            animaciones.animarSalida(gridPane, () -> {
                volverALogin();
            });
            
        } catch (Exception e) {
            e.printStackTrace();
            volverALogin();
        }
    }
    
    private void volverALogin() {
        try {
            Stage stage = (Stage) btnCancelar.getScene().getWindow();
            stage.close();
            
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/VentanaLogin.fxml"));
            Parent root = loader.load();
            
            Stage loginStage = new Stage();
            loginStage.setTitle("Login - Gestión de Gastos");
            loginStage.setScene(new Scene(root));
            
            // Animación de entrada para la ventana de login
            animaciones.animarEntrada(root);
            loginStage.show();
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo volver a la ventana de login", Alert.AlertType.ERROR);
        }
    }      
    
    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        animaciones.animarAlerta(alert);
        alert.showAndWait();
    }
}