package vista;

import controlador.Controlador;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import modelo.Categoria;
import modelo.Gasto;

public class VentanaEditarGasto {

    @FXML
    private TextField txtCantidad;
    
    @FXML
    private ComboBox<String> comboCategorias;
    
    @FXML
    private TextArea txtDescripcion;
    
    private Controlador controlador;
    private Gasto gastoAEditar;
    
    @FXML
    private void initialize() {
        controlador = Controlador.getInstancia();
        cargarCategorias();
    }
    
    public void setGastoAEditar(Gasto gasto) {
        this.gastoAEditar = gasto;
        cargarDatosGasto();
    }
    
    private void cargarDatosGasto() {
        if (gastoAEditar != null) {
            txtCantidad.setText(String.valueOf(gastoAEditar.getCantidad()));
            comboCategorias.setValue(gastoAEditar.getCategoria().getNombre());
            txtDescripcion.setText(gastoAEditar.getDescripcion());
        }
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
    private void guardarCambios() {
        try {
            // Validaciones (igual que en VentanaInsertarGasto)
            // ...
            
            // Crear nuevo gasto con los datos actualizados
            double cantidad = Double.parseDouble(txtCantidad.getText());
            String nombreCategoria = comboCategorias.getValue();
            String descripcion = txtDescripcion.getText();
            
            Categoria categoria = controlador.getCategorias().get(nombreCategoria);
            if (categoria == null) {
                categoria = new Categoria(nombreCategoria, "");
                controlador.crearCategoria(nombreCategoria, "");
            }
            
            Gasto gastoActualizado = new Gasto(cantidad, categoria, descripcion);
            
            // Actualizar el gasto en el controlador
            boolean exito = controlador.actualizarGasto(gastoAEditar, gastoActualizado);
            
            if (exito) {
                mostrarAlerta("Éxito", "Gasto actualizado correctamente", Alert.AlertType.INFORMATION);
                cerrarVentana();
            } else {
                mostrarAlerta("Error", "No se pudo actualizar el gasto", Alert.AlertType.ERROR);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "Ocurrió un error al actualizar el gasto",Alert.AlertType.ERROR);
        }
    }
    
    @FXML
    private void cancelar() {
        cerrarVentana();
    }
    
    private void cerrarVentana() {
        Stage stage = (Stage) txtCantidad.getScene().getWindow();
        stage.close();
    }
    
    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}