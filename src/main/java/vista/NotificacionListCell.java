package vista;

import controlador.Controlador;
import controlador.ControladorAnimaciones;
import javafx.scene.control.Button;
import javafx.scene.control.ListCell;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import modelo.Notificacion;

public class NotificacionListCell extends ListCell<Notificacion> {
    private final HBox content;
    private final Text notificacionInfo;
    private final Text fechaInfo;
    private final Button btnMarcarLeida;
    private final Controlador controlador;
    private final ControladorAnimaciones animaciones;
    

    public NotificacionListCell() {
        this.controlador = Controlador.getInstancia();
        this.animaciones = ControladorAnimaciones.getInstancia();
        
        content = new HBox(15);
        content.setStyle("-fx-alignment: center-left; -fx-padding: 12; -fx-background-radius: 8;");
        
        // Contenedor de información
        VBox infoBox = new VBox(3);
        
        notificacionInfo = new Text();
        notificacionInfo.setFont(Font.font("Monospaced", 12));
        
        fechaInfo = new Text();
        fechaInfo.setFont(Font.font("Monospaced", 10));
        fechaInfo.setOpacity(0.7);
        
        infoBox.getChildren().addAll(notificacionInfo, fechaInfo);
        HBox.setHgrow(infoBox, Priority.ALWAYS);
        
        // Botón para marcar como leída
        btnMarcarLeida = new Button("Leer");
        btnMarcarLeida.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 11px; -fx-min-width: 60px; -fx-min-height: 30px; -fx-background-radius: 6; -fx-cursor: hand;");
        
        content.getChildren().addAll(infoBox, btnMarcarLeida);
        
        // Configurar efectos hover
        configurarEfectosHover();
    }
    
    private void configurarEfectosHover() {
        // Efecto hover para el botón
        btnMarcarLeida.setOnMouseEntered(e -> {
            btnMarcarLeida.setScaleX(1.05);
            btnMarcarLeida.setScaleY(1.05);
        });
        
        btnMarcarLeida.setOnMouseExited(e -> {
            btnMarcarLeida.setScaleX(1.0);
            btnMarcarLeida.setScaleY(1.0);
        });
        
        // Animación de clic
        btnMarcarLeida.setOnMousePressed(e -> {
            btnMarcarLeida.setScaleX(0.95);
            btnMarcarLeida.setScaleY(0.95);
        });
        
        btnMarcarLeida.setOnMouseReleased(e -> {
            btnMarcarLeida.setScaleX(1.0);
            btnMarcarLeida.setScaleY(1.0);
        });
        
        // Efecto hover para toda la celda
        setOnMouseEntered(e -> {
            if (getItem() != null && !getItem().isLeida()) {
                content.setStyle(content.getStyle() + " -fx-background-color: #FFF9E6;");
            }
        });
        
        setOnMouseExited(e -> {
            updateItem(getItem(), getItem() == null);
        });
    }

    @Override
    protected void updateItem(Notificacion notificacion, boolean empty) {
        super.updateItem(notificacion, empty);
        
        if (empty || notificacion == null) {
            setText(null);
            setGraphic(null);
        } else {
            // Formatear la información de la notificación

            
            notificacionInfo.setText(notificacion.getMensaje());
            fechaInfo.setText(notificacion.getFechaFormateada());
            
            // Configurar el botón según el estado
            if (notificacion.isLeida()) {
                btnMarcarLeida.setText("Leído");
                btnMarcarLeida.setStyle("-fx-background-color: #96CEB4; -fx-text-fill: white; -fx-font-family: 'Monospaced'; -fx-font-size: 11px; -fx-min-width: 60px; -fx-min-height: 30px; -fx-background-radius: 6; -fx-cursor: default;");
                btnMarcarLeida.setDisable(true);
            } else {
                btnMarcarLeida.setText("Leer");
                btnMarcarLeida.setStyle("-fx-background-color: #4ECDC4; -fx-text-fill: white; -fx-font-family: 'Monospaced'; -fx-font-size: 11px; -fx-min-width: 60px; -fx-min-height: 30px; -fx-background-radius: 6; -fx-cursor: hand;");
                btnMarcarLeida.setDisable(false);
                
                // Configurar acción para marcar como leída
                btnMarcarLeida.setOnAction(e -> {
                    controlador.marcarComoLeida(notificacion);
                    
                    // Animación de éxito
                    animaciones.animarPulsacionSutil(btnMarcarLeida);
                    
                    // Actualizar la visualización después de un breve retraso
                    javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(javafx.util.Duration.millis(300));
                    pause.setOnFinished(event -> updateItem(notificacion, false));
                    pause.play();
                });
            }
            
            // Estilo según estado de lectura
            if (!notificacion.isLeida()) {
                // Notificación no leída - destacada
                content.setStyle("-fx-alignment: center-left; -fx-padding: 12; -fx-background-radius: 8; " +
                               "-fx-background-color: #FFF9C4; -fx-border-color: #FFEAA7; " +
                               "-fx-border-width: 1.5; -fx-border-radius: 8;");
                notificacionInfo.setStyle("-fx-fill: #2C3E50; -fx-font-family: 'Monospaced'; -fx-font-size: 12px; -fx-font-weight: bold;");
                fechaInfo.setStyle("-fx-fill: #45B7D1; -fx-font-family: 'Monospaced'; -fx-font-size: 10px;");
            } else {
                // Notificación leída - normal
                content.setStyle("-fx-alignment: center-left; -fx-padding: 12; -fx-background-radius: 8; " +
                               "-fx-background-color: #F8F9FA; -fx-border-color: #E0E0E0; " +
                               "-fx-border-width: 1; -fx-border-radius: 8;");
                notificacionInfo.setStyle("-fx-fill: #7F8C8D; -fx-font-family: 'Monospaced'; -fx-font-size: 12px;");
                fechaInfo.setStyle("-fx-fill: #96CEB4; -fx-font-family: 'Monospaced'; -fx-font-size: 10px;");
            }
            
            // Alternar fondo para mejor legibilidad
            if (getIndex() % 2 == 0) {
                String currentStyle = content.getStyle();
                if (notificacion.isLeida()) {
                    content.setStyle(currentStyle.replace("#F8F9FA", "#FFFFFF"));
                }
            }
            
            setGraphic(content);
            setText(null);
        }
    }
}