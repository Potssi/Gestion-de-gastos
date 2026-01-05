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
import javafx.scene.control.Button;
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
    
    @FXML
    private Button btnGuardar;
    
    @FXML
    private Button btnCancelar;
    
    private Controlador controlador;
    private ControladorAnimaciones animaciones;
    private Gasto gastoAEditar;
    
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
            animaciones.aplicarEfectoHoverBoton(btnGuardar);
            animaciones.aplicarEfectoHoverBoton(btnCancelar);
            
            // Configurar animaciones de foco para campos
            animaciones.configurarAnimacionesFoco(txtCantidad, "#FF6B6B", "#96CEB4");
            
            // Configurar hover para todos los botones en la ventana
            animaciones.configurarHoverParaTodosLosBotones(root);
            
        } catch (Exception e) {
            System.err.println("Error configurando animaciones: " + e.getMessage());
        }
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
        try {
            ObservableList<String> categoriasList = FXCollections.observableArrayList();
            
            // Añadir las categorías predefinidas del controlador  
            List<String> nombresCategorias = controlador.getCategorias().stream()
                    .map(Categoria::getNombre)
                    .collect(Collectors.toList());
                
            categoriasList.addAll(nombresCategorias);
            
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
            
        } catch (Exception e) {
            System.err.println("Error cargando categorías: " + e.getMessage());
        }
    }
    
    @FXML
    private void guardarCambios() {
        try {
            // Validar campos
            if (txtCantidad.getText().isEmpty() || comboCategorias.getValue() == null) {
                mostrarAlerta("Error", "Por favor, complete todos los campos obligatorios");
                animaciones.animarShake(txtCantidad);
                return;
            }
            
            // Validar cantidad
            double cantidad;
            try {
                cantidad = Double.parseDouble(txtCantidad.getText());
                if (cantidad <= 0) {
                    mostrarAlerta("Error", "La cantidad debe ser mayor a 0");
                    animaciones.animarShake(txtCantidad);
                    return;
                }
            } catch (NumberFormatException e) {
                mostrarAlerta("Error", "La cantidad debe ser un número válido");
                animaciones.animarShake(txtCantidad);
                return;
            }
            
            // Obtener datos del formulario
            String nombreCategoria = comboCategorias.getValue();
            String descripcion = txtDescripcion.getText();
            
            // Obtener la categoría
            Categoria categoria = controlador.getCategoriaPorNombre(nombreCategoria);
            
            if (categoria == null) {
                // Si la categoría no existe, crearla
                controlador.crearCategoria(nombreCategoria, "");
                categoria = controlador.getCategoriaPorNombre(nombreCategoria);
                
                if (categoria == null) {
                    mostrarAlerta("Error", "No se pudo crear la categoría");
                    animaciones.animarShake(comboCategorias);
                    return;
                }
            }
            
            // Crear gasto actualizado CON EL ID ORIGINAL
            Gasto gastoActualizado = new Gasto(cantidad, categoria, descripcion);
            
            // Mantener la fecha original
            gastoActualizado.setFecha(gastoAEditar.getFecha());
            
            // Actualizar el gasto
            boolean exito = controlador.actualizarGasto(gastoAEditar, gastoActualizado);
            
            if (exito) {
                // Animación de éxito
                animaciones.animarPulsacionSutil(btnGuardar);
                
                // Mostrar alerta animada
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Éxito");
                alert.setHeaderText(null);
                alert.setContentText(String.format("Gasto de %.2f€ en %s actualizado correctamente", 
                    cantidad, nombreCategoria));
                
                animaciones.animarAlerta(alert);
                alert.showAndWait();
                
                // Cerrar ventana con animación
                animaciones.animarSalida(txtCantidad.getScene().getRoot(), () -> {
                    cerrarVentana();
                });
                
            } else {
                mostrarAlerta("Error", "No se pudo actualizar el gasto");
                animaciones.animarShake(btnGuardar);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "Ocurrió un error al actualizar el gasto: " + e.getMessage());
            animaciones.animarShake(btnGuardar);
        }
    }
    
    @FXML
    private void cancelar() {
        try {
            // Animación de salida antes de cerrar
            Node root = txtCantidad.getScene().getRoot();
            animaciones.animarSalida(root, () -> {
                cerrarVentana();
            });
            
        } catch (Exception e) {
            //si falla la animación
            cerrarVentana();
        }
    }
    
    private void cerrarVentana() {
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