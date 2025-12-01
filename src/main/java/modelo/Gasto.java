package modelo;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Gasto {
	
	private double cantidad;
	private LocalDate fecha;
	private Categoria categoria;
	private String descripcion;
	
	public Gasto(double cantidad, Categoria categoria, String descripcion) {
		super();
		this.cantidad = cantidad;
		this.fecha = LocalDate.now();
		this.categoria = categoria;
		this.descripcion = descripcion;
	}

	public double getCantidad() {
		return cantidad;
	}

	public void setCantidad(double cantidad) {
		this.cantidad = cantidad;
	}

	public LocalDate getFecha() {
		return fecha;
	}

	public void setFecha(LocalDate fecha) {
		this.fecha = fecha;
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

	public int getMes() {
	      return fecha.getMonthValue();
	  }
	
	public String getFechaFormateada() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return fecha.format(formatter);
    }
	
	
	
	

}
