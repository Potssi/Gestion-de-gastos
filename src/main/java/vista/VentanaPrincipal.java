package vista;

import controlador.Controlador;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.stage.Stage;
import modelo.Gasto;

public class VentanaPrincipal {
    
    @FXML
    private Label lblBienvenida;
    
    @FXML
    private ListView<Gasto> listaGastos; 
    
    @FXML
    private ComboBox<String> comboFiltroCategorias;
    
    @FXML
    private Label lblTotal;
    
    private Controlador controlador;
    private ObservableList<Gasto> gastosObservableList;
    
    @FXML
    private void initialize() {
        controlador = Controlador.getInstancia();
        gastosObservableList = FXCollections.observableArrayList();
        listaGastos.setItems(gastosObservableList);
        
        // Configurar la celda personalizada
        listaGastos.setCellFactory(param -> new GastoListCell(this));
        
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
    /*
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
    }*/
    
    private void actualizarListaGastos(java.util.List<Gasto> gastos) {
        gastosObservableList.setAll(gastos);
        calcularTotal();
    }
    
    private void calcularTotal() {
        double total = gastosObservableList.stream()
            .mapToDouble(Gasto::getCantidad)
            .sum();
        lblTotal.setText(String.format("Total: %.2f€", total));
    }
    
    // Método para editar gasto (llamado desde la celda)
    public void editarGasto(Gasto gasto) {
        try {
            // Cargar la ventana de edición
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/VentanaEditarGasto.fxml"));
            Parent root = loader.load();
            
            // Obtener el controlador y pasar el gasto a editar
            VentanaEditarGasto controller = loader.getController();
            controller.setGastoAEditar(gasto);
            
            Stage stage = new Stage();
            stage.setTitle("Editar Gasto");
            stage.setScene(new Scene(root));
            stage.showAndWait();
            
            // Actualizar la lista después de editar
            mostrarTodosLosGastos();
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo abrir la ventana de edición", Alert.AlertType.ERROR);
        }
    }
    
    // Método para borrar gasto (llamado desde la celda)
    public void borrarGasto(Gasto gasto) {
        // Mostrar confirmación antes de borrar
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle("Confirmar borrado");
        alert.setHeaderText("¿Estás seguro de que quieres borrar este gasto?");
        alert.setContentText(String.format("Gasto: %.2f€ - %s - %s", 
            gasto.getCantidad(), 
            gasto.getCategoria().getNombre(),
            gasto.getDescripcion() != null ? gasto.getDescripcion() : ""));
        
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                // Borrar el gasto
                boolean exito = controlador.borrarGasto(gasto);
                if (exito) {
                    mostrarAlerta("Éxito", "Gasto borrado correctamente", AlertType.INFORMATION);
                    mostrarTodosLosGastos(); // Actualizar la lista
                } else {
                    mostrarAlerta("Error", "No se pudo borrar el gasto", Alert.AlertType.ERROR);
                }
            }
        });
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
            mostrarAlerta("Error", "No se pudo abrir la ventana de nuevo gasto", Alert.AlertType.ERROR);
        }
    }
    
    @FXML
    private void verEstadisticas() {
        // TODO: Implementar ventana de estadísticas
        System.out.println("Abriendo estadísticas...");
    }
    
    @FXML
    private void abrirCrearCategoria() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/VentanaCrearCategoria.fxml"));
            Parent root = loader.load();
            
            Stage stage = new Stage();
            stage.setTitle("Crear Nueva Categoría");
            stage.setScene(new Scene(root, 400, 300));
            stage.showAndWait();
            
            // Actualizar las categorías después de crear una nueva
            cargarCategorias();
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo abrir la ventana de crear categoría", AlertType.ERROR);
        }
    }
    
    @FXML
    private void gestionarCategorias() {
        // TODO: Implementar ventana de gestión de categorías
        mostrarAlerta("En desarrollo", "La gestión de categorías estará disponible pronto", AlertType.INFORMATION);
    }
    
    @FXML
    private void cerrarSesion() {
        // Mostrar confirmación antes de cerrar sesión
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle("Cerrar Sesión");
        alert.setHeaderText("¿Estás seguro de que quieres cerrar sesión?");
        
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    // Cerrar la ventana actual
                    Stage stage = (Stage) lblBienvenida.getScene().getWindow();
                    stage.close();
                    
                    // Abrir la ventana de login
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/VentanaLogin.fxml"));
                    Parent root = loader.load();
                    
                    Stage loginStage = new Stage();
                    loginStage.setTitle("Login - Gestor de Gastos");
                    loginStage.setScene(new Scene(root));
                    loginStage.show();
                    
                } catch (Exception e) {
                    e.printStackTrace();
                    mostrarAlerta("Error", "No se pudo cerrar sesión correctamente", AlertType.ERROR);
                }
            }
        });
    }
    
    
    @FXML
    private void abrirConfiguracion() {
        // TODO: Implementar ventana de configuración
        System.out.println("Abriendo configuración...");
    }
    
    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}