package vista;

import controlador.Controlador;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.stage.Stage;
import modelo.Gasto;

public class VentanaPrincipal {
    
    @FXML
    private Label lblBienvenida;
    
    @FXML
    private ListView<String> listaGastos;
    
    @FXML
    private ComboBox<String> comboFiltroCategorias;
    
    @FXML
    private Label lblTotal;
    
    private Controlador controlador;
    private ObservableList<String> gastosObservableList;
    
    @FXML
    private void initialize() {
        controlador = Controlador.getInstancia();
        gastosObservableList = FXCollections.observableArrayList();
        listaGastos.setItems(gastosObservableList);
        
        // Mostrar el nombre del usuario actual
        if (controlador.getUsuarioActual() != null) {
            lblBienvenida.setText("¡Bienvenido " + controlador.getUsuarioActual().getNombre() + "!");
        }
        
        // Configurar el ComboBox de categorías
        cargarCategorias();
        
        // Mostrar todos los gastos inicialmente
        mostrarTodosLosGastos();
        
        // Configurar listener para cuando se seleccione una categoría
        comboFiltroCategorias.setOnAction(e -> filtrarGastosPorCategoria());
    }
    
    private void cargarCategorias() {
        ObservableList<String> categorias = FXCollections.observableArrayList();
        categorias.add("Todas las categorías"); // Opción por defecto
        
        // Añadir categorías desde el controlador
        for (String nombreCategoria : controlador.getCategorias().keySet()) {
            categorias.add(nombreCategoria);
        }
        
        // Si no hay categorías en el controlador, usar las predefinidas
        if (categorias.size() == 1) { // Solo tiene "Todas las categorías"
            categorias.addAll(
                "comida",
                "transporte", 
                "entretenimiento",
                "vivienda",
                "salud",
                "educación",
                "ropa",
                "otros"
            );
        }
        
        comboFiltroCategorias.setItems(categorias);
        comboFiltroCategorias.setValue("Todas las categorías"); // Valor por defecto
    }
    
    @FXML
    private void mostrarTodosLosGastos() {
        comboFiltroCategorias.setValue("Todas las categorías");
        actualizarListaGastos(controlador.getGastos());
    }
    
    @FXML
    private void filtrarGastosPorCategoria() {
        String categoriaSeleccionada = comboFiltroCategorias.getValue();
        
        if (categoriaSeleccionada == null || "Todas las categorías".equals(categoriaSeleccionada)) {
            mostrarTodosLosGastos();
        } else {
            // Filtrar gastos por categoría usando el nuevo método del controlador
            java.util.List<Gasto> gastosFiltrados = controlador.getGastosPorCategoria(categoriaSeleccionada);
            actualizarListaGastos(gastosFiltrados);
        }
    }
    
    private void actualizarListaGastos(java.util.List<Gasto> gastos) {
        gastosObservableList.clear();
        double total = 0.0;
        
        if (gastos.isEmpty()) {
            gastosObservableList.add("No hay gastos registrados");
        } else {
            for (Gasto gasto : gastos) {
                String fecha = gasto.getFecha() != null ? 
                    gasto.getFecha().toString() : "Sin fecha";
                
                String item = String.format("%.2f€ - %s - %s - %s", 
                    gasto.getCantidad(),
                    gasto.getCategoria().getNombre(),
                    gasto.getDescripcion() != null && !gasto.getDescripcion().isEmpty() ? 
                        gasto.getDescripcion() : "Sin descripción",
                    fecha);
                
                gastosObservableList.add(item);
                total += gasto.getCantidad();
            }
        }
        
        // Actualizar el total
        lblTotal.setText(String.format("Total: %.2f€", total));
    }
    
    @FXML
    private void abrirInsertarGasto() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/VentanaInsertarGasto.fxml"));
            Parent root = loader.load();
            
            Stage stage = new Stage();
            stage.setTitle("Insertar Nuevo Gasto");
            stage.setScene(new Scene(root));
            stage.showAndWait(); // Usar showAndWait para esperar hasta que se cierre
            
            // Cuando se cierra la ventana de insertar gasto, actualizar la lista
            mostrarTodosLosGastos();
            cargarCategorias(); // Por si se añadió una nueva categoría
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo abrir la ventana de nuevo gasto");
        }
    }
    
    @FXML
    private void verEstadisticas() {
        // TODO: Implementar ventana de estadísticas
        System.out.println("Abriendo estadísticas...");
    }
    
    @FXML
    private void abrirConfiguracion() {
        // TODO: Implementar ventana de configuración
        System.out.println("Abriendo configuración...");
    }
    
    private void mostrarAlerta(String titulo, String mensaje) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
            javafx.scene.control.Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}