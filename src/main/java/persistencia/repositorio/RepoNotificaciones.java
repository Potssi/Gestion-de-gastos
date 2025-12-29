// persistencia/repositorio/RepoNotificaciones.java
package persistencia.repositorio;

import java.util.List;
import modelo.Notificacion;
import persistencia.exceptions.ElementoExistenteException;
import persistencia.exceptions.ElementoNoEncontradoException;
import persistencia.exceptions.ErrorPersistenciaException;

public interface RepoNotificaciones {
    
    /**
     * Guarda una notificación asociada a un usuario
     * @param notificacion Notificación a guardar
     * @param usuarioId ID del usuario propietario
     * @throws ElementoExistenteException si la notificación ya existe
     * @throws ErrorPersistenciaException si hay error de persistencia
     */
    void guardarNotificacion(Notificacion notificacion, int usuarioId) throws ElementoExistenteException, ErrorPersistenciaException;
    
    /**
     * Elimina una notificación de un usuario
     * @param notificacion Notificación a eliminar
     * @param usuarioId ID del usuario propietario
     * @throws ErrorPersistenciaException si hay error de persistencia
     */
    void eliminarNotificacion(Notificacion notificacion, int usuarioId) throws ErrorPersistenciaException;
    
    /**
     * Actualiza una notificación de un usuario
     * @param notificacion Notificación actualizada
     * @param usuarioId ID del usuario propietario
     * @return Notificación actualizada
     * @throws ErrorPersistenciaException si hay error de persistencia
     */
    Notificacion actualizarNotificacion(Notificacion notificacion, int usuarioId) throws ErrorPersistenciaException;
    
    /**
     * Obtiene todas las notificaciones de un usuario
     * @param usuarioId ID del usuario
     * @return Lista de notificaciones del usuario
     */
    List<Notificacion> findNotificacionesByUsuarioId(int usuarioId);
    
    /**
     * Obtiene las notificaciones no leídas de un usuario
     * @param usuarioId ID del usuario
     * @return Lista de notificaciones no leídas
     */
    List<Notificacion> findNotificacionesNoLeidasByUsuarioId(int usuarioId);
    
    /**
     * Marca todas las notificaciones de un usuario como leídas
     * @param usuarioId ID del usuario
     * @throws ErrorPersistenciaException si hay error de persistencia
     */
    void marcarTodasComoLeidas(int usuarioId) throws ErrorPersistenciaException;
}