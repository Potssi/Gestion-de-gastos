// persistencia/repositorio/json/RepoCuentasJSONImpl.java
package persistencia.repositorio.impl;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import modelo.CuentaGasto;
import persistencia.exceptions.ElementoExistenteException;
import persistencia.exceptions.ElementoNoEncontradoException;
import persistencia.exceptions.ErrorPersistenciaException;
import persistencia.repositorio.RepoCuentas;
import persistencia.util.JsonUtil;

public class RepoCuentasJSONImpl implements RepoCuentas {
    
    private List<CuentaGasto> cuentas;
    private final String rutaArchivo;
    private final ObjectMapper objectMapper;
    private int siguienteCodigo;
    
    public RepoCuentasJSONImpl(String rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
        this.objectMapper = JsonUtil.getObjectMapper();
        this.cuentas = new ArrayList<>();
        this.siguienteCodigo = 1;
        cargarCuentas();
    }
    
    private void cargarCuentas() {
        try {
            File archivo = new File(rutaArchivo);
            
            if (!archivo.exists()) {
                archivo.getParentFile().mkdirs();
                cuentas = new ArrayList<>();
                try {
					guardarEnArchivo();
				} catch (ErrorPersistenciaException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
                return;
            }
            
            if (archivo.length() == 0) {
                cuentas = new ArrayList<>();
                return;
            }
            
            // Importante: Usar TypeReference para mantener el polimorfismo
            cuentas = objectMapper.readValue(archivo, new TypeReference<List<CuentaGasto>>() {});
            
            // Calcular el siguiente código
            siguienteCodigo = cuentas.stream()
                .mapToInt(CuentaGasto::getCodigo)
                .max()
                .orElse(0) + 1;
                
        } catch (IOException e) {
            System.err.println("Error al cargar cuentas: " + e.getMessage());
            cuentas = new ArrayList<>();
        }
    }
    
    private void guardarEnArchivo() throws ErrorPersistenciaException {
        try {
            objectMapper.writerWithDefaultPrettyPrinter()
                .writeValue(new File(rutaArchivo), cuentas);
        } catch (IOException e) {
            throw new ErrorPersistenciaException("Error al guardar cuentas: " + e.getMessage(), e);
        }
    }
    
    @Override
    public void guardarCuenta(CuentaGasto cuenta, int usuarioId) throws ElementoExistenteException, ErrorPersistenciaException {
        // Verificar si ya existe una cuenta con el mismo nombre para este usuario
        if (existeNombre(cuenta.getNombre(), usuarioId)) {
            throw new ElementoExistenteException("Ya existe una cuenta con el nombre '" + cuenta.getNombre() + "' para este usuario");
        }
        
        // Asignar código si no lo tiene
        if (cuenta.getCodigo() == 0) {
            cuenta.setCodigo(siguienteCodigo++);
        } else {
            // Verificar que el código no esté en uso
            boolean codigoEnUso = cuentas.stream()
                .anyMatch(c -> c.getCodigo() == cuenta.getCodigo());
            if (codigoEnUso) {
                throw new ElementoExistenteException("Ya existe una cuenta con el código " + cuenta.getCodigo());
            }
            
            if (cuenta.getCodigo() >= siguienteCodigo) {
                siguienteCodigo = cuenta.getCodigo() + 1;
            }
        }
        
        // Asignar referencia al usuario
        cuenta.setUsuarioId(usuarioId);
        
        // Asignar IDs a las personas si no los tienen
        int siguientePersonaId = 1;
        for (var persona : cuenta.getPersonas()) {
            if (persona.getId() == 0) {
                persona.setId(siguientePersonaId++);
            }
        }
        
        cuentas.add(cuenta);
        guardarEnArchivo();
    }
    
    @Override
    public void eliminarCuenta(CuentaGasto cuenta, int usuarioId) throws ErrorPersistenciaException {
        boolean eliminado = cuentas.removeIf(c -> 
            c.getCodigo() == cuenta.getCodigo() && c.getUsuarioId() == usuarioId);
        
        if (eliminado) {
            guardarEnArchivo();
        }
    }
    
    @Override
    public CuentaGasto actualizarCuenta(CuentaGasto cuenta, int usuarioId) throws ErrorPersistenciaException {
        // Buscar y actualizar la cuenta
        for (int i = 0; i < cuentas.size(); i++) {
            CuentaGasto c = cuentas.get(i);
            if (c.getCodigo() == cuenta.getCodigo() && c.getUsuarioId() == usuarioId) {
                // Verificar que el nuevo nombre no coincida con otra cuenta del mismo usuario
                String nuevoNombre = cuenta.getNombre();
                for (CuentaGasto otraCuenta : cuentas) {
                    if (otraCuenta.getCodigo() != cuenta.getCodigo() && 
                        otraCuenta.getUsuarioId() == usuarioId && 
                        otraCuenta.getNombre().equalsIgnoreCase(nuevoNombre)) {
                        throw new ErrorPersistenciaException("Ya existe otra cuenta con el nombre: " + nuevoNombre);
                    }
                }
                
                // Mantener la referencia al usuario
                cuenta.setUsuarioId(usuarioId);
                cuentas.set(i, cuenta);
                guardarEnArchivo();
                return cuenta;
            }
        }
        
        throw new ErrorPersistenciaException("Cuenta no encontrada para actualizar");
    }
    
    @Override
    public List<CuentaGasto> findCuentasByUsuarioId(int usuarioId) {
        return cuentas.stream()
            .filter(c -> c.getUsuarioId() == usuarioId)
            .collect(Collectors.toList());
    }
    
    @Override
    public CuentaGasto findCuentaByCodigo(int codigo, int usuarioId) {
        return cuentas.stream()
            .filter(c -> c.getCodigo() == codigo && c.getUsuarioId() == usuarioId)
            .findFirst()
            .orElse(null);
    }
    
    @Override
    public CuentaGasto findCuentaByNombre(String nombre, int usuarioId) {
        return cuentas.stream()
            .filter(c -> c.getNombre().equalsIgnoreCase(nombre) && c.getUsuarioId() == usuarioId)
            .findFirst()
            .orElse(null);
    }
    
    @Override
    public boolean existeNombre(String nombre, int usuarioId) {
        return findCuentaByNombre(nombre, usuarioId) != null;
    }
}