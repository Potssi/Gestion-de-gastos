package modelo;

public class Alerta {
	
	private Tipo tipo;
	private double limite;
	private Categoria categoria;  //es opcional
	private boolean activa;
	
	
	public Alerta(Tipo tipo, double limite, Categoria categoria) {
		super();
		this.tipo = tipo;
		this.limite = limite;
		this.categoria = categoria;
		this.activa = true;
	}
	
	
	

}
