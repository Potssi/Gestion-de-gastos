package vista;

import controlador.Controlador;
import controlador.ControladorAnimaciones;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.util.*;

public class VentanaCrearCuenta {

    @FXML
    private RadioButton radioEquitativa;
    
    @FXML
    private RadioButton radioProporcional;
    
    @FXML
    private TextField txtNombreCuenta;
    
    @FXML
    private TextField txtNombrePersona;
    
    @FXML
    private ListView<String> listaPersonas;
    
    @FXML
    private VBox panelPorcentajes;
    
    @FXML
    private Label lblTotalPorcentaje;
    
    private Controlador controlador;
    private ControladorAnimaciones animaciones;
    private ObservableList<String> personasObservableList;
    private Map<String, Double> porcentajesMap;
    private ToggleGroup toggleGroupTipoCuenta;
    
    @FXML
    private void initialize() {
        controlador = Controlador.getInstancia();
        animaciones = ControladorAnimaciones.getInstancia();
        personasObservableList = FXCollections.observableArrayList();
        porcentajesMap = new HashMap<>();
        
        listaPersonas.setItems(personasObservableList);
        
        // Configurar animaciones cuando la UI esté lista
        Platform.runLater(() -> {
            configurarAnimaciones();
        });
        
        // Configurar celda personalizada
        actualizarCellFactory();
        
        // Crear ToggleGroup programáticamente
        toggleGroupTipoCuenta = new ToggleGroup();
        radioEquitativa.setToggleGroup(toggleGroupTipoCuenta);
        radioProporcional.setToggleGroup(toggleGroupTipoCuenta);
        radioEquitativa.setSelected(true);
        radioEquitativa.setUserData("EQUITATIVA");
        radioProporcional.setUserData("PROPORCIONAL");
        
        // Configurar listener para cambios en el tipo de cuenta
        toggleGroupTipoCuenta.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            if (newToggle != null) {
                String tipo = (String) newToggle.getUserData();
                boolean esProporcional = "PROPORCIONAL".equals(tipo);
                panelPorcentajes.setVisible(esProporcional);
                
                if (esProporcional) {
                    // Inicializar porcentajes para personas existentes
                    for (String persona : personasObservableList) {
                        porcentajesMap.putIfAbsent(persona, 0.0);
                    }
                    animaciones.animarEntrada(panelPorcentajes);
                }
                
                // Actualizar la celda factory según el modo
                actualizarCellFactory();
                actualizarTotalPorcentaje();
            }
        });
    }
    
    private void configurarAnimaciones() {
        try {
            // Animación de entrada para toda la ventana
            Node root = txtNombreCuenta.getScene().getRoot();
            animaciones.animarEntrada(root);
            
            // Configurar animaciones de foco para campos
            animaciones.configurarAnimacionesFoco(txtNombreCuenta, "#FF6B6B", "#96CEB4");
            animaciones.configurarAnimacionesFoco(txtNombrePersona, "#FF6B6B", "#96CEB4");
            
            // Configurar hover para todos los botones en la ventana
            animaciones.configurarHoverParaTodosLosBotones(root);           
            
        } catch (Exception e) {
            System.err.println("Error configurando animaciones: " + e.getMessage());
        }
    }
    
    
    private void actualizarCellFactory() {
        boolean esProporcional = radioProporcional.isSelected();
        listaPersonas.setCellFactory(param -> new PersonaListCell(esProporcional, this));
    }
    
    public void eliminarPersona(String persona) {
        if (personasObservableList.contains(persona)) {
            // Mostrar confirmación
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Eliminar persona");
            alert.setHeaderText("¿Eliminar a " + persona + " de la cuenta?");
            alert.setContentText("Esta acción no se puede deshacer.");
            animaciones.animarAlerta(alert);
            
            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    personasObservableList.remove(persona);
                    porcentajesMap.remove(persona);
                    actualizarTotalPorcentaje();
                    animaciones.animarPulsacionSutil(listaPersonas);
                    
                    // Si quedan menos de 2 personas, desactivar botón crear cuenta
                    if (personasObservableList.size() < 2) {
                        mostrarAlerta("Advertencia", 
                            "Debe haber al menos 2 personas en la cuenta", 
                            Alert.AlertType.WARNING);
                    }
                }
            });
        }
    }
    
    public void actualizarPorcentaje(String persona, double porcentaje) {
        if (personasObservableList.contains(persona)) {
            porcentajesMap.put(persona, porcentaje);
            actualizarTotalPorcentaje();
        }
    }
    
    public Double getPorcentaje(String persona) {
        return porcentajesMap.get(persona);
    }
    
    private void actualizarTotalPorcentaje() {
        if (!radioProporcional.isSelected()) return;
        
        double total = porcentajesMap.values().stream()
            .mapToDouble(Double::doubleValue)
            .sum();
        
        lblTotalPorcentaje.setText(String.format("Total: %.1f%%", total));
        
        // Cambiar color según si suma 100%
        if (Math.abs(total - 100.0) < 0.1) {
            lblTotalPorcentaje.setStyle("-fx-text-fill: #4CAF50; -fx-font-weight: bold;");
        } else {
            lblTotalPorcentaje.setStyle("-fx-text-fill: #f44336; -fx-font-weight: bold;");
        }
    }
    
    @FXML
    private void agregarPersona() {
        String nombre = txtNombrePersona.getText().trim();
        
        if (nombre.isEmpty()) {
            mostrarAlerta("Error", "Ingresa un nombre para la persona", Alert.AlertType.ERROR);
            animaciones.animarShake(txtNombrePersona);
            return;
        }
        
        if (personasObservableList.contains(nombre)) {
            mostrarAlerta("Error", "Esta persona ya está en la lista", Alert.AlertType.ERROR);
            animaciones.animarShake(txtNombrePersona);
            return;
        }
        
        personasObservableList.add(nombre);
        txtNombrePersona.clear();
        
        if (radioProporcional.isSelected()) {
            porcentajesMap.put(nombre, 0.0);
            actualizarTotalPorcentaje();
        }
        
        animaciones.animarPulsacionSutil(listaPersonas);
        
        // Actualizar la lista
        listaPersonas.refresh();
        
        // Enfocar el campo de texto para siguiente persona
        txtNombrePersona.requestFocus();
    }
    
    @FXML
    private void crearCuenta() {
        try {
            // Validar nombre de cuenta
            String nombreCuenta = txtNombreCuenta.getText().trim();
            if (nombreCuenta.isEmpty()) {
                mostrarAlerta("Error", "Ingresa un nombre para la cuenta", Alert.AlertType.ERROR);
                animaciones.animarShake(txtNombreCuenta);
                return;
            }
            
            // Validar que hay al menos 2 personas
            if (personasObservableList.size() < 2) {
                mostrarAlerta("Error", "Debe haber al menos 2 personas en la cuenta", Alert.AlertType.ERROR);
                animaciones.animarShake(listaPersonas);
                return;
            }
            
            RadioButton selectedRadio = (RadioButton) toggleGroupTipoCuenta.getSelectedToggle();
            String tipo = (String) selectedRadio.getUserData();
            
            boolean exito = false;
            
            if ("EQUITATIVA".equals(tipo)) {
                // Crear cuenta equitativa
                exito = controlador.crearCuentaEquitativa(nombreCuenta, 
                    new ArrayList<>(personasObservableList)) != null;
                
                if (exito) {
                    mostrarAlerta("Éxito", 
                        String.format("Cuenta equitativa '%s' creada con %d personas", 
                            nombreCuenta, personasObservableList.size()), 
                        Alert.AlertType.INFORMATION);
                }
                
            } else if ("PROPORCIONAL".equals(tipo)) {
                // Validar porcentajes
                double total = porcentajesMap.values().stream().mapToDouble(Double::doubleValue).sum();
                if (Math.abs(total - 100.0) > 0.1) {
                    mostrarAlerta("Error", 
                        String.format("Los porcentajes deben sumar 100%%. Actual: %.1f%%", total), 
                        Alert.AlertType.ERROR);
                    return;
                }
                
                // Verificar que todas las personas tengan porcentaje
                for (String persona : personasObservableList) {
                    if (!porcentajesMap.containsKey(persona) || porcentajesMap.get(persona) == 0.0) {
                        mostrarAlerta("Error", 
                            String.format("Debes asignar un porcentaje a %s", persona), 
                            Alert.AlertType.ERROR);
                        animaciones.animarShake(panelPorcentajes);
                        return;
                    }
                }
                
                // Crear cuenta proporcional
                exito = controlador.crearCuentaProporcional(nombreCuenta, porcentajesMap) != null;
                
                if (exito) {
                    mostrarAlerta("Éxito", 
                        String.format("Cuenta proporcional '%s' creada con %d personas", 
                            nombreCuenta, personasObservableList.size()), 
                        Alert.AlertType.INFORMATION);
                }
            }
            
            if (exito) {
            	 Node root = txtNombreCuenta.getScene().getRoot();
                 animaciones.animarSalida(root, () -> {
                     cerrarVentana();
                 });
            } else {
                mostrarAlerta("Error", "No se pudo crear la cuenta", Alert.AlertType.ERROR);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "Ocurrió un error al crear la cuenta: " + e.getMessage(), 
                Alert.AlertType.ERROR);
        }
    }
    
    @FXML
    private void cancelar() {
        try {
            // Animación de salida antes de cerrar
            Node root = txtNombreCuenta.getScene().getRoot();
            animaciones.animarSalida(root, () -> {
                cerrarVentana();
            });
        } catch (Exception e) {
            cerrarVentana();
        }
    }
    private void cerrarVentana() {
        Stage stage = (Stage) txtNombreCuenta.getScene().getWindow();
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