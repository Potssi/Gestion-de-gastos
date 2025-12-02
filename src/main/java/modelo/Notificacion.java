package modelo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import alerta.Alerta;

public class Notificacion {
    private String mensaje;
    private LocalDateTime fecha;
    private boolean leida;
    private Alerta alertaRelacionada;
    
    public Notificacion(String mensaje, Alerta alertaRelacionada) {
        this.mensaje = mensaje;
        this.fecha = LocalDateTime.now();
        this.leida = false;
        this.alertaRelacionada = alertaRelacionada;
    }
    
    // Constructor sin alerta relacionada
    public Notificacion(String mensaje) {
        this(mensaje, null);
    }

    public String getMensaje() {
        return mensaje;
    }

    public LocalDateTime getFecha() {
        return fecha;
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

    public Alerta getAlertaRelacionada() {
        return alertaRelacionada;
    }
}