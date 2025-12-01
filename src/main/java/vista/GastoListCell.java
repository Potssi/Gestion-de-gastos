package vista;

import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ListCell;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.text.Text;
import javafx.scene.text.Font;
import modelo.Gasto;

public class GastoListCell extends ListCell<Gasto> {
    private final HBox content;
    private final Text gastoInfo;
    private final Button btnEditar;
    private final Button btnBorrar;
    private final VentanaPrincipal ventanaPrincipal;

    public GastoListCell(VentanaPrincipal ventanaPrincipal) {
        this.ventanaPrincipal = ventanaPrincipal;
        
        content = new HBox();
        content.setSpacing(10);
        content.setStyle("-fx-alignment: center-left; -fx-padding: 5;");
        
        gastoInfo = new Text();
        gastoInfo.setFont(Font.font("Monospaced", 12)); // Aplicar fuente Monospaced
        HBox.setHgrow(gastoInfo, Priority.ALWAYS);
        
        btnEditar = new Button("Editar");
        btnEditar.setStyle("-fx-background-color: #82E0AA; -fx-text-fill: white; -fx-font-family: 'Monospaced'; -fx-font-size: 11px;");
        
        btnBorrar = new Button("Borrar");
        btnBorrar.setStyle("-fx-background-color: #FF6B6B; -fx-text-fill: white; -fx-font-family: 'Monospaced'; -fx-font-size: 11px;");
        
        content.getChildren().addAll(gastoInfo, btnEditar, btnBorrar);
    }

    @Override
    protected void updateItem(Gasto gasto, boolean empty) {
        super.updateItem(gasto, empty);
        
        if (empty || gasto == null) {
            setText(null);
            setGraphic(null);
        } else {
            // Formatear la información del gasto con fecha formateada
            String fechaFormateada = gasto.getFecha() != null ? ////////////////////////////////////////////////////////////CONTROLADOR
                gasto.getFechaFormateada() : "Sin fecha";
            
            String descripcion = gasto.getDescripcion() != null && !gasto.getDescripcion().isEmpty() ? 
                gasto.getDescripcion() : "Sin descripción";
            
            // Limitar la descripción si es muy larga
            if (descripcion.length() > 30) {
                descripcion = descripcion.substring(0, 27) + "...";
            }
            
            String info = String.format("%-8.2f€ | %-15s | %-10s | %s", 
                gasto.getCantidad(),
                gasto.getCategoria().getNombre(),
                fechaFormateada,
                descripcion);
            
            gastoInfo.setText(info);
            
            // Configurar los botones para este gasto específico
            btnEditar.setOnAction(e -> ventanaPrincipal.editarGasto(gasto));
            btnBorrar.setOnAction(e -> ventanaPrincipal.borrarGasto(gasto));
            
            setGraphic(content);
            setText(null); // Importante para evitar texto duplicado
            
            // Aplicar estilo Monospaced a toda la celda
            setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 12px;");
        }
    }
    
    private void editarGasto() {
        Gasto gasto = getItem();
        if (gasto != null) {
            ventanaPrincipal.editarGasto(gasto);
        }
    }
    
    private void borrarGasto() {
        Gasto gasto = getItem();
        if (gasto != null) {
            ventanaPrincipal.borrarGasto(gasto);
        }
    }
}