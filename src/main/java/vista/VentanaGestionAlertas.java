package vista;

import alerta.Alerta;
import controlador.Controlador;
import controlador.ControladorAnimaciones;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import modelo.Categoria;
import modelo.Tipo;

public class VentanaGestionAlertas {

    @FXML
    private ComboBox<Tipo> comboTipoAlerta;
    
    @FXML
    private TextField txtLimite;
    
    @FXML
    private ComboBox<String> comboCategoriaAlerta;
    
    @FXML
    private ListView<Alerta> listaAlertas;
    
    @FXML
    private Button btnCrearAlerta;
    
    @FXML
    private Button btnVerNotificaciones;
    
    @FXML
    private Button btnCerrar;
    
    private Controlador controlador;
    private ControladorAnimaciones animaciones;
    private ObservableList<Alerta> alertasObservableList;
    
    @FXML
    private void initialize() {
        controlador = Controlador.getInstancia();
        animaciones = ControladorAnimaciones.getInstancia();
        alertasObservableList = FXCollections.observableArrayList();
        listaAlertas.setItems(alertasObservableList);
        
        // Configurar la celda personalizada
        listaAlertas.setCellFactory(param -> new AlertaListCell(controlador, this));
        
        // Configurar combos
        configurarCombos();
        
        // Cargar alertas existentes
        cargarAlertas();
        
        // Configurar animaciones cuando la UI esté lista
        Platform.runLater(() -> {
            configurarAnimaciones();
        });
    }
    
    private void configurarAnimaciones() {
        try {
            // Animación de entrada para toda la ventana
            Node root = listaAlertas.getScene().getRoot();
            animaciones.animarEntrada(root);
            
            // Efectos hover para botones
            animaciones.aplicarEfectoHoverBoton(btnCrearAlerta);
            animaciones.aplicarEfectoHoverBoton(btnVerNotificaciones);
            animaciones.aplicarEfectoHoverBoton(btnCerrar);
            
            // Configurar animaciones de foco para campos
            animaciones.configurarAnimacionesFoco(txtLimite, "#FF6B6B", "#96CEB4");
            
            // Configurar hover para todos los botones en la ventana
            animaciones.configurarHoverParaTodosLosBotones(root);
            
        } catch (Exception e) {
            System.err.println("Error configurando animaciones: " + e.getMessage());
        }
    }
    
    private void configurarCombos() {
        // Configurar tipos de alerta
        comboTipoAlerta.setItems(FXCollections.observableArrayList(Tipo.values()));
        
        // Configurar categorías
        ObservableList<String> categorias = FXCollections.observableArrayList();
        categorias.add("(Ninguna)"); // Opción para alerta general
        for (Categoria categoria : controlador.getCategorias()) {
            categorias.add(categoria.getNombre());
        }
        comboCategoriaAlerta.setItems(categorias);
        comboCategoriaAlerta.setValue("(Ninguna)");
    }
    
    public void cargarAlertas() {
        alertasObservableList.setAll(controlador.getAlertas());  
        
        if (alertasObservableList.isEmpty()) {
            // Mostrar mensaje cuando no hay alertas
            Label placeholder = new Label("No hay alertas configuradas");
            placeholder.setStyle("-fx-text-fill: #96CEB4; -fx-font-family: 'Monospaced Regular';");
            listaAlertas.setPlaceholder(placeholder);
        }
    }
    
    @FXML
    private void crearAlerta() {
        try {
            // Validar campos
            if (comboTipoAlerta.getValue() == null || txtLimite.getText().isEmpty()) {
                mostrarAlerta("Error", "Complete todos los campos obligatorios", Alert.AlertType.ERROR);
                return;
            }
            
            // Validar límite
            double limite;
            try {
                limite = Double.parseDouble(txtLimite.getText());
                if (limite <= 0) {
                    mostrarAlerta("Error", "El límite debe ser mayor a 0", Alert.AlertType.ERROR);
                    return;
                }
            } catch (NumberFormatException e) {
                mostrarAlerta("Error", "El límite debe ser un número válido", Alert.AlertType.ERROR);
                return;
            }
            
            // Obtener valores
            Tipo tipo = comboTipoAlerta.getValue();
            String categoriaNombre = comboCategoriaAlerta.getValue();
            Categoria categoria = controlador.getCategoriaPorNombre(categoriaNombre);//aqui hay un error
            
            if (categoriaNombre != null && !"(Ninguna)".equals(categoriaNombre)) {
            	Categoria categoria1 = controlador.getCategoriaPorNombre(categoriaNombre);
                if (categoria1 == null) {
                    // Si la categoría no existe, crearla
                    controlador.crearCategoria(categoriaNombre, "");
                    // Obtenerla nuevamente
                    categoria1 = controlador.getCategoriaPorNombre(categoriaNombre);
                }
            }
                                  
          
            
            // Crear alerta
            controlador.crearAlerta(tipo, limite, categoria);
            
            // Mostrar éxito con animación
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Éxito");
            alert.setHeaderText(null);
            alert.setContentText("Alerta creada correctamente\n" + 
                "Se verificará automáticamente cuando añadas gastos.");
            
            animaciones.animarAlerta(alert);
            alert.showAndWait();
            
            // Animación de éxito en el botón
            animaciones.animarPulsacionSutil(btnCrearAlerta);
            
            // Limpiar campos y actualizar lista
            txtLimite.clear();
            comboTipoAlerta.setValue(null);
            comboCategoriaAlerta.setValue("(Ninguna)");
            cargarAlertas();
            
            
        } catch (Exception e) {
            e.printStackTrace();
            // Animación de error
            animaciones.animarShake(btnCrearAlerta);
            mostrarAlerta("Error", "Ocurrió un error al crear la alerta", Alert.AlertType.ERROR);
        }
    }
    
    @FXML
    private void verNotificaciones() {
        try {
            // Animación de clic
            animaciones.animarPulsacionSutil(btnVerNotificaciones);
            
            // Abrir ventana de notificaciones
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/VentanaNotificaciones.fxml"));
            Parent root = loader.load();
            
            Stage stage = new Stage();
            stage.setTitle("Notificaciones");
            stage.setScene(new Scene(root));
            
            // Animación de entrada para la nueva ventana
            animaciones.animarEntrada(root);
            stage.show();
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo abrir la ventana de notificaciones", Alert.AlertType.ERROR);
        }
    }
    
    @FXML
    private void cerrar() {
        try {
            // Animación de salida antes de cerrar
            Node root = listaAlertas.getScene().getRoot();
            animaciones.animarSalida(root, () -> {
                Stage stage = (Stage) listaAlertas.getScene().getWindow();
                stage.close();
            });
            
        } catch (Exception e) {
            // Fallback si falla la animación
            Stage stage = (Stage) listaAlertas.getScene().getWindow();
            stage.close();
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