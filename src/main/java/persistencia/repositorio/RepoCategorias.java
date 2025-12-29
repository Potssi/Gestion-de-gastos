package persistencia.repositorio;

import java.util.List;
import modelo.Categoria;
import persistencia.exceptions.ElementoExistenteException;
import persistencia.exceptions.ElementoNoEncontradoException;
import persistencia.exceptions.ErrorPersistenciaException;

public interface RepoCategorias extends Repositorio<Categoria, Integer> {
    
    /**
     * Busca una categoría por su nombre
     * @param nombre Nombre de la categoría a buscar
     * @return Categoría encontrada o null si no existe
     */
    Categoria findByNombre(String nombre);
    
    /**
     * Verifica si existe una categoría con el nombre dado
     * @param nombre Nombre a verificar
     * @return true si existe, false en caso contrario
     */
    boolean existeNombre(String nombre);
}