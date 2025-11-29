package vista;

import controlador.Controlador;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import modelo.Categoria;

public class VentanaInsertarGasto  {

    @FXML
    private TextField txtCantidad;
    
    @FXML
    private ComboBox<String> comboCategorias;
    
    @FXML
    private TextArea txtDescripcion;
    
    private Controlador controlador;
    
    @FXML
    private void initialize() {
        controlador = Controlador.getInstancia();
        cargarCategorias();
    }
    
    private void cargarCategorias() {
        // Cargar categorías desde el controlador
        ObservableList<String> categoriasList = FXCollections.observableArrayList();
        
        // Añadir las categorías predefinidas del controlador
        for (String nombreCategoria : controlador.getCategorias().keySet()) {
            categoriasList.add(nombreCategoria);
        }
        
        // Si no hay categorías en el controlador, usar las predefinidas
        if (categoriasList.isEmpty()) {
            categoriasList.addAll(
                "comida",
                "transporte", 
                "entretenimiento",
                "vivienda",
                "salud",
                "educación",
                "ropa",
                "otros"
            );
        }
        
        comboCategorias.setItems(categoriasList);
        
        // Seleccionar la primera categoría por defecto
        if (!categoriasList.isEmpty()) {
            comboCategorias.setValue(categoriasList.get(0));
        }
    }
    
    @FXML
    private void guardarGasto() {
        try {
            // Validar campos
            if (txtCantidad.getText().isEmpty() || comboCategorias.getValue() == null) {
                mostrarAlerta("Error", "Por favor, complete todos los campos obligatorios");
                return;
            }
            
            // Validar cantidad
            double cantidad;
            try {
                cantidad = Double.parseDouble(txtCantidad.getText());
                if (cantidad <= 0) {
                    mostrarAlerta("Error", "La cantidad debe ser mayor a 0");
                    return;
                }
            } catch (NumberFormatException e) {
                mostrarAlerta("Error", "La cantidad debe ser un número válido");
                return;
            }
            
            // Obtener categoría seleccionada
            String nombreCategoria = comboCategorias.getValue();
            String descripcion = txtDescripcion.getText();
            
            // Obtener la categoría del controlador o crear una nueva
            Categoria categoria = controlador.getCategorias().get(nombreCategoria);
            if (categoria == null) {
                // Si la categoría no existe en el controlador, crear una nueva
                categoria = new Categoria(nombreCategoria, "");
                controlador.crearCategoria(nombreCategoria, "");
            }
            
            // Crear el gasto
            controlador.crearGasto(cantidad, categoria, descripcion);
            
            // Mostrar mensaje de éxito
            mostrarAlerta("Éxito", 
                String.format("Gasto de %.2f€ en %s guardado correctamente", cantidad, nombreCategoria), 
                Alert.AlertType.INFORMATION);
            
            // Limpiar campos para un nuevo gasto
            limpiarCampos();
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "Ocurrió un error al guardar el gasto");
        }
    }
    
    private void limpiarCampos() {
        txtCantidad.clear();
        txtDescripcion.clear();
        // Mantener la categoría seleccionada para facilitar múltiples gastos de la misma categoría
    }
    
    @FXML
    private void cancelar() {
        Stage stage = (Stage) txtCantidad.getScene().getWindow();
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