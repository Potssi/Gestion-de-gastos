// persistencia/repositorio/RepoAlertas.java
package persistencia.repositorio;

import java.util.List;
import alerta.Alerta;
import modelo.Tipo;
import persistencia.exceptions.ElementoExistenteException;
import persistencia.exceptions.ElementoNoEncontradoException;
import persistencia.exceptions.ErrorPersistenciaException;

public interface RepoAlertas {
    
    /**
     * Guarda una alerta asociada a un usuario
     * @param alerta Alerta a guardar
     * @param usuarioId ID del usuario propietario
     * @throws ElementoExistenteException si la alerta ya existe
     * @throws ErrorPersistenciaException si hay error de persistencia
     */
    void guardarAlerta(Alerta alerta, int usuarioId) throws ElementoExistenteException, ErrorPersistenciaException;
    
    /**
     * Elimina una alerta de un usuario
     * @param alerta Alerta a eliminar
     * @param usuarioId ID del usuario propietario
     * @throws ErrorPersistenciaException si hay error de persistencia
     */
    void eliminarAlerta(Alerta alerta, int usuarioId) throws ErrorPersistenciaException;
    
    /**
     * Actualiza una alerta de un usuario
     * @param alerta Alerta actualizada
     * @param usuarioId ID del usuario propietario
     * @return Alerta actualizada
     * @throws ErrorPersistenciaException si hay error de persistencia
     */
    Alerta actualizarAlerta(Alerta alerta, int usuarioId) throws ErrorPersistenciaException;
    
    /**
     * Obtiene todas las alertas de un usuario
     * @param usuarioId ID del usuario
     * @return Lista de alertas del usuario
     */
    List<Alerta> findAlertasByUsuarioId(int usuarioId);
    
    /**
     * Obtiene las alertas activas de un usuario
     * @param usuarioId ID del usuario
     * @return Lista de alertas activas
     */
    List<Alerta> findAlertasActivasByUsuarioId(int usuarioId);
    
    /**
     * Busca alertas por tipo de un usuario
     * @param tipo Tipo de alerta
     * @param usuarioId ID del usuario
     * @return Lista de alertas del tipo especificado
     */
    List<Alerta> findAlertasByTipo(Tipo tipo, int usuarioId);
}