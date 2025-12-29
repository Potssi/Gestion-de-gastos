// modelo/CuentaProporcional.java (CORREGIDO)
package modelo;

import java.util.HashMap;
import java.util.Map;
import java.util.LinkedList;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

public class CuentaProporcional extends CuentaGasto {
    
    // Usar Map<Integer, Double> en lugar de Map<Persona, Double>
    private Map<Integer, Double> porcentajesPorPersonaId;
    
    // Constructor vacío para Jackson
    public CuentaProporcional() {
        super();
        this.porcentajesPorPersonaId = new HashMap<>();
    }
    
    @JsonCreator
    public CuentaProporcional(@JsonProperty("nombre") String nombre) {
        super(nombre);
        this.porcentajesPorPersonaId = new HashMap<>();
    }
    
    @JsonProperty("tipo")
    @Override
    public String getTipo() {
        return "PROPORCIONAL";
    }
    
    // Serializar como Map<Integer, Double>
    @JsonProperty("porcentajes")
    public Map<Integer, Double> getPorcentajesPorPersonaId() {
        return new HashMap<>(porcentajesPorPersonaId);
    }
    
    public void setPorcentajesPorPersonaId(Map<Integer, Double> porcentajes) {
        this.porcentajesPorPersonaId = new HashMap<>(porcentajes);
    }
    
    // Método para establecer porcentajes usando Map<Persona, Double> (para el controlador)
    @JsonIgnore
    public boolean establecerPorcentajes(Map<Persona, Double> nuevosPorcentajes) {
        // Convertir Map<Persona, Double> a Map<Integer, Double>
        Map<Integer, Double> porcentajesPorId = new HashMap<>();
        
        for (Map.Entry<Persona, Double> entry : nuevosPorcentajes.entrySet()) {
            porcentajesPorId.put(entry.getKey().getId(), entry.getValue());
        }
        
        return establecerPorcentajesPorPersonaId(porcentajesPorId);
    }
    
    // Método interno para validar y establecer porcentajes por ID
    private boolean establecerPorcentajesPorPersonaId(Map<Integer, Double> nuevosPorcentajes) {
        double suma = nuevosPorcentajes.values().stream().mapToDouble(Double::doubleValue).sum();
        
        if (Math.abs(suma - 100.0) < 0.01) { // Tolerancia para decimales
            this.porcentajesPorPersonaId = new HashMap<>(nuevosPorcentajes);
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
            porcentajesPorPersonaId.put(persona.getId(), porcentajeEquitativo);
        }
    }
    
    @Override
    public void agregarGasto(Gasto gasto, Persona pagador) {
        // Agregar el gasto a la lista
        getGastos().add(gasto);
        
        // Calcular la parte que corresponde a cada persona según sus porcentajes
        double cantidad = gasto.getCantidad();
        
        for (Persona persona : getPersonas()) {
            double porcentaje = porcentajesPorPersonaId.getOrDefault(persona.getId(), 0.0);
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
        for (Gasto gasto : getGastos()) {
            // Esto debería manejarse en el controlador
            // recuperando quién pagó cada gasto
        }
    }
    
    // Método para obtener porcentaje de una persona específica
    @JsonIgnore
    public double getPorcentajeDePersona(Persona persona) {
        return porcentajesPorPersonaId.getOrDefault(persona.getId(), 0.0);
    }
    
    // Método para obtener porcentaje por ID
    @JsonIgnore
    public double getPorcentajePorId(int personaId) {
        return porcentajesPorPersonaId.getOrDefault(personaId, 0.0);
    }
    
    @JsonIgnore
    public String getInformacionDistribucion() {
        StringBuilder sb = new StringBuilder();
        sb.append("Distribución proporcional:\n");
        
        for (Persona persona : getPersonas()) {
            double porcentaje = porcentajesPorPersonaId.getOrDefault(persona.getId(), 0.0);
            sb.append(String.format("- %s: %.1f%%\n", persona.getNombre(), porcentaje));
        }
        return sb.toString();
    }
    
    @JsonIgnore
    public boolean validarPorcentajes() {
        double suma = porcentajesPorPersonaId.values().stream().mapToDouble(Double::doubleValue).sum();
        return Math.abs(suma - 100.0) < 0.01;
    }
    
    // Añade @JsonIgnore a los getters que no deben serializarse
    @JsonIgnore
    public Map<Persona, Double> getPorcentajes() {
        // Convertir Map<Integer, Double> a Map<Persona, Double> para uso interno
        Map<Persona, Double> resultado = new HashMap<>();
        
        for (Persona persona : getPersonas()) {
            Double porcentaje = porcentajesPorPersonaId.get(persona.getId());
            if (porcentaje != null) {
                resultado.put(persona, porcentaje);
            }
        }
        
        return resultado;
    }
    
    // Método auxiliar para debug
    @JsonIgnore
    public String getInfoDebug() {
        return String.format("Cuenta Proporcional: %s, %d personas, %d porcentajes", 
            getNombre(), getPersonas().size(), porcentajesPorPersonaId.size());
    }
}