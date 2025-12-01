package vista;

import controlador.Controlador;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.stage.Stage;
import modelo.Gasto;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    private Controlador controlador;
    private Map<String, Double> gastosPorCategoria;
    private ToggleGroup toggleGroupGraficos;

    @FXML
    private void initialize() {
        controlador = Controlador.getInstancia();
        gastosPorCategoria = new HashMap<>();
        
        // Configurar el ToggleGroup programáticamente
        toggleGroupGraficos = new ToggleGroup();
        toggleBarras.setToggleGroup(toggleGroupGraficos);
        toggleCircular.setToggleGroup(toggleGroupGraficos);
        toggleBarras.setSelected(true); // Seleccionar barras por defecto
        
        // Calcular estadísticas
        calcularEstadisticas();
        
        // Configurar gráficos
        configurarGraficos();
    }

    private void calcularEstadisticas() {
        List<Gasto> gastos = controlador.getGastos();
        
        // Calcular gastos por categoría
        for (Gasto gasto : gastos) {
            String categoria = gasto.getCategoria().getNombre();
            double cantidad = gasto.getCantidad();
            
            gastosPorCategoria.put(categoria, 
                gastosPorCategoria.getOrDefault(categoria, 0.0) + cantidad);
        }
        
        // Calcular total
        double total = gastosPorCategoria.values().stream().mapToDouble(Double::doubleValue).sum();
        
        // Encontrar categoría con mayor gasto
        String categoriaMayor = "";
        double maxGasto = 0;
        for (Map.Entry<String, Double> entry : gastosPorCategoria.entrySet()) {
            if (entry.getValue() > maxGasto) {
                maxGasto = entry.getValue();
                categoriaMayor = entry.getKey();
            }
        }
        
        // Calcular promedio
        double promedio = gastosPorCategoria.isEmpty() ? 0 : total / gastosPorCategoria.size();
        
        // Actualizar labels
        lblTotalGastos.setText(String.format("Total gastado: %.2f€", total));
        lblCategoriaMayor.setText(String.format("Categoría con mayor gasto: %s (%.2f€)", 
            categoriaMayor.isEmpty() ? "-" : categoriaMayor, maxGasto));
        lblPromedioGasto.setText(String.format("Promedio por categoría: %.2f€", promedio));
    }

    private void configurarGraficos() {
        // Configurar gráfico de barras
        configurarGraficoBarras();
        
        // Configurar gráfico circular
        configurarGraficoCircular();
    }

    private void configurarGraficoBarras() {
        barChart.getData().clear();
        barChart.setTitle("Distribución de Gastos por Categoría");
        barChart.setLegendVisible(false);
        
        // Aplicar estilo Monospaced a los ejes
        CategoryAxis xAxis = (CategoryAxis) barChart.getXAxis();
        NumberAxis yAxis = (NumberAxis) barChart.getYAxis();
        
        xAxis.setTickLabelFont(javafx.scene.text.Font.font("Monospaced", 12));
        yAxis.setTickLabelFont(javafx.scene.text.Font.font("Monospaced", 12));
        xAxis.setTickLabelFont(javafx.scene.text.Font.font("Monospaced", 12));
        yAxis.setTickLabelFont(javafx.scene.text.Font.font("Monospaced", 12));
        
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Gastos");
        
        for (Map.Entry<String, Double> entry : gastosPorCategoria.entrySet()) {
            series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }
        
        barChart.getData().add(series);
        
        // Personalizar colores de las barras
        for (int i = 0; i < series.getData().size(); i++) {
            XYChart.Data<String, Number> data = series.getData().get(i);
            data.getNode().setStyle("-fx-bar-fill: " + obtenerColor(i) + ";");
        }
    }

    private void configurarGraficoCircular() {
        pieChart.getData().clear();
        pieChart.setTitle("Distribución de Gastos por Categoría");
        pieChart.setLabelsVisible(true);
        
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
        
        for (Map.Entry<String, Double> entry : gastosPorCategoria.entrySet()) {
            pieChartData.add(new PieChart.Data(
                String.format("%s (%.2f€)", entry.getKey(), entry.getValue()), 
                entry.getValue()
            ));
        }
        
        pieChart.setData(pieChartData);
        
        // Personalizar colores
        int colorIndex = 0;
        for (PieChart.Data data : pieChartData) {
            data.getNode().setStyle("-fx-pie-color: " + obtenerColor(colorIndex) + ";");
            colorIndex++;
        }
    }

    @FXML
    private void mostrarGraficoBarras() {
        barChart.setVisible(true);
        pieChart.setVisible(false);
    }

    @FXML
    private void mostrarGraficoCircular() {
        barChart.setVisible(false);
        pieChart.setVisible(true);
    }

    @FXML
    private void volverAPrincipal() {
        Stage stage = (Stage) barChart.getScene().getWindow();
        stage.close();
    }

    private String obtenerColor(int index) {
        String[] colores = {
            "#FF6B6B", "#4ECDC4", "#45B7D1", "#96CEB4", "#FFEAA7",
            "#DDA0DD", "#98D8C8", "#F7DC6F", "#BB8FCE", "#85C1E9",
            "#F8C471", "#82E0AA", "#F1948A", "#85C1E9", "#D7BDE2"
        };
        return colores[index % colores.length];
    }
}