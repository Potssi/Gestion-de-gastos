package modelo;

import java.util.LinkedList;

public class Usuario {
	
	private String nombre;
	private String password;
	private LinkedList<Gasto> gastos;
	private LinkedList<Alerta> alertas;
	private LinkedList<CuentaGasto> cuentas;
	private boolean premium;
	
	public Usuario(String nombre, String password) {
		super();
		this.nombre = nombre;
		this.password = password;
		this.gastos = new LinkedList<Gasto>();
		this.alertas = new LinkedList<Alerta>();
		this.cuentas = new LinkedList<CuentaGasto>();
		this.premium = false;
	}
	
	
	

}
