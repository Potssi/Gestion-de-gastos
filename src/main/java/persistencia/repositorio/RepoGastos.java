package persistencia.repositorio;

import java.util.List;
import modelo.Categoria;
import modelo.Gasto;
import persistencia.exceptions.ElementoExistenteException;
import persistencia.exceptions.ElementoNoEncontradoException;
import persistencia.exceptions.ErrorPersistenciaException;

/**
 * Repositorio especializado para operaciones con gastos
 * Los gastos se persisten dentro de los usuarios, por lo que
 * muchas operaciones requieren el ID del usuario
 */
public interface RepoGastos {
    
    /**
     * Guarda un gasto asociado a un usuario
     * @param gasto Gasto a guardar
     * @param usuarioId ID del usuario propietario
     * @throws ElementoExistenteException si el gasto ya existe
     * @throws ErrorPersistenciaException si hay error de persistencia
     */
    void guardarGasto(Gasto gasto, int usuarioId) throws ElementoExistenteException, ErrorPersistenciaException;
    
    /**
     * Elimina un gasto de un usuario
     * @param gasto Gasto a eliminar
     * @param usuarioId ID del usuario propietario
     * @throws ErrorPersistenciaException si hay error de persistencia
     */
    void eliminarGasto(Gasto gasto, int usuarioId) throws ErrorPersistenciaException;
    
    /**
     * Actualiza un gasto de un usuario
     * @param gasto Gasto actualizado
     * @param usuarioId ID del usuario propietario
     * @return Gasto actualizado
     * @throws ErrorPersistenciaException si hay error de persistencia
     */
    Gasto actualizarGasto(Gasto gasto, int usuarioId) throws ErrorPersistenciaException;
    
    /**
     * Busca gastos por categoría de un usuario específico
     * @param categoria Categoría para filtrar
     * @param usuarioId ID del usuario
     * @return Lista de gastos de la categoría
     */
    List<Gasto> findGastosByCategoria(Categoria categoria, int usuarioId);
    
    /**
     * Busca gastos por mes y año de un usuario específico
     * @param mes Mes (1-12)
     * @param año Año
     * @param usuarioId ID del usuario
     * @return Lista de gastos del mes/año
     */
    List<Gasto> findGastosByMesYAnio(int mes, int año, int usuarioId);
    
    /**
     * Obtiene todos los gastos de un usuario específico
     * @param usuarioId ID del usuario
     * @return Lista de gastos del usuario
     */
    List<Gasto> findGastosByUsuarioId(int usuarioId);
}