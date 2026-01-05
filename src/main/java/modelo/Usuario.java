// Usuario.java - Actualizado para usar IDs
package modelo;

import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

import alerta.Alerta;
import persistencia.repositorio.RepoAlertas;
import persistencia.repositorio.RepoCuentas;
import persistencia.repositorio.RepoNotificaciones;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnore;

public class Usuario {
    
    @JsonProperty("id")
    private int id;
    
    @JsonProperty("nombre")
    private String nombre;
    
    @JsonProperty("password")
    private String password;
    
    @JsonProperty("gastos")
    private LinkedList<Gasto> gastos;
    
    // Usar IDs en lugar de objetos completos
    @JsonProperty("alertaIds")
    private LinkedList<Integer> alertaIds;
    
    @JsonProperty("notificacionIds")
    private LinkedList<Integer> notificacionIds;
    
    @JsonProperty("cuentaIds")
    private LinkedList<Integer> cuentaIds;
    
    @JsonProperty("premium")
    private boolean premium;
    
    // Campos transitorios (no se serializan)
    @JsonIgnore
    private LinkedList<Alerta> alertas;
    
    @JsonIgnore
    private LinkedList<Notificacion> notificaciones;
    
    @JsonIgnore
    private LinkedList<CuentaGasto> cuentas;
    
    // Constructores
    public Usuario() {
        this.gastos = new LinkedList<Gasto>();
        this.alertaIds = new LinkedList<Integer>();
        this.notificacionIds = new LinkedList<Integer>();
        this.cuentaIds = new LinkedList<Integer>();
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
    
    // Getters y Setters para propiedades básicas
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
    
    public boolean isPremium() {
        return premium;
    }
    
    public void setPremium(boolean premium) {
        this.premium = premium;
    }
    
    // Métodos para IDs (serializados en JSON)
    public LinkedList<Integer> getAlertaIds() {
        return alertaIds;
    }
    
    public void setAlertaIds(LinkedList<Integer> alertaIds) {
        this.alertaIds = alertaIds;
    }
    
    public LinkedList<Integer> getNotificacionIds() {
        return notificacionIds;
    }
    
    public void setNotificacionIds(LinkedList<Integer> notificacionIds) {
        this.notificacionIds = notificacionIds;
    }
    
    public LinkedList<Integer> getCuentaIds() {
        return cuentaIds;
    }
    
    public void setCuentaIds(LinkedList<Integer> cuentaIds) {
        this.cuentaIds = cuentaIds;
    }
    
    // Métodos para objetos (transitorios, cargados desde repositorios)
    @JsonIgnore
    public LinkedList<Alerta> getAlertas() {
        return alertas;
    }
    
    public void setAlertas(LinkedList<Alerta> alertas) {
        this.alertas = alertas;
        // Actualizar IDs usando Stream
        this.alertaIds.clear();
        if (alertas != null) {
            this.alertaIds.addAll(alertas.stream()
                .map(Alerta::getCodigo)
                .collect(Collectors.toList()));
        }
    }
    
    @JsonIgnore
    public LinkedList<Notificacion> getNotificaciones() {
        return notificaciones;
    }
    
    public void setNotificaciones(LinkedList<Notificacion> notificaciones) {
        this.notificaciones = notificaciones;
        // Actualizar IDs usando Stream
        this.notificacionIds.clear();
        if (notificaciones != null) {
            this.notificacionIds.addAll(notificaciones.stream()
                .map(Notificacion::getCodigo)
                .collect(Collectors.toList()));
        }
    }
    
    @JsonIgnore
    public LinkedList<CuentaGasto> getCuentas() {
        return cuentas;
    }
    
    public void setCuentas(LinkedList<CuentaGasto> cuentas) {
        this.cuentas = cuentas;
        // Actualizar IDs usando Stream
        this.cuentaIds.clear();
        if (cuentas != null) {
            this.cuentaIds.addAll(cuentas.stream()
                .map(CuentaGasto::getCodigo)
                .collect(Collectors.toList()));
        }
    }
    
    // Métodos de negocio
    @JsonIgnore
    public boolean validarPasswd(String passwd) {
        return passwd.equals(this.password);
    }
    
    public void agregarGasto(Gasto gasto) {
        gastos.add(gasto);
    }
    
    public void agregarNotificacion(Notificacion notificacion) {
        this.notificaciones.addFirst(notificacion);
        this.notificacionIds.addFirst(notificacion.getCodigo());
    }
    
    public void agregarAlerta(Alerta alerta) {
        this.alertas.add(alerta);
        this.alertaIds.add(alerta.getCodigo());
    }
    
    public void agregarCuenta(CuentaGasto cuenta) {
        this.cuentas.add(cuenta);
        this.cuentaIds.add(cuenta.getCodigo());
    }
    
    @JsonIgnore
    public int getNotificacionesNoLeidas() {
        if (notificaciones == null) return 0;
        
        return (int) notificaciones.stream()
            .filter(notificacion -> !notificacion.isLeida())
            .count();
    }
    
    public boolean eliminarCuenta(CuentaGasto cuenta) {
        boolean removed = this.cuentas.remove(cuenta);
        if (removed) {
            this.cuentaIds.remove((Integer) cuenta.getCodigo());
        }
        return removed;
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
    
    // Métodos para cargar desde repositorios
    public void cargarAlertasDesdeRepositorio(RepoAlertas repoAlertas) {
        if (this.id != 0) {
            this.alertas = new LinkedList<>(repoAlertas.findAlertasByUsuarioId(this.id));
            // Sincronizar IDs usando Stream
            this.alertaIds.clear();
            this.alertaIds.addAll(this.alertas.stream()
                .map(Alerta::getCodigo)
                .collect(Collectors.toList()));
        }
    }
    
    public void cargarNotificacionesDesdeRepositorio(RepoNotificaciones repoNotificaciones) {
        if (this.id != 0) {
            this.notificaciones = new LinkedList<>(repoNotificaciones.findNotificacionesByUsuarioId(this.id));
            // Sincronizar IDs usando Stream
            this.notificacionIds.clear();
            this.notificacionIds.addAll(this.notificaciones.stream()
                .map(Notificacion::getCodigo)
                .collect(Collectors.toList()));
        }
    }
    
    public void cargarCuentasDesdeRepositorio(RepoCuentas repoCuentas) {
        if (this.id != 0) {
            this.cuentas = new LinkedList<>(repoCuentas.findCuentasByUsuarioId(this.id));
            // Sincronizar IDs usando Stream
            this.cuentaIds.clear();
            this.cuentaIds.addAll(this.cuentas.stream()
                .map(CuentaGasto::getCodigo)
                .collect(Collectors.toList()));
        }
    }
    
    // Método para obtener alerta por ID
    @JsonIgnore
    public Alerta getAlertaPorId(int alertaId) {
        return alertas.stream()
            .filter(a -> a.getCodigo() == alertaId)
            .findFirst()
            .orElse(null);
    }
    
    // Método para obtener notificación por ID
    @JsonIgnore
    public Notificacion getNotificacionPorId(int notificacionId) {
        return notificaciones.stream()
            .filter(n -> n.getCodigo() == notificacionId)
            .findFirst()
            .orElse(null);
    }
    
    // Método para obtener cuenta por ID
    @JsonIgnore
    public CuentaGasto getCuentaPorId(int cuentaId) {
        return cuentas.stream()
            .filter(c -> c.getCodigo() == cuentaId)
            .findFirst()
            .orElse(null);
    }
}