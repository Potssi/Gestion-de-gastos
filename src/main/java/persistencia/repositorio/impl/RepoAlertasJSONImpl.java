package persistencia.repositorio.impl;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import alerta.Alerta;
import modelo.Tipo;
import persistencia.exceptions.ElementoExistenteException;
import persistencia.exceptions.ElementoNoEncontradoException;
import persistencia.exceptions.ErrorPersistenciaException;
import persistencia.repositorio.RepoAlertas;
import persistencia.util.JsonUtil;

public class RepoAlertasJSONImpl implements RepoAlertas {
    
    private List<Alerta> alertas;
    private final String rutaArchivo;
    private final ObjectMapper objectMapper;
    private int siguienteCodigo;
    
    public RepoAlertasJSONImpl(String rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
        this.objectMapper = JsonUtil.getObjectMapper();
        this.alertas = new ArrayList<>();
        this.siguienteCodigo = 1;
        cargarAlertas();
    }
    
    private void cargarAlertas() {
        try {
            File archivo = new File(rutaArchivo);
            
            if (!archivo.exists()) {
                archivo.getParentFile().mkdirs();
                alertas = new ArrayList<>();
                try {
					guardarEnArchivo();
				} catch (ErrorPersistenciaException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
                return;
            }
            
            if (archivo.length() == 0) {
                alertas = new ArrayList<>();
                return;
            }
            
            alertas = objectMapper.readValue(archivo, new TypeReference<List<Alerta>>() {});
            
            // Calcular el siguiente código
            siguienteCodigo = alertas.stream()
                .mapToInt(Alerta::getCodigo)
                .max()
                .orElse(0) + 1;
                
        } catch (IOException e) {
            System.err.println("Error al cargar alertas: " + e.getMessage());
            alertas = new ArrayList<>();
        }
    }
    
    private void guardarEnArchivo() throws ErrorPersistenciaException {
        try {
            objectMapper.writerWithDefaultPrettyPrinter()
                .writeValue(new File(rutaArchivo), alertas);
        } catch (IOException e) {
            throw new ErrorPersistenciaException("Error al guardar alertas: " + e.getMessage(), e);
        }
    }
    
    @Override
    public void guardarAlerta(Alerta alerta, int usuarioId) throws ElementoExistenteException, ErrorPersistenciaException {
        // Verificar si ya existe una alerta con el mismo código
        if (alerta.getCodigo() != 0) {
            boolean existe = alertas.stream()
                .anyMatch(a -> a.getCodigo() == alerta.getCodigo());
            if (existe) {
                throw new ElementoExistenteException("Alerta con código " + alerta.getCodigo() + " ya existe");
            }
        }
        
        // Asignar código si no lo tiene
        if (alerta.getCodigo() == 0) {
            alerta.setCodigo(siguienteCodigo++);
        } else {
            if (alerta.getCodigo() >= siguienteCodigo) {
                siguienteCodigo = alerta.getCodigo() + 1;
            }
        }
        
        // Asignar referencia al usuario
        alerta.setUsuarioId(usuarioId);
        
        alertas.add(alerta);
        guardarEnArchivo();
    }
    
    @Override
    public void eliminarAlerta(Alerta alerta, int usuarioId) throws ErrorPersistenciaException {
        // Filtrar por usuario y código
        boolean eliminado = alertas.removeIf(a -> 
            a.getCodigo() == alerta.getCodigo() && a.getUsuarioId() == usuarioId);
        
        if (eliminado) {
            guardarEnArchivo();
        }
    }
    
    @Override
    public Alerta actualizarAlerta(Alerta alerta, int usuarioId) throws ErrorPersistenciaException {
        // Buscar y actualizar la alerta
        for (int i = 0; i < alertas.size(); i++) {
            Alerta a = alertas.get(i);
            if (a.getCodigo() == alerta.getCodigo() && a.getUsuarioId() == usuarioId) {
                // Mantener la referencia al usuario
                alerta.setUsuarioId(usuarioId);
                alertas.set(i, alerta);
                guardarEnArchivo();
                return alerta;
            }
        }
        
        throw new ErrorPersistenciaException("Alerta no encontrada para actualizar");
    }
    
    @Override
    public List<Alerta> findAlertasByUsuarioId(int usuarioId) {
        return alertas.stream()
            .filter(a -> a.getUsuarioId() == usuarioId)
            .collect(Collectors.toList());
    }
    
    @Override
    public List<Alerta> findAlertasActivasByUsuarioId(int usuarioId) {
        return alertas.stream()
            .filter(a -> a.getUsuarioId() == usuarioId && a.isActiva())
            .collect(Collectors.toList());
    }
    
    @Override
    public List<Alerta> findAlertasByTipo(Tipo tipo, int usuarioId) {
        return alertas.stream()
            .filter(a -> a.getUsuarioId() == usuarioId && a.getTipo() == tipo)
            .collect(Collectors.toList());
    }
}