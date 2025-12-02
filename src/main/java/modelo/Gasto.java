package modelo;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Gasto {
    private double cantidad;
    private Categoria categoria;
    private String descripcion;
    private LocalDate fecha;
    private Persona pagador; // Nueva: quién pagó este gasto
    private CuentaGasto cuenta; // Nueva: a qué cuenta pertenece (null si es gasto personal)
    
    public Gasto(double cantidad, Categoria categoria, String descripcion) {
        this.cantidad = cantidad;
        this.categoria = categoria;
        this.descripcion = descripcion;
        this.fecha = LocalDate.now();
        this.pagador = null;
        this.cuenta = null;
    }
    
	 // Constructor para gasto con fecha específica
    public Gasto(double cantidad, LocalDate fecha, Categoria categoria, String descripcion) {
        super();
        this.cantidad = cantidad;
        this.fecha = fecha;
        this.categoria = categoria;
        this.descripcion = descripcion;
        this.pagador = null;
        this.cuenta = null;
    }
    
    // Constructor para gastos en cuenta compartida
    public Gasto(double cantidad, Categoria categoria, String descripcion, Persona pagador, CuentaGasto cuenta) {
        this(cantidad, categoria, descripcion);
        this.pagador = pagador;
        this.cuenta = cuenta;
    }
    
    // Getters y setters
    public double getCantidad() {
        return cantidad;
    }
    
    public void setCantidad(double cantidad) {
        this.cantidad = cantidad;
    }
    
    public Categoria getCategoria() {
        return categoria;
    }
    
    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
    
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    
    public LocalDate getFecha() {
        return fecha;
    }
    
    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }
    
    public int getMes() {
        return fecha.getMonthValue();
    }
    
    public int getAnio() {
        return fecha.getYear();
    }
    
    public String getFechaFormateada() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return fecha.format(formatter);
    }
    
    public Persona getPagador() {
        return pagador;
    }
    
    public void setPagador(Persona pagador) {
        this.pagador = pagador;
    }
    
    public CuentaGasto getCuenta() {
        return cuenta;
    }
    
    public void setCuenta(CuentaGasto cuenta) {
        this.cuenta = cuenta;
    }
    
    public boolean esGastoCompartido() {
        return cuenta != null;
    }
    
    public String getInfoCompleta() {
        String info = String.format("%.2f€ - %s - %s", cantidad, categoria.getNombre(), descripcion);
        if (esGastoCompartido()) {
            info += String.format(" (Compartido: %s, Pagado por: %s)", 
                cuenta.getNombre(), pagador != null ? pagador.getNombre() : "Desconocido");
        }
        return info;
    }
}