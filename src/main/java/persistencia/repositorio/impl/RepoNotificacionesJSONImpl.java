package persistencia.repositorio.impl;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import modelo.Notificacion;
import persistencia.exceptions.ElementoExistenteException;
import persistencia.exceptions.ElementoNoEncontradoException;
import persistencia.exceptions.ErrorPersistenciaException;
import persistencia.repositorio.RepoNotificaciones;
import persistencia.util.JsonUtil;

public class RepoNotificacionesJSONImpl implements RepoNotificaciones {
    
    private List<Notificacion> notificaciones;
    private final String rutaArchivo;
    private final ObjectMapper objectMapper;
    private int siguienteCodigo;
    
    public RepoNotificacionesJSONImpl(String rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
        this.objectMapper = JsonUtil.getObjectMapper();
        this.notificaciones = new ArrayList<>();
        this.siguienteCodigo = 1;
        cargarNotificaciones();
    }
    
    private void cargarNotificaciones() {
        try {
            File archivo = new File(rutaArchivo);
            
            if (!archivo.exists()) {
                archivo.getParentFile().mkdirs();
                notificaciones = new ArrayList<>();
                try {
					guardarEnArchivo();
				} catch (ErrorPersistenciaException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
                return;
            }
            
            if (archivo.length() == 0) {
                notificaciones = new ArrayList<>();
                return;
            }
            
            notificaciones = objectMapper.readValue(archivo, new TypeReference<List<Notificacion>>() {});
            
            // Calcular el siguiente código
            siguienteCodigo = notificaciones.stream()
                .mapToInt(Notificacion::getCodigo)
                .max()
                .orElse(0) + 1;
                
        } catch (IOException e) {
            System.err.println("Error al cargar notificaciones: " + e.getMessage());
            notificaciones = new ArrayList<>();
        }
    }
    
    private void guardarEnArchivo() throws ErrorPersistenciaException {
        try {
            objectMapper.writerWithDefaultPrettyPrinter()
                .writeValue(new File(rutaArchivo), notificaciones);
        } catch (IOException e) {
            throw new ErrorPersistenciaException("Error al guardar notificaciones: " + e.getMessage(), e);
        }
    }
    
    @Override
    public void guardarNotificacion(Notificacion notificacion, int usuarioId) throws ElementoExistenteException, ErrorPersistenciaException {
        // Verificar si ya existe una notificación con el mismo código
        if (notificacion.getCodigo() != 0) {
            boolean existe = notificaciones.stream()
                .anyMatch(n -> n.getCodigo() == notificacion.getCodigo());
            if (existe) {
                throw new ElementoExistenteException("Notificación con código " + notificacion.getCodigo() + " ya existe");
            }
        }
        
        // Asignar código si no lo tiene
        if (notificacion.getCodigo() == 0) {
            notificacion.setCodigo(siguienteCodigo++);
        } else {
            if (notificacion.getCodigo() >= siguienteCodigo) {
                siguienteCodigo = notificacion.getCodigo() + 1;
            }
        }
        
        // Asignar referencia al usuario
        notificacion.setUsuarioId(usuarioId);
        
        notificaciones.add(notificacion);
        guardarEnArchivo();
    }
    
    @Override
    public void eliminarNotificacion(Notificacion notificacion, int usuarioId) throws ErrorPersistenciaException {
        boolean eliminado = notificaciones.removeIf(n -> 
            n.getCodigo() == notificacion.getCodigo() && n.getUsuarioId() == usuarioId);
        
        if (eliminado) {
            guardarEnArchivo();
        }
    }
    
    @Override
    public Notificacion actualizarNotificacion(Notificacion notificacion, int usuarioId) throws ErrorPersistenciaException {
        for (int i = 0; i < notificaciones.size(); i++) {
            Notificacion n = notificaciones.get(i);
            if (n.getCodigo() == notificacion.getCodigo() && n.getUsuarioId() == usuarioId) {
                notificacion.setUsuarioId(usuarioId);
                notificaciones.set(i, notificacion);
                guardarEnArchivo();
                return notificacion;
            }
        }
        
        throw new ErrorPersistenciaException("Notificación no encontrada para actualizar");
    }
    
    @Override
    public List<Notificacion> findNotificacionesByUsuarioId(int usuarioId) {
        return notificaciones.stream()
            .filter(n -> n.getUsuarioId() == usuarioId)
            .sorted((n1, n2) -> n2.getFecha().compareTo(n1.getFecha())) // Más recientes primero
            .collect(Collectors.toList());
    }
    
    @Override
    public List<Notificacion> findNotificacionesNoLeidasByUsuarioId(int usuarioId) {
        return notificaciones.stream()
            .filter(n -> n.getUsuarioId() == usuarioId && !n.isLeida())
            .sorted((n1, n2) -> n2.getFecha().compareTo(n1.getFecha()))
            .collect(Collectors.toList());
    }
    
    @Override
    public void marcarTodasComoLeidas(int usuarioId) throws ErrorPersistenciaException {
        boolean hayCambios = false;
        
        for (Notificacion n : notificaciones) {
            if (n.getUsuarioId() == usuarioId && !n.isLeida()) {
                n.setLeida(true);
                hayCambios = true;
            }
        }
        
        if (hayCambios) {
            guardarEnArchivo();
        }
    }
}