// Usuario.java - Actualizado con anotaciones Jackson
package modelo;

import java.util.LinkedList;
import java.util.List;
import alerta.Alerta;
import persistencia.repositorio.RepoAlertas;
import persistencia.repositorio.RepoCuentas;
import persistencia.repositorio.RepoNotificaciones;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonBackReference;

public class Usuario {
    
    @JsonProperty("id")
    private int id;
    
    @JsonProperty("nombre")
    private String nombre;
    
    @JsonProperty("password")
    private String password;
    
    @JsonManagedReference("usuario-gastos")
    @JsonProperty("gastos")
    private LinkedList<Gasto> gastos;
    
    @JsonProperty("alertas")
    private LinkedList<Alerta> alertas;
    
    @JsonProperty("notificaciones")
    private LinkedList<Notificacion> notificaciones;
    
    @JsonManagedReference("usuario-cuentas")
    @JsonProperty("cuentas")
    private LinkedList<CuentaGasto> cuentas;
    
    @JsonProperty("premium")
    private boolean premium;
    
    // Constructores
    public Usuario() {
        this.gastos = new LinkedList<Gasto>();
        this.alertas = new LinkedList<Alerta>();
        this.notificaciones = new LinkedList<Notificacion>();
        this.cuentas = new LinkedList<CuentaGasto>();
        this.premium = false;
    }
    
    public Usuario(String nombre, String password) {
        this();
        this.nombre = nombre;
        this.password = password;
    }
    
    // Getters y Setters (todos deben estar para Jackson)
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
    
    public LinkedList<Notificacion> getNotificaciones() {
        return notificaciones;
    }
    
    public void setNotificaciones(LinkedList<Notificacion> notificaciones) {
        this.notificaciones = notificaciones;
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
        this.premium = premium;
    }
    
    // Métodos de negocio (mantener igual)
    public boolean validarPasswd(String passwd) {
        return passwd.equals(this.password);
    }
    
    public void agregarGasto(Gasto gasto) {
        gastos.add(gasto);
    }
    
    public void agregarNotificacion(Notificacion notificacion) {
        this.notificaciones.addFirst(notificacion);
    }
    @JsonIgnore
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
    @JsonIgnore
    public List<Gasto> getGastosPersonales() {
        return gastos.stream()
            .filter(g -> !g.esGastoCompartido())
            .collect(java.util.stream.Collectors.toList());
    }
    @JsonIgnore
    public List<Gasto> getGastosCompartidos() {
        return gastos.stream()
            .filter(Gasto::esGastoCompartido)
            .collect(java.util.stream.Collectors.toList());
    }
    
    /**
     * Carga las alertas desde el repositorio (si es necesario)
     */
    public void cargarAlertasDesdeRepositorio(RepoAlertas repoAlertas) {
        if (this.id != 0) {
            this.alertas = new LinkedList<>(repoAlertas.findAlertasByUsuarioId(this.id));
        }
    }
    
    /**
     * Carga las notificaciones desde el repositorio (si es necesario)
     */
    public void cargarNotificacionesDesdeRepositorio(RepoNotificaciones repoNotificaciones) {
        if (this.id != 0) {
            this.notificaciones = new LinkedList<>(repoNotificaciones.findNotificacionesByUsuarioId(this.id));
        }
    }
    
    /**
     * Carga las cuentas desde el repositorio (si es necesario)
     */
    public void cargarCuentasDesdeRepositorio(RepoCuentas repoCuentas) {
        if (this.id != 0) {
            this.cuentas = new LinkedList<>(repoCuentas.findCuentasByUsuarioId(this.id));
        }
    }

}