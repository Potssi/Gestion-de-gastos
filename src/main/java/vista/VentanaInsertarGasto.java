package vista;

import java.util.List;
import java.util.stream.Collectors;

import controlador.Controlador;
import controlador.ControladorAnimaciones;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import modelo.Categoria;

public class VentanaInsertarGasto {

    @FXML
    private TextField txtCantidad;
    
    @FXML
    private ComboBox<String> comboCategorias;
    
    @FXML
    private TextArea txtDescripcion;
    
    @FXML
    private javafx.scene.control.Button btnGuardar;
    
    @FXML
    private javafx.scene.control.Button btnCancelar;
    
    private Controlador controlador;
    private ControladorAnimaciones animaciones;
    
    @FXML
    private void initialize() {
        controlador = Controlador.getInstancia();
        animaciones = ControladorAnimaciones.getInstancia();
        cargarCategorias();
        
        // Configurar animaciones cuando la UI esté lista
        Platform.runLater(() -> {
            configurarAnimaciones();
        });
    }
    
    private void configurarAnimaciones() {
        try {
            // Animación de entrada para toda la ventana
            Node root = txtCantidad.getScene().getRoot();
            animaciones.animarEntrada(root);
            
            // Efectos hover para botones
            if (btnGuardar != null) {
                animaciones.aplicarEfectoHoverBoton(btnGuardar);
            }
            
            if (btnCancelar != null) {
                animaciones.aplicarEfectoHoverBoton(btnCancelar);
            }
            
            // Configurar animaciones de foco para campos
            animaciones.configurarAnimacionesFoco(txtCantidad, "#FF6B6B", "#96CEB4");
            
            // Configurar hover para todos los botones en la ventana
            animaciones.configurarHoverParaTodosLosBotones(root);
            
        } catch (Exception e) {
            System.err.println("Error configurando animaciones: " + e.getMessage());
        }
    }
    
    private void cargarCategorias() {
        try {
            ObservableList<String> categoriasList = FXCollections.observableArrayList();
            
            List<String> nombresCategorias = controlador.getCategorias().stream()
                    .map(Categoria::getNombre)
                    .collect(Collectors.toList());
                
            categoriasList.addAll(nombresCategorias);
            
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
            
            if (!categoriasList.isEmpty()) {
                comboCategorias.setValue(categoriasList.get(0));
            }
            
        } catch (Exception e) {
            System.err.println("Error cargando categorías: " + e.getMessage());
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
            
            // Obtener la categoría del controlador
            Categoria categoria = controlador.getCategoriaPorNombre(nombreCategoria);
            
            if (categoria == null) {
                // Si la categoría no existe, crearla
                controlador.crearCategoria(nombreCategoria, "");
                // Obtenerla nuevamente
                categoria = controlador.getCategoriaPorNombre(nombreCategoria);
            }
            
            // Crear el gasto
            controlador.crearGasto(cantidad, categoria, descripcion);
            
            // Mostrar mensaje de éxito con animación
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Éxito");
            alert.setHeaderText(null);
            alert.setContentText(String.format("Gasto de %.2f€ en %s guardado correctamente", 
                cantidad, nombreCategoria));
            
            animaciones.animarAlerta(alert);
            alert.showAndWait();
            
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
        animaciones.animarAlerta(alert);
        alert.showAndWait();
    }
}