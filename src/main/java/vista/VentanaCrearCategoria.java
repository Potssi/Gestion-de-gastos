package vista;

import controlador.Controlador;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class VentanaCrearCategoria {

    @FXML
    private TextField txtNombreCategoria;
    
    @FXML
    private TextArea txtDescripcionCategoria;
    
    private Controlador controlador;
    
    @FXML
    private void initialize() {
        controlador = Controlador.getInstancia();
    }
    
    @FXML
    private void crearCategoria() {
        try {
            String nombre = txtNombreCategoria.getText().trim();
            String descripcion = txtDescripcionCategoria.getText().trim();
            
            // Validaciones
            if (nombre.isEmpty()) {
                mostrarAlerta("Error", "El nombre de la categoría no puede estar vacío");
                return;
            }
            
            if (controlador.getCategorias().containsKey(nombre)) {
                mostrarAlerta("Error", "Ya existe una categoría con ese nombre");
                return;
            }
            
            // Crear la categoría
            controlador.crearCategoria(nombre, descripcion);
            
            // Mostrar mensaje de éxito
            mostrarAlerta("Éxito", "Categoría '" + nombre + "' creada correctamente", Alert.AlertType.INFORMATION);
            
            // Cerrar la ventana
            cerrarVentana();
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "Ocurrió un error al crear la categoría");
        }
    }
    
    @FXML
    private void cancelar() {
        cerrarVentana();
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
        alert.showAndWait();
    }
}