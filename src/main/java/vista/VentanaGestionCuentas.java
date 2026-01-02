package vista;

import controlador.Controlador;
import controlador.ControladorAnimaciones;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import modelo.CuentaGasto;

public class VentanaGestionCuentas {

    @FXML private ListView<String> listaCuentas;
    @FXML private VBox panelInfoCuenta;
    @FXML private Label lblTituloCuenta;
    @FXML private TextArea txtInfoCuenta;
    @FXML private Button btnAgregarGasto;
    @FXML private Button btnVerGastos;
    @FXML private Button btnEliminarCuenta;
    
    private Controlador controlador;
    private ControladorAnimaciones animaciones;
    private ObservableList<String> cuentasObservableList;
    private CuentaGasto cuentaSeleccionada;
    
    @FXML
    private void initialize() {
        controlador = Controlador.getInstancia();
        animaciones = ControladorAnimaciones.getInstancia();
        cuentasObservableList = FXCollections.observableArrayList();
        listaCuentas.setItems(cuentasObservableList);
        
        // Configurar animaciones cuando la UI esté lista
        Platform.runLater(() -> {
            configurarAnimaciones();
        });
        
        // Configurar selección en lista
        listaCuentas.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldSelection, newSelection) -> {
                if (newSelection != null && !newSelection.contains("No tienes cuentas compartidas")) {
                    cargarInformacionCuenta(newSelection);
                }
            }
        );
        
        // Cargar cuentas
        cargarCuentas();
    }
    
    private void configurarAnimaciones() {
        try {
            // Animación de entrada para toda la ventana
            Node root = listaCuentas.getScene().getRoot();
            animaciones.animarEntrada(root);
            
            // Configurar efectos hover para botones
            animaciones.aplicarEfectoHoverBoton(btnAgregarGasto);
            animaciones.aplicarEfectoHoverBoton(btnVerGastos);
            animaciones.aplicarEfectoHoverBoton(btnEliminarCuenta);
            
            // Configurar hover para todos los botones
            animaciones.configurarHoverParaTodosLosBotones(root);
            
        } catch (Exception e) {
            System.err.println("Error configurando animaciones: " + e.getMessage());
        }
    }
    
    private void cargarCuentas() {
        cuentasObservableList.clear();
        
        for (CuentaGasto cuenta : controlador.getCuentas()) {
            cuentasObservableList.add(cuenta.toString());
        }
        
        if (cuentasObservableList.isEmpty()) {
            cuentasObservableList.add("No tienes cuentas compartidas");
            listaCuentas.getSelectionModel().clearSelection();
            panelInfoCuenta.setVisible(false);
        }
    }
    
    private void cargarInformacionCuenta(String cuentaStr) {
        // Extraer nombre de la cuenta del string
        String nombreCuenta = cuentaStr.split(" \\(")[0];
        cuentaSeleccionada = controlador.getCuentas().stream()
            .filter(c -> c.getNombre().equals(nombreCuenta))
            .findFirst()
            .orElse(null);
        
        if (cuentaSeleccionada != null) {
            lblTituloCuenta.setText("CUENTA: " + cuentaSeleccionada.getNombre());
            txtInfoCuenta.setText(controlador.getResumenCuenta(cuentaSeleccionada.getNombre()));
            
            // Animación para mostrar panel
            panelInfoCuenta.setVisible(true);
            animaciones.animarEntradaConSlide(panelInfoCuenta, 0);
            
            // Habilitar botones
            btnAgregarGasto.setDisable(false);
            btnVerGastos.setDisable(false);
            btnEliminarCuenta.setDisable(false);
        }
    }
    
    @FXML
    private void agregarGastoACuenta() {
        if (cuentaSeleccionada == null) return;
        
        try {
            // Animación del botón
            animaciones.animarPulsacion(btnAgregarGasto);
            
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/VentanaAgregarGastoCuenta.fxml"));
            Parent root = loader.load();
            
            VentanaAgregarGastoCuenta controller = loader.getController();
            controller.setCuenta(cuentaSeleccionada);
            
            Stage stage = new Stage();
            stage.setTitle("Agregar Gasto a " + cuentaSeleccionada.getNombre());
            stage.setScene(new Scene(root));
            
            // Animación de entrada para la nueva ventana
            animaciones.animarEntrada(root);
            stage.showAndWait();
            
            // Actualizar información después de agregar gasto
            cargarInformacionCuenta(cuentaSeleccionada.toString());
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo abrir la ventana para agregar gasto", 
                Alert.AlertType.ERROR);
        }
    }
    
    @FXML
    private void verGastosCuenta() {
        if (cuentaSeleccionada == null) return;
        
        // Animación del botón
        animaciones.animarPulsacion(btnVerGastos);
        
        StringBuilder sb = new StringBuilder();
        sb.append("=== GASTOS DE ").append(cuentaSeleccionada.getNombre().toUpperCase()).append(" ===\n\n");
        
        if (cuentaSeleccionada.getGastos().isEmpty()) {
            sb.append("No hay gastos registrados en esta cuenta.\n");
        } else {
            for (modelo.Gasto gasto : cuentaSeleccionada.getGastos()) {
                sb.append(String.format("- %.2f€ - %s\n  %s (Pagado por: %s)\n\n",
                    gasto.getCantidad(),
                    gasto.getCategoria().getNombre(),
                    gasto.getDescripcion(),
                    gasto.getPagador().getNombre()));
            }
        }
        
        TextArea textArea = new TextArea(sb.toString());
        textArea.setEditable(false);
        textArea.setWrapText(true);
        textArea.setStyle("-fx-font-family: 'Monospaced Regular'; -fx-font-size: 12px; -fx-background-color: #F8F9FA;");
        textArea.setPrefSize(500, 400);
        
        ScrollPane scrollPane = new ScrollPane(textArea);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");
        
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Gastos de " + cuentaSeleccionada.getNombre());
        alert.setHeaderText("Lista de gastos compartidos");
        alert.getDialogPane().setContent(scrollPane);
        
        // Aplicar animación a la alerta
        animaciones.animarAlerta(alert);
        alert.showAndWait();
    }
    
    @FXML
    private void eliminarCuenta() {
        if (cuentaSeleccionada == null) return;
        
        // Animación del botón
        animaciones.animarPulsacion(btnEliminarCuenta);
        
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar eliminación");
        alert.setHeaderText("¿Eliminar cuenta '" + cuentaSeleccionada.getNombre() + "'?");
        alert.setContentText("Esta acción eliminará TODOS los gastos y saldos de esta cuenta.\n\n¿Estás seguro?");
        
        // Aplicar animación a la alerta
        animaciones.animarAlerta(alert);
        
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                boolean exito = controlador.eliminarCuenta(cuentaSeleccionada.getNombre());
                if (exito) {
                    // Animación de eliminación
                    animaciones.animarSalida(panelInfoCuenta, () -> {
                        panelInfoCuenta.setVisible(false);
                    });
                    
                    mostrarAlerta("Éxito", "Cuenta eliminada correctamente", 
                        Alert.AlertType.INFORMATION);
                    cargarCuentas();
                } else {
                    mostrarAlerta("Error", "No se pudo eliminar la cuenta", 
                        Alert.AlertType.ERROR);
                }
            }
        });
    }
    
    @FXML
    private void crearNuevaCuenta() {
        try {
            // Animación del botón
            animaciones.animarPulsacion(listaCuentas.getScene().lookup("#crearNuevaCuenta"));
            
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/VentanaCrearCuenta.fxml"));
            Parent root = loader.load();
            
            Stage stage = new Stage();
            stage.setTitle("Crear Nueva Cuenta Compartida");
            stage.setScene(new Scene(root));
            
            // Animación de entrada para la nueva ventana
            animaciones.animarEntrada(root);
            stage.showAndWait();
            
            // Recargar cuentas después de crear una nueva
            cargarCuentas();
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo abrir la ventana para crear cuenta", 
                Alert.AlertType.ERROR);
        }
    }
    
    @FXML
    private void cerrar() {
        try {
            // Animación de salida antes de cerrar
            Node root = listaCuentas.getScene().getRoot();
            animaciones.animarSalida(root, () -> {
                cerrarVentana();
            });
        } catch (Exception e) {
            cerrarVentana();
        }
    }
    
    private void cerrarVentana() {
        Stage stage = (Stage) listaCuentas.getScene().getWindow();
        stage.close();
    }
    
    
    
    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        animaciones.animarAlerta(alert);
        alert.showAndWait();
    }
}