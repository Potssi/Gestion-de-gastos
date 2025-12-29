// persistencia/repositorio/RepoCuentas.java
package persistencia.repositorio;

import java.util.List;
import modelo.CuentaGasto;
import modelo.Usuario;
import persistencia.exceptions.ElementoExistenteException;
import persistencia.exceptions.ElementoNoEncontradoException;
import persistencia.exceptions.ErrorPersistenciaException;

public interface RepoCuentas {
    
    /**
     * Guarda una cuenta asociada a un usuario
     * @param cuenta Cuenta a guardar
     * @param usuarioId ID del usuario propietario
     * @throws ElementoExistenteException si la cuenta ya existe
     * @throws ErrorPersistenciaException si hay error de persistencia
     */
    void guardarCuenta(CuentaGasto cuenta, int usuarioId) throws ElementoExistenteException, ErrorPersistenciaException;
    
    /**
     * Elimina una cuenta de un usuario
     * @param cuenta Cuenta a eliminar
     * @param usuarioId ID del usuario propietario
     * @throws ErrorPersistenciaException si hay error de persistencia
     */
    void eliminarCuenta(CuentaGasto cuenta, int usuarioId) throws ErrorPersistenciaException;
    
    /**
     * Actualiza una cuenta de un usuario
     * @param cuenta Cuenta actualizada
     * @param usuarioId ID del usuario propietario
     * @return Cuenta actualizada
     * @throws ErrorPersistenciaException si hay error de persistencia
     */
    CuentaGasto actualizarCuenta(CuentaGasto cuenta, int usuarioId) throws ErrorPersistenciaException;
    
    /**
     * Obtiene todas las cuentas de un usuario
     * @param usuarioId ID del usuario
     * @return Lista de cuentas del usuario
     */
    List<CuentaGasto> findCuentasByUsuarioId(int usuarioId);
    
    /**
     * Busca una cuenta por código y usuario
     * @param codigo Código de la cuenta
     * @param usuarioId ID del usuario propietario
     * @return Cuenta encontrada o null
     */
    CuentaGasto findCuentaByCodigo(int codigo, int usuarioId);
    
    /**
     * Busca una cuenta por nombre y usuario
     * @param nombre Nombre de la cuenta
     * @param usuarioId ID del usuario propietario
     * @return Cuenta encontrada o null
     */
    CuentaGasto findCuentaByNombre(String nombre, int usuarioId);
    
    /**
     * Verifica si existe una cuenta con el mismo nombre para un usuario
     * @param nombre Nombre a verificar
     * @param usuarioId ID del usuario
     * @return true si existe, false en caso contrario
     */
    boolean existeNombre(String nombre, int usuarioId);
}