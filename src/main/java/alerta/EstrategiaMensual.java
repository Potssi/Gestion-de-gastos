package alerta;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import modelo.Gasto;

public class EstrategiaMensual implements EstrategiaVerificacionAlerta {
    
    @Override
    public double calcularGasto(List<Gasto> gastos, Alerta alerta) {
        LocalDate hoy = LocalDate.now();
        int mesActual = hoy.getMonthValue();
        int anioActual = hoy.getYear();
        
        List<Gasto> gastosFiltrados = gastos.stream()
            .filter(g -> {
                LocalDate fechaGasto = g.getFecha();
                return fechaGasto.getMonthValue() == mesActual && 
                       fechaGasto.getYear() == anioActual;
            })
            .collect(Collectors.toList());
        
        if (alerta.getCategoria() != null) {
            gastosFiltrados = gastosFiltrados.stream()
                .filter(g -> g.getCategoria().equals(alerta.getCategoria()))
                .collect(Collectors.toList());
        }
        
        return gastosFiltrados.stream()
            .mapToDouble(Gasto::getCantidad)
            .sum();
    }
    
    @Override
    public String getDescripcion() {
        return "Mensual";
    }
}