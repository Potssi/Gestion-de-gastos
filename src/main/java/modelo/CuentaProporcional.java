// modelo/CuentaProporcional.java (CORREGIDO)
package modelo;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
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
        Map<Integer, Double> porcentajesPorId = new HashMap<>();
        
        nuevosPorcentajes.entrySet().stream()
            .forEach(entry -> 
                porcentajesPorId.put(entry.getKey().getId(), entry.getValue())
            );
        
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
        getGastos().add(gasto);
        
        final double cantidad = gasto.getCantidad(); // final para lambda
        
        getPersonas().forEach(persona -> {
            double porcentaje = porcentajesPorPersonaId.getOrDefault(persona.getId(), 0.0);
            double partePersona = cantidad * (porcentaje / 100.0);
            persona.setSaldo(persona.getSaldo() + 
                (persona.equals(pagador) ? cantidad - partePersona : -partePersona));
        });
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
        String lineas = getPersonas().stream()
            .map(persona -> String.format("- %s: %.1f%%", 
                persona.getNombre(), 
                porcentajesPorPersonaId.getOrDefault(persona.getId(), 0.0)))
            .collect(Collectors.joining("\n"));
        
        return "Distribución proporcional:\n" + 
               (lineas.isEmpty() ? "(Sin personas)" : lineas);
    }
    
    @JsonIgnore
    public boolean validarPorcentajes() {
        double suma = porcentajesPorPersonaId.values().stream().mapToDouble(Double::doubleValue).sum();
        return Math.abs(suma - 100.0) < 0.01;
    }
    
    @JsonIgnore
    public Map<Persona, Double> getPorcentajes() {
        return getPersonas().stream()
            .filter(persona -> porcentajesPorPersonaId != null && 
                              porcentajesPorPersonaId.get(persona.getId()) != null)
            .collect(Collectors.toMap(
                persona -> persona,
                persona -> porcentajesPorPersonaId.get(persona.getId())
            ));
    }
    
    // Método auxiliar para debug
    @JsonIgnore
    public String getInfoDebug() {
        return String.format("Cuenta Proporcional: %s, %d personas, %d porcentajes", 
            getNombre(), getPersonas().size(), porcentajesPorPersonaId.size());
    }
}