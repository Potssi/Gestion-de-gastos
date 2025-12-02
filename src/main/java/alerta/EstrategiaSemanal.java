package alerta;

import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import modelo.Gasto;

public class EstrategiaSemanal implements EstrategiaVerificacionAlerta {
    
    @Override
    public double calcularGasto(List<Gasto> gastos, Alerta alerta) {
        LocalDate hoy = LocalDate.now();
        int semanaActual = hoy.get(WeekFields.of(Locale.getDefault()).weekOfWeekBasedYear());
        int anioActual = hoy.getYear();
        
        List<Gasto> gastosFiltrados = gastos.stream()
            .filter(g -> {
                LocalDate fechaGasto = g.getFecha();
                int semanaGasto = fechaGasto.get(WeekFields.of(Locale.getDefault()).weekOfWeekBasedYear());
                int anioGasto = fechaGasto.getYear();
                return semanaGasto == semanaActual && anioGasto == anioActual;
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
        return "Semanal";
    }
}