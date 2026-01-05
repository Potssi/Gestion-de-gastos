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
    
    @FXML
    private Button btnCerrar;
    
    private Controlador controlador;
    private ControladorAnimaciones animaciones;
    private ObservableList<Notificacion> notificacionesObservableList;
    
    @FXML
    private void initialize() {
        controlador = Controlador.getInstancia();
        animaciones = ControladorAnimaciones.getInstancia();
        notificacionesObservableList = FXCollections.observableArrayList();
        listaNotificaciones.setItems(notificacionesObservableList);
        
        // Configurar la celda personalizada
        listaNotificaciones.setCellFactory(param -> new NotificacionListCell());
        
        // Cargar notificaciones
        cargarNotificaciones();
        
        // Configurar animaciones cuando la UI esté lista
        Platform.runLater(() -> {
            configurarAnimaciones();
        });
    }
    
    private void configurarAnimaciones() {
        try {
            // Animación de entrada para toda la ventana
            Node root = listaNotificaciones.getScene().getRoot();
            animaciones.animarEntrada(root);
            
            // Efectos hover para botones
            animaciones.aplicarEfectoHoverBoton(btnMarcarTodas);
            animaciones.aplicarEfectoHoverBoton(btnCerrar);
            
            // Configurar hover para todos los botones en la ventana
            animaciones.configurarHoverParaTodosLosBotones(root);
            
        } catch (Exception e) {
            System.err.println("Error configurando animaciones: " + e.getMessage());
        }
    }
    
    private void cargarNotificaciones() {
        notificacionesObservableList.setAll(controlador.getNotificaciones());
        
        // Actualizar contador
        actualizarContador();
        
        // Configurar botón según si hay notificaciones no leídas
        if (notificacionesObservableList.isEmpty()) {
            // Mostrar mensaje cuando no hay notificaciones
            Label placeholder = new Label("No hay notificaciones");
            placeholder.setStyle("-fx-text-fill: #96CEB4; -fx-font-family: 'Monospaced Regular'; -fx-font-size: 12px;");
            listaNotificaciones.setPlaceholder(placeholder);
            btnMarcarTodas.setDisable(true);
            btnMarcarTodas.setStyle("-fx-background-color: #E0E0E0; -fx-text-fill: #A0A0A0; -fx-font-family: 'Monospaced';");
        } else {
            boolean hayNoLeidas = notificacionesObservableList.stream()
                .anyMatch(n -> !n.isLeida());
            
            btnMarcarTodas.setDisable(!hayNoLeidas);
            
            if (hayNoLeidas) {
                btnMarcarTodas.setStyle("-fx-background-color: #4ECDC4; -fx-text-fill: white; -fx-font-family: 'Monospaced';");
            } else {
                btnMarcarTodas.setStyle("-fx-background-color: #96CEB4; -fx-text-fill: white; -fx-font-family: 'Monospaced';");
            }
        }
        
    }
    
    private void actualizarContador() {
        int total = notificacionesObservableList.size();
        int noLeidas = (int) notificacionesObservableList.stream()
            .filter(n -> !n.isLeida())
            .count();
        
        String contadorTexto;
        if (noLeidas > 0) {
            contadorTexto = String.format("%d no leídas de %d totales", noLeidas, total);
            lblContador.setStyle("-fx-text-fill: #FF6B6B; -fx-font-family: 'Monospaced Regular';");
        } else if (total > 0) {
            contadorTexto = String.format("Todas leídas (%d total)", total);
            lblContador.setStyle("-fx-text-fill: #4ECDC4; -fx-font-family: 'Monospaced Regular';");
        } else {
            contadorTexto = "No hay notificaciones";
            lblContador.setStyle("-fx-text-fill: #96CEB4; -fx-font-family: 'Monospaced Regular';");
        }
        
        lblContador.setText(contadorTexto);
    }
    
    @FXML
    private void marcarTodasComoLeidas() {
        try {
            // Animación de clic
            animaciones.animarPulsacionSutil(btnMarcarTodas);
            
         // Filtrar notificaciones no leídas y procesarlas
            List<Notificacion> notificacionesNoLeidas = notificacionesObservableList.stream()
                .filter(notificacion -> !notificacion.isLeida())
                .collect(Collectors.toList());
            
            // Marcar cada notificación como leída
            notificacionesNoLeidas.forEach(controlador::marcarComoLeida);
            
            // Obtener contador
            int contador = notificacionesNoLeidas.size();
            
            // Actualizar la lista
            cargarNotificaciones();
            
            // Mostrar mensaje de confirmación con animación
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Notificaciones");
            alert.setHeaderText(null);
            alert.setContentText(String.format("✅ %d notificaciones marcadas como leídas", contador));
            
            animaciones.animarAlerta(alert);
            alert.showAndWait();
            
        } catch (Exception e) {
            System.err.println("Error marcando notificaciones como leídas: " + e.getMessage());
            mostrarAlerta("Error", "Ocurrió un error al marcar las notificaciones");
        }
    }
    
    @FXML
    private void cerrar() {
        try {
            // Animación de salida antes de cerrar
            Node root = listaNotificaciones.getScene().getRoot();
            animaciones.animarSalida(root, () -> {
                Stage stage = (Stage) listaNotificaciones.getScene().getWindow();
                stage.close();
            });
            
        } catch (Exception e) {
            // Fallback si falla la animación
            Stage stage = (Stage) listaNotificaciones.getScene().getWindow();
            stage.close();
        }
    }
    
    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        animaciones.animarAlerta(alert);
        alert.showAndWait();
    }
}