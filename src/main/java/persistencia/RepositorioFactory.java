// persistencia/RepositorioFactory.java (actualizado final)
package persistencia;

import persistencia.repositorio.RepoAlertas;
import persistencia.repositorio.RepoCategorias;
import persistencia.repositorio.RepoCuentas;
import persistencia.repositorio.RepoGastos;
import persistencia.repositorio.RepoNotificaciones;
import persistencia.repositorio.RepoUsuarios;
import persistencia.repositorio.impl.RepoAlertasJSONImpl;
import persistencia.repositorio.impl.RepoCategoriasJSONImpl;
import persistencia.repositorio.impl.RepoCuentasJSONImpl;
import persistencia.repositorio.impl.RepoGastosJSONImpl;
import persistencia.repositorio.impl.RepoNotificacionesJSONImpl;
import persistencia.repositorio.impl.RepoUsuariosJSONImpl;


public class RepositorioFactory {
    
    // Rutas de los archivos JSON
    private static final String RUTA_USUARIOS = "data/usuarios.json";
    private static final String RUTA_CATEGORIAS = "data/categorias.json";
    private static final String RUTA_GASTOS = "data/gastos.json";
    private static final String RUTA_ALERTAS = "data/alertas.json";
    private static final String RUTA_NOTIFICACIONES = "data/notificaciones.json";
    private static final String RUTA_CUENTAS = "data/cuentas.json";
    
    // Instancias de los repositorios (patrón Singleton)
    private static RepoUsuarios repoUsuarios;
    private static RepoCategorias repoCategorias;
    private static RepoGastos repoGastos;
    private static RepoAlertas repoAlertas;
    private static RepoNotificaciones repoNotificaciones;
    private static RepoCuentas repoCuentas;
    
    private RepositorioFactory() {
        // Constructor privado para evitar instanciación
    }
    
    public static synchronized RepoUsuarios getRepoUsuarios() {
        if (repoUsuarios == null) {
            repoUsuarios = new RepoUsuariosJSONImpl(RUTA_USUARIOS);
        }
        return repoUsuarios;
    }
    
    public static synchronized RepoCategorias getRepoCategorias() {
        if (repoCategorias == null) {
            repoCategorias = new RepoCategoriasJSONImpl(RUTA_CATEGORIAS);
        }
        return repoCategorias;
    }
    
    public static synchronized RepoGastos getRepoGastos() {
        if (repoGastos == null) {
            repoGastos = new RepoGastosJSONImpl(getRepoUsuarios());
        }
        return repoGastos;
    }
    
    public static synchronized RepoAlertas getRepoAlertas() {
        if (repoAlertas == null) {
            repoAlertas = new RepoAlertasJSONImpl(RUTA_ALERTAS);
        }
        return repoAlertas;
    }
    
    public static synchronized RepoNotificaciones getRepoNotificaciones() {
        if (repoNotificaciones == null) {
            repoNotificaciones = new RepoNotificacionesJSONImpl(RUTA_NOTIFICACIONES);
        }
        return repoNotificaciones;
    }
    
    public static synchronized RepoCuentas getRepoCuentas() {
        if (repoCuentas == null) {
            repoCuentas = new RepoCuentasJSONImpl(RUTA_CUENTAS);
        }
        return repoCuentas;
    }
    
    /**
     * Método para reiniciar todas las instancias (útil para pruebas)
     */
    public static void reset() {
        repoUsuarios = null;
        repoCategorias = null;
        repoGastos = null;
        repoAlertas = null;
        repoNotificaciones = null;
        repoCuentas = null;
    }
}