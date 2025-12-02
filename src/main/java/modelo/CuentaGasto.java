package modelo;

import java.util.LinkedList;
import java.util.List;

public abstract class CuentaGasto {
    
    private String nombre;
    private LinkedList<Persona> personas;
    private LinkedList<Gasto> gastos;
    
    public CuentaGasto(String nombre) {
        this.nombre = nombre;
        this.personas = new LinkedList<>();
        this.gastos = new LinkedList<>();
    }
    
    // Métodos abstractos que las subclases deben implementar
    public abstract void agregarGasto(Gasto gasto, Persona pagador);
    public abstract void calcularSaldos();
    public abstract String getTipo();
    
    // Métodos concretos
    public void agregarPersona(Persona persona) {
        if (!personas.contains(persona)) {
            personas.add(persona);
        }
    }
    
    public boolean agregarPersonas(List<Persona> nuevasPersonas) {
        // Solo se pueden agregar personas si la cuenta está vacía
        if (personas.isEmpty() && gastos.isEmpty()) {
            personas.addAll(nuevasPersonas);
            return true;
        }
        return false;
    }
    
    public String getNombre() {
        return nombre;
    }
    
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    
    public LinkedList<Persona> getPersonas() {
        return personas;
    }
    
    public LinkedList<Gasto> getGastos() {
        return gastos;
    }
    
    public double getTotalGastado() {
        return gastos.stream()
            .mapToDouble(Gasto::getCantidad)
            .sum();
    }
    
    public Persona getPersonaPorNombre(String nombre) {
        return personas.stream()
            .filter(p -> p.getNombre().equals(nombre))
            .findFirst()
            .orElse(null);
    }
    
    @Override
    public String toString() {
        return nombre + " (" + getTipo() + ") - " + personas.size() + " personas";
    }
}