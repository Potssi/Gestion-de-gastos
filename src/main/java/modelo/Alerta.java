package modelo;

import java.time.LocalDate;

public class Alerta {
	
	private Tipo tipo;
	private double limite;
	private Categoria categoria;  //es opcional
	private boolean activa;
	private LocalDate fechaCreacion;
	
	
	public Alerta(Tipo tipo, double limite, Categoria categoria) {
	      super();
	      this.tipo = tipo;
	      this.limite = limite;
	      this.categoria = categoria;
	      this.activa = true;
	      this.fechaCreacion = LocalDate.now();
	}
	
	public Alerta(Tipo tipo, double limite) {
        this(tipo, limite, null);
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
		this.activa = activa;
	}
	
	public void setNoActiva(boolean activa) {
		this.activa = false;
	}
	
	public LocalDate getFechaCreacion() {
	    return fechaCreacion;
	}
	    
	public String getDescripcion() {
        String desc = String.format("Límite: %.2f€ - %s", limite, tipo.toString());
        if (categoria != null) {
            desc += " - " + categoria.getNombre();
        }
        desc += " - " + (activa ? "ACTIVA" : "INACTIVA");
        return desc;
    }
	
	

}
