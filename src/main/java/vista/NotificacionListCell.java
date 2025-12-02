package vista;

import controlador.Controlador;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListCell;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import modelo.Notificacion;

public class NotificacionListCell extends ListCell<Notificacion> {
    private final HBox content;
    private final Text notificacionInfo;
    private final Button btnMarcarLeida;
    private Controlador controlador;
    

    public NotificacionListCell() {
    	 this.controlador = Controlador.getInstancia();
    	
        content = new HBox();
        content.setSpacing(10);
        content.setStyle("-fx-alignment: center-left; -fx-padding: 5;");
        
        notificacionInfo = new Text();
        notificacionInfo.setFont(Font.font("Monospaced", 11));
        HBox.setHgrow(notificacionInfo, Priority.ALWAYS);
        
        btnMarcarLeida = new Button("Leer");
        btnMarcarLeida.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-family: 'Monospaced'; -fx-font-size: 10px; -fx-min-width: 30px;");
        
        content.getChildren().addAll(notificacionInfo, btnMarcarLeida);
    }

    @Override
    protected void updateItem(Notificacion notificacion, boolean empty) {
        super.updateItem(notificacion, empty);
        
        if (empty || notificacion == null) {
            setText(null);
            setGraphic(null);
        } else {
            // Formatear la información de la notificación
            String estado = notificacion.isLeida() ? "[LEÍDA]" : "[NUEVA]";
            String item = String.format("%s %s - %s", 
                estado,
                notificacion.getFechaFormateada(),
                notificacion.getMensaje());
            
            notificacionInfo.setText(item);
            
            // Configurar el botón según el estado
            if (notificacion.isLeida()) {
                btnMarcarLeida.setText("Leer");
                btnMarcarLeida.setStyle("-fx-background-color: #808080; -fx-text-fill: white; -fx-font-family: 'Monospaced';");
                btnMarcarLeida.setDisable(true);
            } else {
                btnMarcarLeida.setText("Leer");
                btnMarcarLeida.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-family: 'Monospaced';");
                btnMarcarLeida.setDisable(false);
                
                // Configurar acción para marcar como leída
                btnMarcarLeida.setOnAction(e -> {
                    controlador.marcarComoLeida(notificacion);
                    updateItem(notificacion, false); // Actualizar la visualización
                });
            }
            
            // Resaltar notificaciones no leídas
            if (!notificacion.isLeida()) {
                content.setStyle("-fx-alignment: center-left; -fx-padding: 5; -fx-background-color: #FFF9C4; -fx-border-color: #FFD700; -fx-border-width: 1;");
            } else {
                content.setStyle("-fx-alignment: center-left; -fx-padding: 5; -fx-background-color: #F5F5F5; -fx-border-color: #E0E0E0; -fx-border-width: 1;");
            }
            
            setGraphic(content);
            setText(null);
            setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 11px;");
        }
    }
}