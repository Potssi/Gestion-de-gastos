package modelo;

import java.util.HashMap;
import java.util.Map;
import java.util.LinkedList;

public class CuentaProporcional extends CuentaGasto {
    
    private Map<Persona, Double> porcentajes; // Porcentaje que asume cada persona
    
    public CuentaProporcional(String nombre) {
        super(nombre);
        this.porcentajes = new HashMap<>();
    }
    
    // Método para establecer porcentajes (debe sumar 100%)
    public boolean establecerPorcentajes(Map<Persona, Double> nuevosPorcentajes) {
        double suma = nuevosPorcentajes.values().stream().mapToDouble(Double::doubleValue).sum();
        
        if (Math.abs(suma - 100.0) < 0.01) { // Tolerancia para decimales
            this.porcentajes = new HashMap<>(nuevosPorcentajes);
            return true;
        }
        return false;
    }
    
    @Override
    public void agregarPersona(Persona persona) {
        super.agregarPersona(persona);
        // Por defecto, porcentaje equitativo
        if (getPersonas().size() > 0) {
            double porcentajeEquitativo = 100.0 / getPersonas().size();
            porcentajes.put(persona, porcentajeEquitativo);
        }
    }
    
    @Override
    public void agregarGasto(Gasto gasto, Persona pagador) {
        // Agregar el gasto a la lista
        getGastos().add(gasto);
        
        // Calcular la parte que corresponde a cada persona según sus porcentajes
        double cantidad = gasto.getCantidad();
        
        for (Persona persona : getPersonas()) {
            double porcentaje = porcentajes.getOrDefault(persona, 0.0);
            double partePersona = cantidad * (porcentaje / 100.0);
            
            if (persona.equals(pagador)) {
                // El pagador recibe dinero (los demás le deben)
                persona.setSaldo(persona.getSaldo() + (cantidad - partePersona));
            } else {
                // Los demás deben dinero
                persona.setSaldo(persona.getSaldo() - partePersona);
            }
        }
    }
    
    @Override
    public void calcularSaldos() {
        // Reiniciar saldos
        for (Persona persona : getPersonas()) {
            persona.setSaldo(0.0);
        }
        
        // Recalcular todos los gastos
        // Similar a agregarGasto pero para todos los gastos existentes
        // Necesitamos guardar quién pagó cada gasto (lo manejaremos en Controlador)
    }
    
    @Override
    public String getTipo() {
        return "Proporcional";
    }
    
    public Map<Persona, Double> getPorcentajes() {
        return new HashMap<>(porcentajes);
    }
    
    public String getInformacionDistribucion() {
        StringBuilder sb = new StringBuilder();
        sb.append("Distribución proporcional:\n");
        for (Map.Entry<Persona, Double> entry : porcentajes.entrySet()) {
            sb.append(String.format("- %s: %.1f%%\n", entry.getKey().getNombre(), entry.getValue()));
        }
        return sb.toString();
    }
    
    public boolean validarPorcentajes() {
        double suma = porcentajes.values().stream().mapToDouble(Double::doubleValue).sum();
        return Math.abs(suma - 100.0) < 0.01;
    }
}