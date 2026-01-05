package vista;

import controlador.Controlador;
import controlador.ControladorAnimaciones;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import modelo.Gasto;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class VentanaEstadisticas {

    @FXML
    private BarChart<String, Number> barChart;
    
    @FXML
    private PieChart pieChart;
    
    @FXML
    private Label lblTotalGastos;
    
    @FXML
    private Label lblCategoriaMayor;
    
    @FXML
    private Label lblPromedioGasto;
    
    @FXML
    private ToggleButton toggleBarras;
    
    @FXML
    private ToggleButton toggleCircular;
    
    @FXML
    private StackPane stackPaneGraficos;
    
    @FXML
    private Button btnVolver;

    private Controlador controlador;
    private ControladorAnimaciones animaciones;
    private Map<String, Double> gastosPorCategoria;
    private ToggleGroup toggleGroupGraficos;

    @FXML
    private void initialize() {
        controlador = Controlador.getInstancia();
        animaciones = ControladorAnimaciones.getInstancia();
        gastosPorCategoria = new HashMap<>();
        
        // Configurar animaciones cuando la UI esté lista
        Platform.runLater(() -> {
            configurarAnimaciones();
        });
        
        // Configurar el ToggleGroup
        toggleGroupGraficos = new ToggleGroup();
        toggleBarras.setToggleGroup(toggleGroupGraficos);
        toggleCircular.setToggleGroup(toggleGroupGraficos);
        toggleBarras.setSelected(true); // Seleccionar barras por defecto
        
        // Calcular estadísticas
        calcularEstadisticas();
        
        // Configurar gráficos
        configurarGraficos();
    }
    
    private void configurarAnimaciones() {
        try {
            // Animación de entrada para toda la ventana
            Node root = stackPaneGraficos.getScene().getRoot();
            animaciones.animarEntrada(root);
            
            // Efectos hover para botones y toggles
            animaciones.aplicarEfectoHoverBoton(btnVolver);
            
            // Los ToggleButton no son Button regulares, necesitan configuración especial
            configurarEfectoHoverToggleButton(toggleBarras);
            configurarEfectoHoverToggleButton(toggleCircular);
            
        } catch (Exception e) {
            System.err.println("Error configurando animaciones: " + e.getMessage());
        }
    }
    
    private void configurarEfectoHoverToggleButton(ToggleButton toggleButton) {
        if (toggleButton == null) return;
        
        try {
            toggleButton.setOnMouseEntered(e -> {
                if (!toggleButton.isSelected()) {
                    toggleButton.setStyle("-fx-background-color: #4ECDC4; -fx-text-fill: white; -fx-background-radius: 6; -fx-cursor: hand;");
                }
            });
            
            toggleButton.setOnMouseExited(e -> {
                if (!toggleButton.isSelected()) {
                    toggleButton.setStyle("-fx-background-color: #45B7D1; -fx-text-fill: white; -fx-background-radius: 6; -fx-cursor: hand;");
                }
            });
            
            // Cuando se selecciona, mantener color diferente
            toggleButton.selectedProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal) {
                    toggleButton.setStyle("-fx-background-color: #FF6B6B; -fx-text-fill: white; -fx-background-radius: 6; -fx-cursor: hand;");
                } else {
                    toggleButton.setStyle("-fx-background-color: #45B7D1; -fx-text-fill: white; -fx-background-radius: 6; -fx-cursor: hand;");
                }
            });
            
        } catch (Exception e) {
            System.err.println("Error configurando efecto hover para ToggleButton: " + e.getMessage());
        }
    }

    private void calcularEstadisticas() {
        List<Gasto> gastos = controlador.getGastos();
        
        // Calcular gastos por categoría y actualizar el mapa existente
        gastosPorCategoria.clear();
        gastos.stream()
            .forEach(gasto -> gastosPorCategoria.merge(
                gasto.getCategoria().getNombre(),
                gasto.getCantidad(),
                Double::sum
            ));
        
        // Calcular total
        double total = gastosPorCategoria.values().stream()
            .mapToDouble(Double::doubleValue)
            .sum();
        
        // Encontrar categoría con mayor gasto
        Optional<Map.Entry<String, Double>> mayorEntry = gastosPorCategoria.entrySet().stream()
            .max(Comparator.comparingDouble(Map.Entry::getValue));
        
        String categoriaMayor = mayorEntry.map(Map.Entry::getKey).orElse("");
        double maxGasto = mayorEntry.map(Map.Entry::getValue).orElse(0.0);
        
        // Calcular promedio
        double promedio = gastosPorCategoria.isEmpty() ? 0 : total / gastosPorCategoria.size();
        
        // Actualizar labels
        lblTotalGastos.setText(String.format("Total gastado: %.2f€", total));
        lblCategoriaMayor.setText(String.format("Categoría con mayor gasto: %s (%.2f€)", 
            categoriaMayor.isEmpty() ? "-" : categoriaMayor, maxGasto));
        lblPromedioGasto.setText(String.format("Promedio por categoría: %.2f€", promedio));
        
        // Animación para las etiquetas cuando se actualizan
        if (total > 0) {
            Platform.runLater(() -> {
                animaciones.animarPulsacionSutil(lblTotalGastos);
                animaciones.animarPulsacionSutil(lblCategoriaMayor);
            });
        }
    }
    private void configurarGraficos() {
        // Configurar gráfico de barras
        configurarGraficoBarras();
        
        // Configurar gráfico circular
        configurarGraficoCircular();
        
        // Ajustar tamaño del StackPane para que ambos gráficos ocupen el mismo espacio
        ajustarTamanioGraficos();
    }

    private void configurarGraficoBarras() {
        barChart.getData().clear();
        barChart.setTitle("Distribución de Gastos por Categoría");
        barChart.setLegendVisible(false);
        
        // Título en Monospaced
        barChart.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 12px; -fx-chart-title-fill: #45B7D1;");
        
        // Aplicar estilo Monospaced a los ejes
        CategoryAxis xAxis = (CategoryAxis) barChart.getXAxis();
        NumberAxis yAxis = (NumberAxis) barChart.getYAxis();
        
        xAxis.setTickLabelFont(javafx.scene.text.Font.font("Monospaced", 12));
        yAxis.setTickLabelFont(javafx.scene.text.Font.font("Monospaced", 12));
        
        // Configurar colores de los ejes
        xAxis.setStyle("-fx-text-fill: #45B7D1; -fx-tick-label-fill: #45B7D1;");
        yAxis.setStyle("-fx-text-fill: #45B7D1; -fx-tick-label-fill: #45B7D1;");
        
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Gastos");
        
        for (Map.Entry<String, Double> entry : gastosPorCategoria.entrySet()) {
            series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }
        
        barChart.getData().add(series);
        
        // Personalizar colores de las barras (manteniendo los colores originales)
        for (int i = 0; i < series.getData().size(); i++) {
            XYChart.Data<String, Number> data = series.getData().get(i);
            if (data.getNode() != null) {
                data.getNode().setStyle("-fx-bar-fill: " + obtenerColor(i) + ";");
            }
        }
    }

    private void configurarGraficoCircular() {
        pieChart.getData().clear();
        pieChart.setTitle("Distribución de Gastos por Categoría");
        pieChart.setLabelsVisible(true);
        pieChart.setLabelLineLength(15);
        
        // Título en Monospaced
        pieChart.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 12px; -fx-chart-title-fill: #45B7D1;");
        
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
        
        for (Map.Entry<String, Double> entry : gastosPorCategoria.entrySet()) {
            PieChart.Data data = new PieChart.Data(
                String.format("%s (%.1f€)", entry.getKey(), entry.getValue()), 
                entry.getValue()
            );
            pieChartData.add(data);
        }
        
        pieChart.setData(pieChartData);
        
        // Personalizar colores (manteniendo los colores originales) y añadir tooltips
        int colorIndex = 0;
        for (PieChart.Data data : pieChartData) {
            final int index = colorIndex;
            
            // Aplicar color cuando el nodo esté disponible
            data.nodeProperty().addListener((obs, oldNode, newNode) -> {
                if (newNode != null) {
                    newNode.setStyle("-fx-pie-color: " + obtenerColor(index) + ";");
                }
            });
            
            // Añadir tooltip
            data.getNode().setOnMouseEntered(event -> {
                double porcentaje = (data.getPieValue() / getTotalGastos()) * 100;
                javafx.scene.control.Tooltip tooltip = new javafx.scene.control.Tooltip(
                    String.format("%s\n%.2f€ (%.1f%%)", 
                        data.getName().split("\\(")[0].trim(),
                        data.getPieValue(),
                        porcentaje)
                );
                tooltip.setFont(Font.font("Monospaced", 12));
                javafx.scene.control.Tooltip.install(data.getNode(), tooltip);
            });
            colorIndex++;
        }
        
        // Asegurar que las etiquetas usen Monospaced
        pieChart.lookupAll(".chart-pie-label").forEach(node -> {
            if (node instanceof javafx.scene.control.Label) {
                ((javafx.scene.control.Label) node).setFont(Font.font("Monospaced", 10));
                ((javafx.scene.control.Label) node).setStyle("-fx-text-fill: #2C3E50;");
            }
        });
    }

    private double getTotalGastos() {
        return gastosPorCategoria.values().stream().mapToDouble(Double::doubleValue).sum();
    }

    private void ajustarTamanioGraficos() {
        // Ajustar ambos gráficos al mismo tamaño que el StackPane
        barChart.prefWidthProperty().bind(stackPaneGraficos.widthProperty().subtract(40));
        barChart.prefHeightProperty().bind(stackPaneGraficos.heightProperty().subtract(40));
        pieChart.prefWidthProperty().bind(stackPaneGraficos.widthProperty().subtract(40));
        pieChart.prefHeightProperty().bind(stackPaneGraficos.heightProperty().subtract(40));
    }

    @FXML
    private void mostrarGraficoBarras() {
        barChart.setVisible(true);
        pieChart.setVisible(false);
        
        // Animación al cambiar gráfico
        if (stackPaneGraficos != null) {
            animaciones.animarPulsacionSutil(stackPaneGraficos);
        }
    }

    @FXML
    private void mostrarGraficoCircular() {
        barChart.setVisible(false);
        pieChart.setVisible(true);
        
        // Animación al cambiar gráfico
        if (stackPaneGraficos != null) {
            animaciones.animarPulsacionSutil(stackPaneGraficos);
        }
    }

    @FXML
    private void volverAPrincipal() {
        try {
            // Animación de salida antes de cerrar
            Node root = stackPaneGraficos.getScene().getRoot();
            animaciones.animarSalida(root, () -> {
                Stage stage = (Stage) barChart.getScene().getWindow();
                stage.close();
            });
            
        } catch (Exception e) {
            //si falla la animación
            Stage stage = (Stage) barChart.getScene().getWindow();
            stage.close();
        }
    }

    private String obtenerColor(int index) {
        // Manteniendo los colores originales del gráfico
        String[] colores = {
            "#FF6B6B", "#4ECDC4", "#45B7D1", "#96CEB4", "#FFEAA7",
            "#DDA0DD", "#98D8C8", "#F7DC6F", "#BB8FCE", "#85C1E9",
            "#F8C471", "#82E0AA", "#F1948A", "#85C1E9", "#D7BDE2"
        };
        return colores[index % colores.length];
    }
}