package vista;

import controlador.Controlador;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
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
    
    private Controlador controlador;
    private CuentaGasto cuenta;
    
    @FXML
    private void initialize() {
        controlador = Controlador.getInstancia();
        
        // Cargar categorías
        cargarCategorias();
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
            
            // Cargar pagadores (personas de la cuenta)
            cargarPagadores();
        }
    }
    
    private void cargarCategorias() {
        ObservableList<String> categorias = FXCollections.observableArrayList();
        
        for (Categoria categoria : controlador.getCategorias()) {
            categorias.add(categoria.getNombre());
        }
        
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
        
        ObservableList<String> pagadores = FXCollections.observableArrayList();
        for (Persona persona : cuenta.getPersonas()) {
            pagadores.add(persona.getNombre());
        }
        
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
                return;
            }
            
            // Validar cantidad
            double cantidad;
            try {
                cantidad = Double.parseDouble(txtCantidad.getText());
                if (cantidad <= 0) {
                    mostrarAlerta("Error", "La cantidad debe ser mayor a 0", Alert.AlertType.ERROR);
                    return;
                }
            } catch (NumberFormatException e) {
                mostrarAlerta("Error", "La cantidad debe ser un número válido", Alert.AlertType.ERROR);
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
                mostrarAlerta("Éxito", 
                    String.format("Gasto de %.2f€ agregado a la cuenta '%s'\nPagado por: %s", 
                        cantidad, cuenta.getNombre(), nombrePagador), 
                    Alert.AlertType.INFORMATION);
                cerrarVentana();
            } else {
                mostrarAlerta("Error", "No se pudo agregar el gasto a la cuenta", Alert.AlertType.ERROR);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "Ocurrió un error al agregar el gasto: " + e.getMessage(), 
                Alert.AlertType.ERROR);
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