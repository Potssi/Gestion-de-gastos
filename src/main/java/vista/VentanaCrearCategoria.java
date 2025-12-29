package vista;

import controlador.Controlador;
import controlador.ControladorAnimaciones;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import modelo.Categoria;

public class VentanaCrearCategoria {

    @FXML
    private TextField txtNombreCategoria;
    
    @FXML
    private TextArea txtDescripcionCategoria;
    
    @FXML
    private Button btnCrear;
    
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
            configurarAnimaciones();
        });
    }
    
    private void configurarAnimaciones() {
        try {
            // Animación de entrada para toda la ventana
            Node root = txtNombreCategoria.getScene().getRoot();
            animaciones.animarEntrada(root);
            
            // Efectos hover para botones
            animaciones.aplicarEfectoHoverBoton(btnCrear);
            animaciones.aplicarEfectoHoverBoton(btnCancelar);
            
            // Configurar animaciones de foco para campos
            animaciones.configurarAnimacionesFoco(txtNombreCategoria, "#FF6B6B", "#96CEB4");
            
            // Configurar hover para todos los botones en la ventana
            animaciones.configurarHoverParaTodosLosBotones(root);
            
        } catch (Exception e) {
            System.err.println("Error configurando animaciones: " + e.getMessage());
        }
    }
    
    @FXML
    private void crearCategoria() {
        try {
            String nombre = txtNombreCategoria.getText().trim();
            String descripcion = txtDescripcionCategoria.getText().trim();
            
            // Validaciones
            if (nombre.isEmpty()) {
                mostrarAlerta("Error", "El nombre de la categoría no puede estar vacío");
                animaciones.animarShake(txtNombreCategoria);
                return;
            }
            
            if (controlador.getCategoriaPorNombre(nombre) != null) {
                mostrarAlerta("Error", "Ya existe una categoría con ese nombre");
                animaciones.animarShake(txtNombreCategoria);
                return;
            }
        
            
            // Crear la categoría
            controlador.crearCategoria(nombre, descripcion);
            
            // Animación de éxito
            animaciones.animarPulsacionSutil(btnCrear);
            
            // Mostrar mensaje de éxito con animación
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Éxito");
            alert.setHeaderText(null);
            alert.setContentText("Categoría '" + nombre + "' creada correctamente");
            
            animaciones.animarAlerta(alert);
            alert.showAndWait();
            
            // Cerrar la ventana con animación
            animaciones.animarSalida(txtNombreCategoria.getScene().getRoot(), () -> {
                cerrarVentana();
            });
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "Ocurrió un error al crear la categoría");
            animaciones.animarShake(btnCrear);
        }
    }
    
    @FXML
    private void cancelar() {
        try {
            // Animación de salida antes de cerrar
            Node root = txtNombreCategoria.getScene().getRoot();
            animaciones.animarSalida(root, () -> {
                cerrarVentana();
            });
            
        } catch (Exception e) {
            // Fallback si falla la animación
            cerrarVentana();
        }
    }
    
    private void cerrarVentana() {
        Stage stage = (Stage) txtNombreCategoria.getScene().getWindow();
        stage.close();
    }
    
    private void mostrarAlerta(String titulo, String mensaje) {
        mostrarAlerta(titulo, mensaje, Alert.AlertType.ERROR);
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