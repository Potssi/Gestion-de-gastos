// modelo/Notificacion.java (actualizado)
package modelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import alerta.Alerta;

public class Notificacion {
    
    @JsonProperty("codigo")
    private int codigo;
    
    @JsonProperty("mensaje")
    private String mensaje;
    
    @JsonProperty("fecha")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime fecha;
    
    @JsonProperty("leida")
    private boolean leida;
    
    @JsonProperty("alertaCodigo")
    private Integer alertaCodigo; // Referencia a la alerta (puede ser null)
    
    @JsonProperty("usuarioId")
    private int usuarioId; // Referencia al usuario propietario
    
    @JsonIgnore
    private Alerta alertaRelacionada; // No se serializa directamente
    
    // Constructor vacío necesario para Jackson
    public Notificacion() {
        this.fecha = LocalDateTime.now();
        this.leida = false;
    }
    
    public Notificacion(String mensaje, Alerta alertaRelacionada) {
        this();
        this.mensaje = mensaje;
        this.alertaRelacionada = alertaRelacionada;
        this.alertaCodigo = alertaRelacionada != null ? alertaRelacionada.getCodigo() : null;
        this.usuarioId = 0;
    }
    
    // Constructor sin alerta relacionada
    public Notificacion(String mensaje) {
        this(mensaje, null);
    }

    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    public String getMensaje() {
        return mensaje;
    }
    
    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }
    
    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }
    
    public String getFechaFormateada() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        return fecha.format(formatter);
    }

    public boolean isLeida() {
        return leida;
    }

    public void marcarComoLeida() {
        this.leida = true;
    }
    
    public void setLeida(boolean leida) {
        this.leida = leida;
    }
    
    @JsonIgnore
    public Alerta getAlertaRelacionada() {
        return alertaRelacionada;
    }
    
    public void setAlertaRelacionada(Alerta alertaRelacionada) {
        this.alertaRelacionada = alertaRelacionada;
        this.alertaCodigo = alertaRelacionada != null ? alertaRelacionada.getCodigo() : null;
    }
    
    public Integer getAlertaCodigo() {
        return alertaCodigo;
    }
    
    public void setAlertaCodigo(Integer alertaCodigo) {
        this.alertaCodigo = alertaCodigo;
    }
    
    public int getUsuarioId() {
        return usuarioId;
    }
    
    public void setUsuarioId(int usuarioId) {
        this.usuarioId = usuarioId;
    }
    
}