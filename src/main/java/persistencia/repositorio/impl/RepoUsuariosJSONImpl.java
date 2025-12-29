package persistencia.repositorio.impl;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import modelo.Usuario;
import persistencia.exceptions.ElementoExistenteException;
import persistencia.exceptions.ElementoNoEncontradoException;
import persistencia.exceptions.ErrorPersistenciaException;
import persistencia.repositorio.RepoUsuarios;
import persistencia.util.JsonUtil;

public class RepoUsuariosJSONImpl implements RepoUsuarios {
    
    private List<Usuario> usuarios;
    private final String rutaArchivo;
    private final ObjectMapper objectMapper;
    private int siguienteId;
    
    public RepoUsuariosJSONImpl(String rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
        this.objectMapper = JsonUtil.getObjectMapper();
        this.usuarios = new ArrayList<>();
        this.siguienteId = 1;
        cargarUsuarios();
    }
    
    private void cargarUsuarios() {
        try {
            File archivo = new File(rutaArchivo);
            
            if (!archivo.exists()) {
                // Si el archivo no existe, creamos uno vacío
                archivo.getParentFile().mkdirs();
                usuarios = new ArrayList<>();
                guardarEnArchivo();
                return;
            }
            
            if (archivo.length() == 0) {
                usuarios = new ArrayList<>();
                return;
            }
            
            usuarios = objectMapper.readValue(archivo, new TypeReference<List<Usuario>>() {});
            
            // Calcular el siguiente ID
            siguienteId = usuarios.stream()
                .mapToInt(Usuario::getId)
                .max()
                .orElse(0) + 1;
                
        } catch (IOException e) {
            System.err.println("Error al cargar usuarios: " + e.getMessage());
            usuarios = new ArrayList<>();
        } catch (ErrorPersistenciaException e) {
            System.err.println("Error al crear archivo de usuarios: " + e.getMessage());
            usuarios = new ArrayList<>();
        }
    }
    
    private void guardarEnArchivo() throws ErrorPersistenciaException {
        try {
            objectMapper.writerWithDefaultPrettyPrinter()
                .writeValue(new File(rutaArchivo), usuarios);
        } catch (IOException e) {
            throw new ErrorPersistenciaException("Error al guardar usuarios: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<Usuario> getAll() {
        return new ArrayList<>(usuarios);
    }
    
    @Override
    public Usuario findById(Integer id) throws ElementoNoEncontradoException {
        Optional<Usuario> usuario = usuarios.stream()
            .filter(u -> u.getId() == id)
            .findFirst();
        
        if (usuario.isEmpty()) {
            throw new ElementoNoEncontradoException("Usuario con ID " + id + " no encontrado");
        }
        
        return usuario.get();
    }
    
    @Override
    public Usuario findByNombre(String nombre) {
        return usuarios.stream()
            .filter(u -> u.getNombre().equals(nombre))
            .findFirst()
            .orElse(null);
    }
    
    @Override
    public Usuario validarUsuario(String nombre, String password) {
        Usuario usuario = findByNombre(nombre);
        if (usuario != null && usuario.validarPasswd(password)) {
            return usuario;
        }
        return null;
    }
    
    @Override
    public boolean existeNombre(String nombre) {
        return findByNombre(nombre) != null;
    }
    
    @Override
    public void guardar(Usuario usuario) throws ElementoExistenteException, ErrorPersistenciaException {
        // Verificar si ya existe un usuario con el mismo nombre
        if (existeNombre(usuario.getNombre())) {
            throw new ElementoExistenteException("Usuario con nombre '" + usuario.getNombre() + "' ya existe");
        }
        
        // Asignar ID si no lo tiene
        if (usuario.getId() == 0) {
            usuario.setId(siguienteId++);
        } else {
            // Actualizar siguienteId si es necesario
            if (usuario.getId() >= siguienteId) {
                siguienteId = usuario.getId() + 1;
            }
        }
        
        usuarios.add(usuario);
        guardarEnArchivo();
    }
    
    @Override
    public void eliminar(Usuario usuario) throws ErrorPersistenciaException {
        if (usuarios.remove(usuario)) {
            guardarEnArchivo();
        }
    }
    
    @Override
    public Usuario actualizar(Usuario usuario) throws ErrorPersistenciaException {
        // Buscar el usuario por ID
        for (int i = 0; i < usuarios.size(); i++) {
            if (usuarios.get(i).getId() == usuario.getId()) {
                usuarios.set(i, usuario);
                guardarEnArchivo();
                return usuario;
            }
        }
        
        // Si no existe, lanzar excepción
        throw new ErrorPersistenciaException("Usuario no encontrado para actualizar");
    }
}