package persistencia.repositorio;

import java.util.List;
import modelo.Usuario;
import persistencia.exceptions.ElementoExistenteException;
import persistencia.exceptions.ElementoNoEncontradoException;
import persistencia.exceptions.ErrorPersistenciaException;

public interface RepoUsuarios extends Repositorio<Usuario, Integer> {
    
    /**
     * Busca un usuario por su nombre
     * @param nombre Nombre del usuario a buscar
     * @return Usuario encontrado o null si no existe
     */
    Usuario findByNombre(String nombre);
    
    /**
     * Valida las credenciales de un usuario
     * @param nombre Nombre del usuario
     * @param password Contraseña del usuario
     * @return Usuario si las credenciales son válidas, null en caso contrario
     */
    Usuario validarUsuario(String nombre, String password);
    
    /**
     * Verifica si existe un usuario con el nombre dado
     * @param nombre Nombre a verificar
     * @return true si existe, false en caso contrario
     */
    boolean existeNombre(String nombre);
}