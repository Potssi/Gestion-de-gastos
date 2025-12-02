package vista;

import alerta.Alerta;
import controlador.Controlador;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ListCell;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

public class AlertaListCell extends ListCell<Alerta> {
    private final HBox content;
    private final Text alertaInfo;
    private final Button btnToggleActiva;
    private final Button btnEliminar;
    private final Controlador controlador;
    private final VentanaGestionAlertas ventanaGestionAlertas;

    public AlertaListCell(Controlador controlador, VentanaGestionAlertas ventanaGestionAlertas) {
        this.controlador = controlador;
        this.ventanaGestionAlertas = ventanaGestionAlertas;
        
        content = new HBox();
        content.setSpacing(10);
        content.setStyle("-fx-alignment: center-left; -fx-padding: 5;");
        
        alertaInfo = new Text();
        alertaInfo.setFont(Font.font("Monospaced", 11));
        HBox.setHgrow(alertaInfo, Priority.ALWAYS);
        
        // Botón para activar/desactivar
        btnToggleActiva = new Button();
        btnToggleActiva.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 10px; -fx-min-width: 80px;");
        
        // Botón para eliminar
        btnEliminar = new Button("Eliminar");
        btnEliminar.setStyle("-fx-background-color: #FF6B6B; -fx-text-fill: white; -fx-font-family: 'Monospaced'; -fx-font-size: 10px; -fx-min-width: 30px;");
        
        content.getChildren().addAll(alertaInfo, btnToggleActiva, btnEliminar);
    }

    @Override
    protected void updateItem(Alerta alerta, boolean empty) {
        super.updateItem(alerta, empty);
        
        if (empty || alerta == null) {
            setText(null);
            setGraphic(null);
        } else {
            // Formatear la información de la alerta
            String categoria = alerta.getCategoria() != null ? 
                " - " + alerta.getCategoria().getNombre() : "";
            
            String item = String.format("%.2f€ - %s%s", 
                alerta.getLimite(),/////////////////////////////////////////////////////////////////////////////////////controlador
                alerta.getTipo().toString(),
                categoria);
            
            alertaInfo.setText(item);
            
            // Configurar botón de toggle según estado
            actualizarBotonToggle(alerta);
            
            // Configurar acción del botón toggle
            btnToggleActiva.setOnAction(e -> toggleAlerta(alerta));
            
            // Configurar el botón de eliminar
            btnEliminar.setOnAction(e -> eliminarAlerta(alerta));
            
            // Estilo según estado
            actualizarEstilo(alerta);
            
            setGraphic(content);
            setText(null);
            setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 11px;");
        }
    }
    
    private void actualizarBotonToggle(Alerta alerta) {
        if (alerta.isActiva()) {
            btnToggleActiva.setText("ACTIVA");
            btnToggleActiva.setStyle("-fx-background-color: #4ECDC4; -fx-text-fill: white; -fx-font-family: 'Monospaced'; -fx-font-size: 10px; -fx-min-width: 80px;");
        } else {
            btnToggleActiva.setText("INACTIVA");
            btnToggleActiva.setStyle("-fx-background-color: #CD4E56; -fx-text-fill: white; -fx-font-family: 'Monospaced'; -fx-font-size: 10px; -fx-min-width: 80px;");
        }
    }
    
    private void actualizarEstilo(Alerta alerta) {
        if (alerta.isActiva()) {
            content.setStyle("-fx-alignment: center-left; -fx-padding: 5; -fx-background-color: #E8F5E8; -fx-border-color: #4ECDC4; -fx-border-width: 1; -fx-border-radius: 3;");
        } else {
            content.setStyle("-fx-alignment: center-left; -fx-padding: 5; -fx-background-color: #F5E8E8; -fx-border-color: #CD4E56; -fx-border-width: 1; -fx-border-radius: 3;");
        }
    }
    
    private void toggleAlerta(Alerta alerta) {
        alerta.setActiva(!alerta.isActiva());
        
        // Actualizar visualización
        actualizarBotonToggle(alerta);
        actualizarEstilo(alerta);
        
        // Mostrar mensaje de confirmación
        String estado = alerta.isActiva() ? "activada" : "desactivada";
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Estado de Alerta");
        alert.setHeaderText(null);
        alert.setContentText("Alerta " + estado + " correctamente");
        alert.showAndWait();
    }
    
    private void eliminarAlerta(Alerta alerta) {
        // Mostrar confirmación antes de eliminar
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar eliminación");
        alert.setHeaderText("¿Estás seguro de que quieres eliminar esta alerta?");
        alert.setContentText(alerta.getDescripcion());
        
        alert.showAndWait().ifPresent(response -> {
            if (response == javafx.scene.control.ButtonType.OK) {
                controlador.eliminarAlerta(alerta);
                
                // Actualizar la lista en la ventana de gestión
                if (ventanaGestionAlertas != null) {
                    ventanaGestionAlertas.cargarAlertas();
                }
                
                // Mostrar mensaje de éxito
                Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
                successAlert.setTitle("Alerta eliminada");
                successAlert.setHeaderText(null);
                successAlert.setContentText("Alerta eliminada correctamente");
                successAlert.showAndWait();
            }
        });
    }
}