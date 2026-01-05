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
import javafx.scene.control.*;
import javafx.stage.Stage;
import modelo.Categoria;
import modelo.CuentaGasto;
import modelo.Persona;

public class VentanaAgregarGastoCuenta {

    @FXML
    private Label lblTitulo;
    
    @FXML
    private Label lblInfoCuenta;
    
    @FXML
    private TextField txtCantidad;
    
    @FXML
    private ComboBox<String> comboCategorias;
    
    @FXML
    private ComboBox<String> comboPagadores;
    
    @FXML
    private TextArea txtDescripcion;
    
    @FXML
    private Button btnAgregar;
    
    @FXML
    private Button btnCancelar;
    
    private Controlador controlador;
    private ControladorAnimaciones animaciones;
    private CuentaGasto cuenta;
    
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
            Node root = lblTitulo.getScene().getRoot();
            animaciones.animarEntrada(root);
            
            // Efectos hover para botones
            animaciones.aplicarEfectoHoverBoton(btnAgregar);
            animaciones.aplicarEfectoHoverBoton(btnCancelar);
            
            // Configurar animaciones de foco para campos
            animaciones.configurarAnimacionesFoco(txtCantidad, "#FF6B6B", "#96CEB4");
            
            // Configurar hover para todos los botones en la ventana
            animaciones.configurarHoverParaTodosLosBotones(root);
            
        } catch (Exception e) {
            System.err.println("Error configurando animaciones: " + e.getMessage());
        }
    }
    
    public void setCuenta(CuentaGasto cuenta) {
        this.cuenta = cuenta;
        
        // Configurar interfaz según la cuenta
        if (cuenta != null) {
            lblTitulo.setText("AGREGAR GASTO A: " + cuenta.getNombre());
            lblInfoCuenta.setText("Cuenta: " + cuenta.getNombre() + 
                " (" + cuenta.getTipo() + ")\n" +
                "Personas: " + String.join(", ", 
                    cuenta.getPersonas().stream()
                        .map(Persona::getNombre)
                        .toArray(String[]::new)));
            
            // Cargar categorías
            cargarCategorias();
            
            // Cargar pagadores (personas de la cuenta)
            cargarPagadores();
        }
    }
    
    private void cargarCategorias() {
        ObservableList<String> categorias = FXCollections.observableArrayList();
        
        // Agregar categorías del controlador
        List<String> nombresCategorias = controlador.getCategorias().stream()
                .map(Categoria::getNombre)
                .collect(Collectors.toList());
            
        categorias.addAll(nombresCategorias);
        
        // Si no hay categorías, agregar las predefinidas
        if (categorias.isEmpty()) {
            categorias.addAll("comida", "transporte", "entretenimiento", 
                             "vivienda", "salud", "otros");
        }
        
        comboCategorias.setItems(categorias);
        if (!categorias.isEmpty()) {
            comboCategorias.setValue(categorias.get(0));
        }
    }
    
    private void cargarPagadores() {
        if (cuenta == null) return;
        
        ObservableList<String> pagadores = cuenta.getPersonas().stream()
                .map(Persona::getNombre)
                .collect(Collectors.toCollection(FXCollections::observableArrayList));
            
        comboPagadores.setItems(pagadores);
        
        comboPagadores.setItems(pagadores);
        if (!pagadores.isEmpty()) {
            comboPagadores.setValue(pagadores.get(0));
        }
    }
    
    @FXML
    private void agregarGasto() {
        try {
            // Validar campos
            if (txtCantidad.getText().isEmpty() || comboCategorias.getValue() == null || 
                comboPagadores.getValue() == null) {
                mostrarAlerta("Error", "Complete todos los campos obligatorios", Alert.AlertType.ERROR);
                animaciones.animarShake(txtCantidad);
                return;
            }
            
            // Validar cantidad
            double cantidad;
            try {
                cantidad = Double.parseDouble(txtCantidad.getText());
                if (cantidad <= 0) {
                    mostrarAlerta("Error", "La cantidad debe ser mayor a 0", Alert.AlertType.ERROR);
                    animaciones.animarShake(txtCantidad);
                    return;
                }
            } catch (NumberFormatException e) {
                mostrarAlerta("Error", "La cantidad debe ser un número válido", Alert.AlertType.ERROR);
                animaciones.animarShake(txtCantidad);
                return;
            }
            
            // Obtener valores
            String nombreCategoria = comboCategorias.getValue();
            String nombrePagador = comboPagadores.getValue();
            String descripcion = txtDescripcion.getText();
            
            // Obtener la categoría del controlador
            Categoria categoria = controlador.getCategoriaPorNombre(nombreCategoria);
            
            if (categoria == null) {
                // Si la categoría no existe, crearla
                controlador.crearCategoria(nombreCategoria, "");
                // Obtenerla nuevamente
                categoria = controlador.getCategoriaPorNombre(nombreCategoria);
            }
            
            // Agregar gasto a la cuenta
            boolean exito = controlador.agregarGastoACuenta(
                cantidad, categoria, descripcion, cuenta.getNombre(), nombrePagador);
            
            if (exito) {
                // Animación de éxito
                animaciones.animarPulsacionSutil(btnAgregar);
                
                // Mostrar alerta animada
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Éxito");
                alert.setHeaderText(null);
                alert.setContentText(
                    String.format("Gasto de %.2f€ agregado a la cuenta '%s'\nPagado por: %s", 
                        cantidad, cuenta.getNombre(), nombrePagador));
                
                animaciones.animarAlerta(alert);
                alert.showAndWait();
                
                // Cerrar ventana con animación
                animaciones.animarSalida(lblTitulo.getScene().getRoot(), () -> {
                    cerrarVentana();
                });
                
            } else {
                mostrarAlerta("Error", "No se pudo agregar el gasto a la cuenta", Alert.AlertType.ERROR);
                animaciones.animarShake(btnAgregar);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "Ocurrió un error al agregar el gasto: " + e.getMessage(), 
                Alert.AlertType.ERROR);
            animaciones.animarShake(btnAgregar);
        }
    }
    
    @FXML
    private void cancelar() {
        try {
            // Animación de salida antes de cerrar
            Node root = lblTitulo.getScene().getRoot();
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
    
    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        animaciones.animarAlerta(alert);
        alert.showAndWait();
    }
}