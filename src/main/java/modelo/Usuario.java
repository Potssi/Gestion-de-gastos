package modelo;

import java.util.LinkedList;
import java.util.List;

import alerta.Alerta;

public class Usuario {
	
	private String nombre;
	private String password;
	private LinkedList<Gasto> gastos;
	private LinkedList<Alerta> alertas;
	private LinkedList<Notificacion> notificaciones;
	private LinkedList<CuentaGasto> cuentas;
	private boolean premium;
	
	public Usuario(String nombre, String password) {
		super();
		this.nombre = nombre;
		this.password = password;
		this.gastos = new LinkedList<Gasto>();
		this.alertas = new LinkedList<Alerta>();
		this.notificaciones = new LinkedList<Notificacion>(); 
		this.cuentas = new LinkedList<CuentaGasto>();
		this.premium = false;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public LinkedList<Gasto> getGastos() {
		return gastos;
	}

	public void setGastos(LinkedList<Gasto> gastos) {
		this.gastos = gastos;
	}

	public LinkedList<Alerta> getAlertas() {
		return alertas;
	}

	public void setAlertas(LinkedList<Alerta> alertas) {
		this.alertas = alertas;
	}

	public LinkedList<CuentaGasto> getCuentas() {
		return cuentas;
	}

	public void setCuentas(LinkedList<CuentaGasto> cuentas) {
		this.cuentas = cuentas;
	}

	public boolean isPremium() {
		return premium;
	}

	public void setPremium(boolean premium) {
		this.premium = true;
	}
	
	public LinkedList<Notificacion> getNotificaciones() {
	   return notificaciones;
	}

	public void setNotificaciones(LinkedList<Notificacion> notificaciones) {
	    this.notificaciones = notificaciones;
	}
	
	public boolean validarPasswd(String passwd) {
		boolean res = false;
		if (passwd.equals(this.password))
			res = true;
		return res;
	}
	
	public void agregarNotificacion(Notificacion notificacion) {
        this.notificaciones.addFirst(notificacion); // Agregar al inicio (más reciente primero)
    }
    
    public int getNotificacionesNoLeidas() {
        int count = 0;
        for (Notificacion n : notificaciones) {
            if (!n.isLeida()) {
                count++;
            }
        }
        return count;
    }
	
	
    public void agregarCuenta(CuentaGasto cuenta) {
        this.cuentas.add(cuenta);
    }
    
    public boolean eliminarCuenta(CuentaGasto cuenta) {
        return this.cuentas.remove(cuenta);
    }
    
    public CuentaGasto getCuentaPorNombre(String nombre) {
        return cuentas.stream()
            .filter(c -> c.getNombre().equals(nombre))
            .findFirst()
            .orElse(null);
    }
    
    public List<Gasto> getGastosPersonales() {
        return gastos.stream()
            .filter(g -> !g.esGastoCompartido())
            .collect(java.util.stream.Collectors.toList());
    }
    
    public List<Gasto> getGastosCompartidos() {
        return gastos.stream()
            .filter(Gasto::esGastoCompartido)
            .collect(java.util.stream.Collectors.toList());
    }
	

}
