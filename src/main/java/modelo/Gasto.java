package modelo;

import java.time.LocalDate;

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
	
	

}
