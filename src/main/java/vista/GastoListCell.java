package vista;

import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ListCell;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.text.Text;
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
        HBox.setHgrow(gastoInfo, Priority.ALWAYS);
        
        btnEditar = new Button("Editar");
        btnEditar.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        btnEditar.setOnAction(e -> editarGasto());
        
        btnBorrar = new Button("Borrar");
        btnBorrar.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
        btnBorrar.setOnAction(e -> borrarGasto());
        
        content.getChildren().addAll(gastoInfo, btnEditar, btnBorrar);
    }

    @Override
    protected void updateItem(Gasto gasto, boolean empty) {
        super.updateItem(gasto, empty);
        
        if (empty || gasto == null) {
            setText(null);
            setGraphic(null);
        } else {
            // Formatear la información del gasto
            String info = String.format("%.2f€ - %s - %s", 
                gasto.getCantidad(),
                gasto.getCategoria().getNombre(),
                gasto.getFecha(),
                gasto.getDescripcion() != null && !gasto.getDescripcion().isEmpty() ? 
                    gasto.getDescripcion() : "Sin descripción");
            
            gastoInfo.setText(info);
            
            // Asociar los botones con este gasto específico
            btnEditar.setOnAction(e -> ventanaPrincipal.editarGasto(gasto));
            btnBorrar.setOnAction(e -> ventanaPrincipal.borrarGasto(gasto));
            
            setGraphic(content);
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