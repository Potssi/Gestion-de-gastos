package vista;

import controlador.Controlador;
import controlador.ControladorAnimaciones;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class VentanaLogin {
    
    @FXML
    private Button btnIrPrincipal;
    
    @FXML
    private Button btnCrearCuenta;
    
    @FXML
    private TextField usuario;
    
    @FXML
    private TextField paswword;
    
    @FXML
    private GridPane gridPane;
    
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
            animaciones.aplicarEfectoHoverBoton(btnIrPrincipal);
            
            // Configurar efecto hover personalizado para el botón de crear cuenta
            configurarHoverBotonTransparente(btnCrearCuenta);
            
            // Animaciones de foco para campos de texto
            animaciones.configurarAnimacionesFoco(usuario, "#FF6B6B", "#96CEB4");
            animaciones.configurarAnimacionesFoco(paswword, "#FF6B6B", "#96CEB4");
            
        } catch (Exception e) {
            System.err.println("Error agregando efectos interactivos: " + e.getMessage());
        }
    }
    
    private void configurarHoverBotonTransparente(Button boton) {
        if (boton == null) return;
        
        boton.setOnMouseEntered(e -> {
            boton.setStyle("-fx-background-color: transparent; -fx-text-fill: #FF6B6B; -fx-border-width: 0; -fx-cursor: hand; -fx-padding: 5;");
        });
        
        boton.setOnMouseExited(e -> {
            boton.setStyle("-fx-background-color: transparent; -fx-text-fill: #45B7D1; -fx-border-width: 0; -fx-cursor: hand; -fx-padding: 5;");
        });
    }
    
    @FXML
    private void irACrearUsuario() {
        try {
            // Animación de salida
            animaciones.animarSalida(gridPane, () -> {
                abrirVentanaCrearUsuario();
            });
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo abrir la ventana de creación de usuario");
        }
    }
    
    private void abrirVentanaCrearUsuario() {
        try {
            Stage stage = (Stage) btnIrPrincipal.getScene().getWindow();
            stage.close();
            
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/VentanaCrearUsuario.fxml"));
            Parent root = loader.load();
            
            Stage crearUsuarioStage = new Stage();
            crearUsuarioStage.setTitle("Crear Usuario - Gestión de Gastos");
            crearUsuarioStage.setScene(new Scene(root));
            
            // Animación de entrada para la nueva ventana
            animaciones.animarEntrada(root);
            crearUsuarioStage.show();
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo abrir la ventana de creación de usuario");
            
            // Si falla, volver a abrir el login
            abrirVentanaLogin();
        }
    }
    
    private void abrirVentanaLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/VentanaLogin.fxml"));
            Parent root = loader.load();
            
            Stage loginStage = new Stage();
            loginStage.setTitle("Login - Gestión de Gastos");
            loginStage.setScene(new Scene(root));
            loginStage.show();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void irAVentanaPrincipal() {
        try {
            String nombreUsuario = usuario.getText();
            String password = paswword.getText();
            
            if (nombreUsuario.isEmpty() || password.isEmpty()) {
                mostrarAlerta("Error", "Por favor, complete todos los campos");
                return;
            }
            
            boolean loginExitoso = controlador.logIn(nombreUsuario, password);
            
            if (loginExitoso) {
                // Animación de salida
                animaciones.animarSalida(gridPane, () -> {
                    realizarLoginExitoso();
                });
            } else {
                // Animación de error
                animaciones.animarShake(gridPane);
                mostrarAlerta("Error de login", "Usuario o contraseña incorrectos");
                paswword.clear();
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "Ocurrió un error al intentar iniciar sesión");
        }
    }
    
    private void realizarLoginExitoso() {
        try {
            Stage stage = (Stage) btnIrPrincipal.getScene().getWindow();
            stage.close();
            
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/VentanaPrincipal.fxml"));
            Parent root = loader.load();
            
            Stage principalStage = new Stage();
            principalStage.setTitle("Ventana Principal - Gestión de Gastos");
            principalStage.setScene(new Scene(root));
            
            // Animación de entrada para la nueva ventana
            animaciones.animarEntrada(root);
            principalStage.show();
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo abrir la ventana principal");
        }
    }
    
    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        animaciones.animarAlerta(alert);
        alert.showAndWait();
    }
}