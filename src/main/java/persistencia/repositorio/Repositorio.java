package persistencia.repositorio;

import java.util.List;
import persistencia.exceptions.ElementoExistenteException;
import persistencia.exceptions.ElementoNoEncontradoException;
import persistencia.exceptions.ErrorPersistenciaException;

public interface Repositorio<T, ID> {
    
    /**
     * Devuelve una lista con todos los elementos cargados
     * @return Lista de elementos
     */
    List<T> getAll();
    
    /**
     * Busca un elemento por su ID y lo devuelve
     * @param id ID del elemento a buscar
     * @return Elemento encontrado
     * @throws ElementoNoEncontradoException si no encuentra el elemento
     */
    T findById(ID id) throws ElementoNoEncontradoException;
    
    /**
     * Añade un elemento al repositorio
     * @param elemento Elemento a añadir
     * @throws ElementoExistenteException si existe un elemento igual en el repositorio
     * @throws ErrorPersistenciaException si hay un error de persistencia
     */
    void guardar(T elemento) throws ElementoExistenteException, ErrorPersistenciaException;
    
    /**
     * Elimina un elemento del repositorio
     * @param elemento Elemento a eliminar
     * @throws ErrorPersistenciaException si hay un error de persistencia
     */
    void eliminar(T elemento) throws ErrorPersistenciaException;
    
    /**
     * Actualiza un elemento en el repositorio
     * @param elemento Elemento a actualizar
     * @return Elemento actualizado
     * @throws ErrorPersistenciaException si hay un error de persistencia
     */
    T actualizar(T elemento) throws ErrorPersistenciaException;
}