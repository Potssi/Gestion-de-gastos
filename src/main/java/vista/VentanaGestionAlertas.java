package vista;

import controlador.Controlador;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import modelo.Alerta;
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
    
    private Controlador controlador;
    private ObservableList<Alerta> alertasObservableList;
    
    @FXML
    private void initialize() {
        controlador = Controlador.getInstancia();
        alertasObservableList = FXCollections.observableArrayList();
        listaAlertas.setItems(alertasObservableList);
        
        // Configurar la celda personalizada
        listaAlertas.setCellFactory(param -> new AlertaListCell(controlador, this));
        
        // Configurar combos
        configurarCombos();
        
        // Cargar alertas existentes
        cargarAlertas();
    }
    
    private void configurarCombos() {
        // Configurar tipos de alerta
        comboTipoAlerta.setItems(FXCollections.observableArrayList(Tipo.values()));
        
        // Configurar categorías
        ObservableList<String> categorias = FXCollections.observableArrayList();
        categorias.add("(Ninguna)"); // Opción para alerta general
        categorias.addAll(controlador.getCategorias().keySet());
        comboCategoriaAlerta.setItems(categorias);
        comboCategoriaAlerta.setValue("(Ninguna)");
    }
    
    public void cargarAlertas() {
        alertasObservableList.setAll(controlador.getAlertas());  
        
        if (alertasObservableList.isEmpty()) {
            // Mostrar mensaje cuando no hay alertas
            listaAlertas.setPlaceholder(new Label("No hay alertas configuradas"));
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
            Categoria categoria = null;
            
            if (!"(Ninguna)".equals(categoriaNombre)) {
                categoria = controlador.getCategorias().get(categoriaNombre);
            }
            
            // Crear alerta
            controlador.crearAlerta(tipo, limite, categoria);
            
            // Mostrar éxito con alerta informativa
            mostrarAlerta("Éxito", "Alerta creada correctamente\n" + 
                "Se verificará automáticamente cuando añadas gastos.", Alert.AlertType.INFORMATION);
            
            // Limpiar campos y actualizar lista
            txtLimite.clear();
            comboTipoAlerta.setValue(null);
            comboCategoriaAlerta.setValue("(Ninguna)");
            cargarAlertas();
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "Ocurrió un error al crear la alerta", Alert.AlertType.ERROR);
        }
    }
    
    @FXML
    private void verNotificaciones() {
        try {
            // Abrir ventana de notificaciones
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/VentanaNotificaciones.fxml"));
            Parent root = loader.load();
            
            Stage stage = new Stage();
            stage.setTitle("Notificaciones");
            stage.setScene(new Scene(root, 600, 500));
            stage.show();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void cerrar() {
        Stage stage = (Stage) listaAlertas.getScene().getWindow();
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