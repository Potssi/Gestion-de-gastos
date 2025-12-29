package modelo;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Persona {
    
    @JsonProperty("id")
    private int id;
    
    @JsonProperty("nombre")
    private String nombre;
    
    @JsonProperty("saldo")
    private double saldo;
    
    // Constructor vacío necesario para Jackson
    public Persona() {
    }
    
    public Persona(String nombre, double saldo) {
        this.nombre = nombre;
        this.saldo = saldo;
        this.id = 0;
    }
    
    // Getters y Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getSaldo() {
        return saldo;
    }

    public void setSaldo(double saldo) {
        this.saldo = saldo;
    }
    
    // Métodos adicionales
    public void agregarSaldo(double cantidad) {
        this.saldo += cantidad;
    }
    
    public void restarSaldo(double cantidad) {
        this.saldo -= cantidad;
    }
    
    @Override
    public String toString() {
        return String.format("%s (Saldo: %.2f€)", nombre, saldo);
    }
}