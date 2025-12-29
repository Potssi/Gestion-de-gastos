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
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import modelo.Categoria;
import modelo.Gasto;

import java.util.*;
import java.util.stream.Collectors;

public class VentanaPrincipal {
    
    @FXML
    private Label lblBienvenida;
    
    @FXML
    private ListView<Gasto> listaGastos;
    
    @FXML
    private ComboBox<String> comboFiltroCategorias;
    
    @FXML
    private Label lblTotal;
    
    @FXML
    private VBox vboxMeses;
    
    @FXML
    private Button btnNotificaciones;
    
    @FXML
    private Button btnInsertarGasto;
    
    @FXML
    private Button btnEstadisticas;
    
    @FXML
    private MenuButton menuMasOpciones;
    
    private Controlador controlador;
    private ControladorAnimaciones animaciones;
    private ObservableList<Gasto> gastosObservableList;
    private List<CheckBox> checkBoxMeses;
    private Set<Integer> mesesSeleccionados;
    
    @FXML
    private void initialize() {
        try {
            controlador = Controlador.getInstancia();
            animaciones = ControladorAnimaciones.getInstancia();
            gastosObservableList = FXCollections.observableArrayList();
            listaGastos.setItems(gastosObservableList);
            checkBoxMeses = new ArrayList<>();
            mesesSeleccionados = new HashSet<>();
            
            // Configurar la celda personalizada
            listaGastos.setCellFactory(param -> new GastoListCell(this));
            
            // Mostrar el nombre del usuario actual
            if (controlador.getUsuarioActual() != null) {
                lblBienvenida.setText("¡Bienvenido " + controlador.getUsuarioActual().getNombre() + "!");
            }
            
            // Configurar filtros
            configurarFiltros();
            
            // Mostrar todos los gastos inicialmente
            mostrarTodosLosGastos();
            
            // Actualizar notificaciones
            actualizarContadorNotificaciones();
            
            // Verificar alertas al iniciar
            verificarAlertasInicial();
            
            // Configurar animaciones cuando la UI esté lista
            Platform.runLater(() -> {
                configurarAnimaciones();
            });
          
            
        } catch (Exception e) {
            System.err.println("Error en initialize de VentanaPrincipal: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void configurarAnimaciones() {
        try {
            // Animación de entrada para el título
            animaciones.animarEntrada(lblBienvenida);
            
            // Efectos hover para botones principales
            animaciones.aplicarEfectoHoverBoton(btnInsertarGasto);
            animaciones.aplicarEfectoHoverBoton(btnEstadisticas);
            animaciones.aplicarEfectoHoverBoton(btnNotificaciones);
            animaciones.aplicarEfectoHoverMenuButton(menuMasOpciones);
            
            // Configurar hover para todos los botones en la ventana
            Node root = lblBienvenida.getScene().getRoot();
            animaciones.configurarHoverParaTodosLosBotones(root);
            
            // Animación para el total cuando cambia
            lblTotal.textProperty().addListener((obs, oldVal, newVal) -> {
                if (oldVal != null && newVal != null && !oldVal.equals(newVal)) {
                    animaciones.animarPulsacion(lblTotal);
                }
            });
            
            // Animación de notificaciones cuando cambian
            btnNotificaciones.textProperty().addListener((obs, oldVal, newVal) -> {
                if (oldVal != null && newVal != null && !oldVal.equals(newVal)) {
                    animaciones.animarPulsacionSutil(btnNotificaciones);
                }
            });
            
        } catch (Exception e) {
            System.err.println("Error configurando animaciones: " + e.getMessage());
        }
    }
    

    
    /////////////////////////////////////////////////////FILTROS////////////////////////////////
    private void configurarFiltros() {
        // Configurar categorías
        configurarFiltroCategorias();
        
        // Configurar meses
        configurarFiltroMeses();
    }
    
    private void configurarFiltroCategorias() {
        ObservableList<String> categorias = FXCollections.observableArrayList();
        categorias.add("Todas las categorías"); // Opción por defecto
        
        // Añadir categorías desde el controlador
        for (Categoria categoria : controlador.getCategorias()) {
        	categorias.add(categoria.getNombre());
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
        comboFiltroCategorias.setValue("Todas las categorías");
    }
    
    private void configurarFiltroMeses() {
        vboxMeses.getChildren().clear();
        checkBoxMeses.clear();
        
        String[] nombresMeses = {
            "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
            "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
        };
        
        HBox filaActual = new HBox(10);
        
        for (int i = 0; i < nombresMeses.length; i++) {
            CheckBox checkBox = new CheckBox(nombresMeses[i]);
            checkBox.setStyle("-fx-font-family: 'Monospaced Regular'; -fx-font-size: 12px;");
            checkBox.setUserData(i + 1); // Guardar número del mes (1-12)
            
            final int mes = i + 1;
            checkBox.selectedProperty().addListener((observable, oldValue, newValue) -> {
                if (newValue) {
                    mesesSeleccionados.add(mes);
                } else {
                    mesesSeleccionados.remove(mes);
                }
            });
            
            checkBoxMeses.add(checkBox);
            
            // Organizar en filas de 4 meses
            if (i % 6 == 0 && i != 0) {
                vboxMeses.getChildren().add(filaActual);
                filaActual = new HBox(10);
            }
            filaActual.getChildren().add(checkBox);
        }
        
        // Añadir la última fila si tiene elementos
        if (!filaActual.getChildren().isEmpty()) {
            vboxMeses.getChildren().add(filaActual);
        }
    }
    
    @FXML
    private void aplicarFiltros() {
        List<Gasto> gastosFiltrados = controlador.getGastos();
        
        // Aplicar filtro de categorías
        String categoriaSeleccionada = comboFiltroCategorias.getValue();
        if (categoriaSeleccionada != null && !"Todas las categorías".equals(categoriaSeleccionada)) {
            gastosFiltrados = gastosFiltrados.stream()
                .filter(gasto -> gasto.getCategoria().getNombre().equals(categoriaSeleccionada))
                .collect(Collectors.toList());
        }
        
        // Aplicar filtro de meses (si hay meses seleccionados)
        if (!mesesSeleccionados.isEmpty()) {
            gastosFiltrados = gastosFiltrados.stream()
                .filter(gasto -> mesesSeleccionados.contains(gasto.getMes()))
                .collect(Collectors.toList());
        }
        
        actualizarListaGastos(gastosFiltrados);
    }
    
    @FXML
    private void limpiarFiltros() {
        // Limpiar selección de categorías
        comboFiltroCategorias.setValue("Todas las categorías");
        
        // Limpiar selección de meses
        for (CheckBox checkBox : checkBoxMeses) {
            checkBox.setSelected(false);
        }
        mesesSeleccionados.clear();
        
        // Mostrar todos los gastos
        mostrarTodosLosGastos();
    }
    
    /////////////////////////////////////GASTOS/////////////////////////////////////////
    
    @FXML
    private void mostrarTodosLosGastos() {
        actualizarListaGastos(controlador.getGastos());
    }
    
    private void actualizarListaGastos(List<Gasto> gastos) {
        gastosObservableList.setAll(gastos);
        calcularTotal();
        
        // Mostrar mensaje si no hay gastos
        if (gastos.isEmpty()) {
            mostrarAlerta("Información", "No hay gastos que coincidan con los filtros aplicados.", Alert.AlertType.INFORMATION);
        }
    }
    
    private void calcularTotal() {
        double total = gastosObservableList.stream()
            .mapToDouble(Gasto::getCantidad)
            .sum();
        lblTotal.setText(String.format("Total: %.2f€", total));
    }
    
    // Método para editar gasto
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
            aplicarFiltros(); // Reaplicar filtros para mantener la vista consistente
            
            // Verificar alertas después de añadir gasto
            controlador.verificarAlertas();
            
            // Actualizar contador de notificaciones
            actualizarContadorNotificaciones();
            
            
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo abrir la ventana de edición", Alert.AlertType.ERROR);
        }
    }
    
    // Método para borrar gasto
    public void borrarGasto(Gasto gasto) {
        // Mostrar confirmación antes de borrar
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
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
                    mostrarAlerta("Éxito", "Gasto borrado correctamente", Alert.AlertType.INFORMATION);
                    aplicarFiltros(); // Reaplicar filtros para actualizar la vista
                    
                    // Verificar alertas después de añadir gasto
                    controlador.verificarAlertas();
                    
                    // Actualizar contador de notificaciones
                    actualizarContadorNotificaciones();
                    
                } else {
                    mostrarAlerta("Error", "No se pudo borrar el gasto", Alert.AlertType.ERROR);
                }
            }
        });
    }
    
    ////////////////////////////////////////INSERTAR GASTO////////////////////////////////////
    
    @FXML
    private void abrirInsertarGasto() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/VentanaInsertarGasto.fxml"));
            Parent root = loader.load();
            
            Stage stage = new Stage();
            stage.setTitle("Insertar Nuevo Gasto");
            stage.setScene(new Scene(root));
            animaciones.animarEntrada(root);
            stage.showAndWait();
            
            // Actualizar después de insertar
            aplicarFiltros(); // Reaplicar filtros
            configurarFiltroCategorias(); // Por si se añadió una nueva categoría
            
            // Verificar alertas después de añadir gasto
            controlador.verificarAlertas();
            
            // Actualizar contador de notificaciones
            actualizarContadorNotificaciones();
            
            // Mostrar alerta informativa si se generaron notificaciones
            int nuevasNotificaciones = controlador.getNotificacionesNoLeidas().size();
            if (nuevasNotificaciones > 0) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Alerta Verificada");
                alert.setHeaderText("Se han verificado las alertas");
                alert.setContentText("Se han generado " + nuevasNotificaciones + " notificación(es) nueva(s).");
                alert.showAndWait();
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo abrir la ventana de nuevo gasto", Alert.AlertType.ERROR);
        }
    }
    
    /////////////////////////////ESTADISTICAS///////////////////////////////////
    
    @FXML
    private void verEstadisticas() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/VentanaEstadisticas.fxml"));
            Parent root = loader.load();
            
            Stage stage = new Stage();
            stage.setTitle("Estadísticas de Gastos");
            stage.setScene(new Scene(root, 700, 600));
            stage.show();
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo abrir la ventana de estadísticas", Alert.AlertType.ERROR);
        }
    }
    
    ///////////////////////////////////////CATEGORIAS//////////////////////////////////
    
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
            configurarFiltroCategorias();
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo abrir la ventana de crear categoría", Alert.AlertType.ERROR);
        }
    }
    
    
    ///////////////////////////NOTIFICACIONES///////////////////////////////

    private void actualizarContadorNotificaciones() {
        int noLeidas = controlador.getNotificacionesNoLeidas().size();
        btnNotificaciones.setText("Notificaciones (" + noLeidas + ")");
        
        // Cambiar color si hay notificaciones no leídas
        if (noLeidas > 0) {
            btnNotificaciones.setStyle("-fx-background-color: #FF6B6B; -fx-text-fill: white; -fx-font-family: 'Monospaced';");
            
            // Mostrar alerta informativa si hay nuevas notificaciones
            
        } else {
            btnNotificaciones.setStyle("-fx-background-color: #2D8BA1; -fx-text-fill: white; -fx-font-family: 'Monospaced';");
        }
    }
    

    @FXML
    private void abrirNotificaciones() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/VentanaNotificaciones.fxml"));
            Parent root = loader.load();
            
            Stage stage = new Stage();
            stage.setTitle("Notificaciones");
            stage.setScene(new Scene(root, 650, 500));
            stage.show();
            
            // Cuando se cierre la ventana, actualizar el contador
            stage.setOnHidden(e -> actualizarContadorNotificaciones());
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo abrir la ventana de notificaciones", Alert.AlertType.ERROR);
        }
    }
    
    //////////////////////////////ALERTAS///////////////////////////////////

    @FXML
    private void abrirGestionAlertas() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/VentanaGestionAlertas.fxml"));
            Parent root = loader.load();
            
            Stage stage = new Stage();
            stage.setTitle("Gestión de Alertas");
            stage.setScene(new Scene(root, 500, 600));
            stage.show();
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo abrir la ventana de gestión de alertas", Alert.AlertType.ERROR);
        }
    }
    
    private void verificarAlertasInicial() {
        controlador.verificarAlertas();
        actualizarContadorNotificaciones();
    }
    //////////////////////////////////////CUENTAS////////////////////////////////////////////////
    @FXML
    private void abrirGestionCuentas() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/VentanaGestionCuentas.fxml"));
            Parent root = loader.load();
            
            Stage stage = new Stage();
            stage.setTitle("Gestión de Cuentas Compartidas");
            stage.setScene(new Scene(root, 650, 750));
            stage.show();
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo abrir la ventana de gestión de cuentas", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void abrirCrearCuenta() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/VentanaCrearCuenta.fxml"));
            Parent root = loader.load();
            
            Stage stage = new Stage();
            stage.setTitle("Crear Cuenta Compartida");
            stage.setScene(new Scene(root, 550, 650));
            stage.show();
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo abrir la ventana para crear cuenta", Alert.AlertType.ERROR);
        }
    }
    
    
    //////////////////////////////////////////CERRAR SESION/////////////////////////////////////////
    
    @FXML
    private void cerrarSesion() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Cerrar Sesión");
        alert.setHeaderText("¿Estás seguro de que quieres cerrar sesión?");
        
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    Stage stage = (Stage) lblBienvenida.getScene().getWindow();
                    stage.close();
                    
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/VentanaLogin.fxml"));
                    Parent root = loader.load();
                    
                    Stage loginStage = new Stage();
                    loginStage.setTitle("Login - Gestor de Gastos");
                    loginStage.setScene(new Scene(root));
                    loginStage.show();
                    
                } catch (Exception e) {
                    e.printStackTrace();
                    mostrarAlerta("Error", "No se pudo cerrar sesión correctamente", Alert.AlertType.ERROR);
                }
            }
        });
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