package persistencia.repositorio.impl;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import modelo.Categoria;
import persistencia.exceptions.ElementoExistenteException;
import persistencia.exceptions.ElementoNoEncontradoException;
import persistencia.exceptions.ErrorPersistenciaException;
import persistencia.repositorio.RepoCategorias;
import persistencia.util.JsonUtil;

public class RepoCategoriasJSONImpl implements RepoCategorias {
    
    private List<Categoria> categorias;
    private final String rutaArchivo;
    private final ObjectMapper objectMapper;
    private int siguienteCodigo;
    
    public RepoCategoriasJSONImpl(String rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
        this.objectMapper = JsonUtil.getObjectMapper();
        this.categorias = new ArrayList<>();
        this.siguienteCodigo = 1;
        cargarCategorias();
    }
    
    private void cargarCategorias() {
        try {
            File archivo = new File(rutaArchivo);
            
            if (!archivo.exists()) {
                // Si el archivo no existe, creamos uno vacío
                archivo.getParentFile().mkdirs();
                categorias = new ArrayList<>();
                try {
					guardarEnArchivo();
				} catch (ErrorPersistenciaException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
                return;
            }
            
            if (archivo.length() == 0) {
                categorias = new ArrayList<>();
                return;
            }
            
            categorias = objectMapper.readValue(archivo, new TypeReference<List<Categoria>>() {});
            
            // Calcular el siguiente código
            siguienteCodigo = categorias.stream()
                .mapToInt(Categoria::getCodigo)
                .max()
                .orElse(0) + 1;
                
        } catch (IOException e) {
            System.err.println("Error al cargar categorías: " + e.getMessage());
            categorias = new ArrayList<>();
        }
    }
    
    private void guardarEnArchivo() throws ErrorPersistenciaException {
        try {
            objectMapper.writerWithDefaultPrettyPrinter()
                .writeValue(new File(rutaArchivo), categorias);
        } catch (IOException e) {
            throw new ErrorPersistenciaException("Error al guardar categorías: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<Categoria> getAll() {
        return new ArrayList<>(categorias);
    }
    
    @Override
    public Categoria findById(Integer codigo) throws ElementoNoEncontradoException {
        Optional<Categoria> categoria = categorias.stream()
            .filter(c -> c.getCodigo() == codigo)
            .findFirst();
        
        if (categoria.isEmpty()) {
            throw new ElementoNoEncontradoException("Categoría con código " + codigo + " no encontrada");
        }
        
        return categoria.get();
    }
    
    @Override
    public Categoria findByNombre(String nombre) {
        return categorias.stream()
            .filter(c -> c.getNombre().equalsIgnoreCase(nombre))
            .findFirst()
            .orElse(null);
    }
    
    @Override
    public boolean existeNombre(String nombre) {
        return findByNombre(nombre) != null;
    }
    
    @Override
    public void guardar(Categoria categoria) throws ElementoExistenteException, ErrorPersistenciaException {
        // Verificar si ya existe una categoría con el mismo nombre
        if (existeNombre(categoria.getNombre())) {
            throw new ElementoExistenteException("Categoría con nombre '" + categoria.getNombre() + "' ya existe");
        }
        
        // Asignar código si no lo tiene
        if (categoria.getCodigo() == 0) {
            categoria.setCodigo(siguienteCodigo++);
        } else {
            // Actualizar siguienteCodigo si es necesario
            if (categoria.getCodigo() >= siguienteCodigo) {
                siguienteCodigo = categoria.getCodigo() + 1;
            }
        }
        
        categorias.add(categoria);
        guardarEnArchivo();
    }
    
    @Override
    public void eliminar(Categoria categoria) throws ErrorPersistenciaException {
        if (categorias.remove(categoria)) {
            guardarEnArchivo();
        }
    }
    
    @Override
    public Categoria actualizar(Categoria categoria) throws ErrorPersistenciaException {
        // Buscar la categoría por código
        for (int i = 0; i < categorias.size(); i++) {
            if (categorias.get(i).getCodigo() == categoria.getCodigo()) {
                // Verificar que el nuevo nombre no coincida con otra categoría existente
                String nuevoNombre = categoria.getNombre();
                for (Categoria c : categorias) {
                    if (c.getCodigo() != categoria.getCodigo() && c.getNombre().equalsIgnoreCase(nuevoNombre)) {
                        throw new ErrorPersistenciaException("Ya existe otra categoría con el nombre: " + nuevoNombre);
                    }
                }
                
                categorias.set(i, categoria);
                guardarEnArchivo();
                return categoria;
            }
        }
        
        // Si no existe, lanzar excepción
        throw new ErrorPersistenciaException("Categoría no encontrada para actualizar");
    }
}