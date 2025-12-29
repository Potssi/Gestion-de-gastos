package vista;

import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import controlador.ControladorAnimaciones;

public class PersonaListCell extends ListCell<String> {
    private final HBox content;
    private final Text nombrePersona;
    private final TextField txtPorcentaje;
    private final Button btnEliminar;
    private final boolean esModoProporcional;
    private final VentanaCrearCuenta ventanaCrearCuenta;
    private final ControladorAnimaciones animaciones;

    public PersonaListCell(boolean esModoProporcional, VentanaCrearCuenta ventanaCrearCuenta) {
        this.esModoProporcional = esModoProporcional;
        this.ventanaCrearCuenta = ventanaCrearCuenta;
        this.animaciones = ControladorAnimaciones.getInstancia();
        
        content = new HBox();
        content.setSpacing(10);
        content.setStyle("-fx-alignment: center-left; -fx-padding: 5;");
        
        nombrePersona = new Text();
        nombrePersona.setFont(Font.font("Monospaced Regular", 12));
        HBox.setHgrow(nombrePersona, Priority.ALWAYS);
        
        if (esModoProporcional) {
            txtPorcentaje = new TextField();
            txtPorcentaje.setPrefWidth(70);
            txtPorcentaje.setPromptText("0-100%");
            txtPorcentaje.setStyle("-fx-font-family: 'Monospaced Regular'; -fx-font-size: 11px; -fx-border-color: #96CEB4; -fx-border-width: 1; -fx-border-radius: 3;");
            
            // Configurar validación para solo números
            txtPorcentaje.textProperty().addListener((observable, oldValue, newValue) -> {
                if (!newValue.matches("\\d*(\\.\\d*)?")) {
                    txtPorcentaje.setText(oldValue);
                } else if (!newValue.isEmpty()) {
                    try {
                        double valor = Double.parseDouble(newValue);
                        if (valor < 0 || valor > 100) {
                            txtPorcentaje.setStyle("-fx-font-family: 'Monospaced Regular'; -fx-font-size: 11px; -fx-border-color: #FF6B6B;");
                        } else {
                            txtPorcentaje.setStyle("-fx-font-family: 'Monospaced Regular'; -fx-font-size: 11px; -fx-border-color: #4CAF50;");
                            // Actualizar porcentaje en el controlador
                            if (ventanaCrearCuenta != null) {
                                ventanaCrearCuenta.actualizarPorcentaje(getItem(), valor);
                            }
                        }
                    } catch (NumberFormatException e) {
                        txtPorcentaje.setStyle("-fx-font-family: 'Monospaced Regular'; -fx-font-size: 11px; -fx-border-color: #FF6B6B;");
                    }
                } else {
                    txtPorcentaje.setStyle("-fx-font-family: 'Monospaced Regular'; -fx-font-size: 11px; -fx-border-color: #96CEB4;");
                }
            });
        } else {
            txtPorcentaje = null;
        }
        
        btnEliminar = new Button("✕");
        btnEliminar.setStyle("-fx-background-color: #FF6B6B; -fx-text-fill: white; -fx-font-family: 'Monospaced'; -fx-font-size: 10px; -fx-min-width: 25px; -fx-max-height: 20px; -fx-background-radius: 3;");
        btnEliminar.setTooltip(new Tooltip("Eliminar persona"));
        
        if (esModoProporcional && txtPorcentaje != null) {
            content.getChildren().addAll(nombrePersona, txtPorcentaje, btnEliminar);
        } else {
            content.getChildren().addAll(nombrePersona, btnEliminar);
        }
    }

    @Override
    protected void updateItem(String persona, boolean empty) {
        super.updateItem(persona, empty);
        
        if (empty || persona == null) {
            setText(null);
            setGraphic(null);
        } else {
            nombrePersona.setText(persona);
            
            // Configurar animación para botón de eliminar
            animaciones.aplicarEfectoHoverSimple(btnEliminar);
            
            btnEliminar.setOnAction(e -> {
                animaciones.animarPulsacion(btnEliminar);
                if (ventanaCrearCuenta != null) {
                    ventanaCrearCuenta.eliminarPersona(persona);
                }
            });
            
            // Si es modo proporcional, cargar el porcentaje actual
            if (esModoProporcional && txtPorcentaje != null && ventanaCrearCuenta != null) {
                Double porcentaje = ventanaCrearCuenta.getPorcentaje(persona);
                if (porcentaje != null) {
                    txtPorcentaje.setText(String.format("%.1f", porcentaje));
                    
                    // Validar color
                    if (porcentaje < 0 || porcentaje > 100) {
                        txtPorcentaje.setStyle("-fx-font-family: 'Monospaced Regular'; -fx-font-size: 11px; -fx-border-color: #FF6B6B;");
                    } else {
                        txtPorcentaje.setStyle("-fx-font-family: 'Monospaced Regular'; -fx-font-size: 11px; -fx-border-color: #4CAF50;");
                    }
                } else {
                    txtPorcentaje.setText("");
                    txtPorcentaje.setStyle("-fx-font-family: 'Monospaced Regular'; -fx-font-size: 11px; -fx-border-color: #96CEB4;");
                }
            }
            
            // Alternar colores de fondo para mejor visualización
            if (getIndex() % 2 == 0) {
                content.setStyle("-fx-alignment: center-left; -fx-padding: 5; -fx-background-color: #F8F9FA; -fx-border-radius: 5;");
            } else {
                content.setStyle("-fx-alignment: center-left; -fx-padding: 5; -fx-background-color: #FFFFFF; -fx-border-radius: 5;");
            }
            
            setGraphic(content);
            setText(null);
        }
    }
}