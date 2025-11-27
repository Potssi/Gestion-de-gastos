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


	public Tipo getTipo() {
		return tipo;
	}


	public void setTipo(Tipo tipo) {
		this.tipo = tipo;
	}


	public double getLimite() {
		return limite;
	}


	public void setLimite(double limite) {
		this.limite = limite;
	}


	public Categoria getCategoria() {
		return categoria;
	}


	public void setCategoria(Categoria categoria) {
		this.categoria = categoria;
	}


	public boolean isActiva() {
		return activa;
	}


	public void setActiva(boolean activa) {
		this.activa = true;
	}
	
	public void setNoActiva(boolean activa) {
		this.activa = false;
	}
	
	
	
	

}
