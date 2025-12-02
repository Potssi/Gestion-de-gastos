package alerta;

import java.util.List;
import java.util.stream.Collectors;

import modelo.Gasto;

public class EstrategiaPorCategoria implements EstrategiaVerificacionAlerta {
    
    @Override
    public double calcularGasto(List<Gasto> gastos, Alerta alerta) {
        if (alerta.getCategoria() == null) {
            return 0.0;
        }
        
        List<Gasto> gastosFiltrados = gastos.stream()
            .filter(g -> g.getCategoria().equals(alerta.getCategoria()))
            .collect(Collectors.toList());
        
        return gastosFiltrados.stream()
            .mapToDouble(Gasto::getCantidad)
            .sum();
    }
    
    @Override
    public String getDescripcion() {
        return "Por Categoría";
    }
}