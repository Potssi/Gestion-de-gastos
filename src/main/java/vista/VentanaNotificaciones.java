package vista;

import controlador.Controlador;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.stage.Stage;
import modelo.Notificacion;

public class VentanaNotificaciones {

    @FXML
    private ListView<Notificacion> listaNotificaciones;
    
    @FXML
    private Label lblContador;
    
    @FXML
    private Button btnMarcarTodas;
    
    private Controlador controlador;
    private ObservableList<Notificacion> notificacionesObservableList;
    
    @FXML
    private void initialize() {
        controlador = Controlador.getInstancia();
        notificacionesObservableList = FXCollections.observableArrayList();
        listaNotificaciones.setItems(notificacionesObservableList);
        
        // Configurar la celda personalizada
        listaNotificaciones.setCellFactory(param -> new NotificacionListCell());
        
        // Cargar notificaciones
        cargarNotificaciones();
    }
    
    private void cargarNotificaciones() {
        notificacionesObservableList.setAll(controlador.getNotificaciones());
        
        // Actualizar contador
        actualizarContador();
        
        // Configurar botón según si hay notificaciones no leídas
        if (notificacionesObservableList.isEmpty()) {
            // Mostrar mensaje cuando no hay notificaciones
            listaNotificaciones.setPlaceholder(new Label("No hay notificaciones"));
            btnMarcarTodas.setDisable(true);
        } else {
            boolean hayNoLeidas = notificacionesObservableList.stream()
                .anyMatch(n -> !n.isLeida());
            
            btnMarcarTodas.setDisable(!hayNoLeidas);
            
            if (hayNoLeidas) {
                btnMarcarTodas.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-family: 'Monospaced';");
            } else {
                btnMarcarTodas.setStyle("-fx-background-color: #808080; -fx-text-fill: white; -fx-font-family: 'Monospaced';");
            }
        }
    }
    
    private void actualizarContador() {
        int noLeidas = (int) notificacionesObservableList.stream()
            .filter(n -> !n.isLeida())
            .count();
        lblContador.setText("No leídas: " + noLeidas);
    }
    
    @FXML
    private void marcarTodasComoLeidas() {
        for (Notificacion notificacion : notificacionesObservableList) {
            if (!notificacion.isLeida()) {
                controlador.marcarComoLeida(notificacion);
            }
        }
        
        // Actualizar la lista
        cargarNotificaciones();
        
        // Mostrar mensaje de confirmación
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Notificaciones");
        alert.setHeaderText(null);
        alert.setContentText("Todas las notificaciones han sido marcadas como leídas");
        alert.showAndWait();
    }
    
    @FXML
    private void cerrar() {
        Stage stage = (Stage) listaNotificaciones.getScene().getWindow();
        stage.close();
    }
}