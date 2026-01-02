package controlador;

import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import alerta.Alerta;
import modelo.Categoria;
import modelo.CuentaEquitativa;
import modelo.CuentaGasto;
import modelo.CuentaProporcional;
import modelo.Gasto;
import modelo.Notificacion;
import modelo.Persona;
import modelo.Tipo;
import modelo.Usuario;
import persistencia.RepositorioFactory;
import persistencia.exceptions.ElementoExistenteException;
import persistencia.exceptions.ErrorPersistenciaException;
import persistencia.repositorio.RepoAlertas;
import persistencia.repositorio.RepoCategorias;
import persistencia.repositorio.RepoCuentas;
import persistencia.repositorio.RepoGastos;
import persistencia.repositorio.RepoNotificaciones;
import persistencia.repositorio.RepoUsuarios;
public class Controlador {
	
	private static Controlador unicaInsatancia = new Controlador();
	private Usuario usuarioActual;
	//private Map<String, Usuario> usuarios; // Para almacenar usuarios temporalmente
	//private Map<String, Categoria> categorias; // Para almacenar categorias temporalmente
	
	private final RepoUsuarios repoUsuarios;
    private final RepoCategorias repoCategorias;
    private final RepoGastos repoGastos;
    private final RepoAlertas repoAlertas;
    private final RepoNotificaciones repoNotificaciones;
    private final RepoCuentas repoCuentas;
	
	private Controlador() {
		usuarioActual = null;
		//usuarios = new HashMap<>(); //eliminar esto cuando este la persistencia
		//categorias = new HashMap<>(); // Inicializar categorías
		
        repoUsuarios = RepositorioFactory.getRepoUsuarios();
        repoCategorias = RepositorioFactory.getRepoCategorias();
        repoGastos = RepositorioFactory.getRepoGastos();
        repoAlertas = RepositorioFactory.getRepoAlertas();
        repoNotificaciones = RepositorioFactory.getRepoNotificaciones();
        repoCuentas = RepositorioFactory.getRepoCuentas();
	    
	}
	
	public static Controlador getInstancia() {
		return unicaInsatancia;
	}
	
	public Usuario getUsuarioActual() {
		return usuarioActual;
	}

	public void setUsuarioActual(Usuario usuario) {
		this.usuarioActual = usuario;
	}
	
    public boolean crearUsuario(String nombre, String password) {
        try {
            Usuario nuevoUsuario = new Usuario(nombre, password);
            repoUsuarios.guardar(nuevoUsuario);
            System.out.println("Usuario creado: " + nombre);
            return true;
        } catch (ElementoExistenteException e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        } catch (ErrorPersistenciaException e) {
            System.out.println("Error de persistencia: " + e.getMessage());
            return false;
        }
    }
	
	 public Usuario validarUsuario(String nombre, String password) {
	        // Usa el repositorio en lugar del Map
	        return repoUsuarios.validarUsuario(nombre, password);
	    }
	
	 public boolean logIn(String nombre, String passwd) {
		    Usuario usuario = validarUsuario(nombre, passwd);
		    
		    if(usuario == null) {
		        return false;
		    } else {
		        // Cargar datos relacionados desde los repositorios
		        cargarDatosUsuario(usuario);
		        setUsuarioActual(usuario);
		        return true;
		    }
		}
	 
	 private void cargarDatosUsuarioantiguo(Usuario usuario) {
		    if (usuario == null) return;
		    
		    // 1. Cargar gastos desde repositorio
		    List<Gasto> gastosUsuario = repoGastos.findGastosByUsuarioId(usuario.getId());
		    usuario.getGastos().clear();
		    usuario.getGastos().addAll(gastosUsuario);
		    
		    // 2. Cargar alertas desde repositorio
		    List<Alerta> alertasUsuario = repoAlertas.findAlertasByUsuarioId(usuario.getId());
		    usuario.getAlertas().clear();
		    usuario.getAlertas().addAll(alertasUsuario);
		    
		    // 3. Cargar notificaciones desde repositorio
		    List<Notificacion> notificacionesUsuario = repoNotificaciones.findNotificacionesByUsuarioId(usuario.getId());
		    usuario.getNotificaciones().clear();
		    usuario.getNotificaciones().addAll(notificacionesUsuario);
		    
		    // 4. Cargar cuentas desde repositorio
		    List<CuentaGasto> cuentasUsuario = repoCuentas.findCuentasByUsuarioId(usuario.getId());
		    usuario.getCuentas().clear();
		    usuario.getCuentas().addAll(cuentasUsuario);
		}
	 private void cargarDatosUsuario(Usuario usuario) {
		    if (usuario == null) return;
		    
		    // 1. Cargar gastos desde repositorio
		    List<Gasto> gastosUsuario = repoGastos.findGastosByUsuarioId(usuario.getId());
		    usuario.getGastos().clear();
		    usuario.getGastos().addAll(gastosUsuario);
		    
		    // 2. Cargar alertas desde repositorio
		    usuario.cargarAlertasDesdeRepositorio(repoAlertas);
		    
		    // 3. Cargar notificaciones desde repositorio
		    usuario.cargarNotificacionesDesdeRepositorio(repoNotificaciones);
		    
		    // 4. Cargar cuentas desde repositorio
		    usuario.cargarCuentasDesdeRepositorio(repoCuentas);
		}
	  
	 public void crearCategoria(String nombre, String descripcion) {
	        try {
	            Categoria categoria = new Categoria(nombre, descripcion);
	            repoCategorias.guardar(categoria);
	            System.out.println("Categoría creada: " + nombre);
	        } catch (ElementoExistenteException e) {
	            System.out.println("Error: " + e.getMessage());
	        } catch (ErrorPersistenciaException e) {
	            System.out.println("Error de persistencia: " + e.getMessage());
	        }
	    }
	 
	 /////////////////////////////GASTOS////////////////////////////////////////////////
	    public void crearGasto(double cantidad, Categoria categoria, String descripcion) {
	        if (usuarioActual == null) return;
	        
	        try {
	            Gasto gasto = new Gasto(cantidad, categoria, descripcion);
	            repoGastos.guardarGasto(gasto, usuarioActual.getId());
	            
	            // Actualizar el usuario actual en memoria
	           // usuarioActual.agregarGasto(gasto);
	            
	            System.out.println("Gasto añadido: " + cantidad + "€ en " + categoria.getNombre());
	        } catch (ElementoExistenteException e) {
	            System.out.println("Error: " + e.getMessage());
	        } catch (ErrorPersistenciaException e) {
	            System.out.println("Error de persistencia: " + e.getMessage());
	        }
	    }
	    

	    public List<Categoria> getCategorias() {
	        return repoCategorias.getAll();
	    }
	    
	    public Categoria getCategoriaPorNombre(String nombre) {
	        return repoCategorias.findByNombre(nombre);
	    }
	 
	    public List<Gasto> getGastos() {
	        if (usuarioActual != null) {
	            // Obtener del repositorio en lugar de memoria
	            return repoGastos.findGastosByUsuarioId(usuarioActual.getId());
	        }
	        return new ArrayList<>();
	    }
		    
	    public List<Gasto> getGastosPorCategoria(String nombreCategoria) {
	        if (usuarioActual == null) {
	            return new ArrayList<>();
	        }
	        
	        Categoria categoria = repoCategorias.findByNombre(nombreCategoria);
	        if (categoria == null) return new ArrayList<>();
	        
	        return repoGastos.findGastosByCategoria(categoria, usuarioActual.getId());
	    }
		    
	    public List<Gasto> getGastosPorMeses(Set<Integer> meses) {
	        if (usuarioActual == null) {
	            return new ArrayList<>();
	        }
	        
	        List<Gasto> todosGastos = repoGastos.findGastosByUsuarioId(usuarioActual.getId());
	        return todosGastos.stream()
	            .filter(gasto -> meses.contains(gasto.getMes()))
	            .collect(Collectors.toList());
	    }
	    
	  public List<Gasto> getGastosPorCategoriaYMeses(String categoria, Set<Integer> meses) {
	      if (usuarioActual == null) {
	          return new ArrayList<>();
	      }
	        
	      return usuarioActual.getGastos().stream()
	          .filter(gasto -> (categoria == null || gasto.getCategoria().getNombre().equals(categoria)) &&
	                          (meses.isEmpty() || meses.contains(gasto.getMes())))
	          .collect(Collectors.toList());
	  }
	  //////////////////////////MODIFICAR GASTOS///////////////////////////////////////  
	  public boolean borrarGasto(Gasto gasto) {
		    if (usuarioActual != null) {
		        try {
		            // 1. Eliminar del repositorio
		            repoGastos.eliminarGasto(gasto, usuarioActual.getId());
		            // 2. Eliminar de memoria
		            //usuarioActual.getGastos().remove(gasto);
		            return true;
		        } catch (ErrorPersistenciaException e) {
		            System.out.println("Error al eliminar gasto: " + e.getMessage());
		            return false;
		        }
		    }
		    return false;
		}
	  
	  public boolean actualizarGasto(Gasto gastoOriginal, Gasto gastoActualizado) {
		    if (usuarioActual != null) {
		        try {
		            // 1. Copiar el ID del gasto original al actualizado
		            gastoActualizado.setId(gastoOriginal.getId());
		            
		            // 2. Mantener otras propiedades importantes
		            gastoActualizado.setFecha(gastoOriginal.getFecha());
		            gastoActualizado.setUsuarioId(usuarioActual.getId());
		            gastoActualizado.setPagador(gastoOriginal.getPagador());
		            gastoActualizado.setCuenta(gastoOriginal.getCuenta());
		            gastoActualizado.setPagadorId(gastoOriginal.getPagadorId());
		            gastoActualizado.setCuentaId(gastoOriginal.getCuentaId());
		            
		            // 3. Actualizar en el repositorio de persistencia
		            repoGastos.actualizarGasto(gastoActualizado, usuarioActual.getId());
		            
		            // 4. Actualizar en memoria
		            
		            int index = usuarioActual.getGastos().indexOf(gastoOriginal);
		            if (index != -1) {
		                usuarioActual.getGastos().set(index, gastoActualizado);
		                return true;
		            }
		            
		            return true;
		            
		        } catch (ErrorPersistenciaException e) {
		            System.out.println("Error al actualizar gasto: " + e.getMessage());
		            return false;
		        }
		    }
		    return false;
		}
	  ///////////////////////////////ALERTAS////////////////////////////////////////
	  public void crearAlerta(Tipo tipo, double limite, Categoria categoria) {
	        if (usuarioActual == null) return;
	        
	        try {
	            Alerta alerta;
	            if (categoria == null) {
	                alerta = new Alerta(tipo, limite);
	            } else {
	                alerta = new Alerta(tipo, limite, categoria);
	            }
	            
	            repoAlertas.guardarAlerta(alerta, usuarioActual.getId());
	            
	            // También actualizar en memoria si es necesario
	            usuarioActual.getAlertas().add(alerta);
	            
	            System.out.println("Alerta creada: " + alerta.getDescripcion());
	        } catch (Exception e) {
	            System.out.println("Error al crear alerta: " + e.getMessage());
	        }
	    }

    public void eliminarAlerta(Alerta alerta) {
        if (usuarioActual == null) return;
        
        try {
            repoAlertas.eliminarAlerta(alerta, usuarioActual.getId());
            usuarioActual.getAlertas().remove(alerta);
        } catch (Exception e) {
            System.out.println("Error al eliminar alerta: " + e.getMessage());
        }
    }
	    
	    public List<Alerta> getAlertas() {
	        if (usuarioActual == null) {
	            return new ArrayList<>();
	        }
	        
	        // Obtener del repositorio
	        return repoAlertas.findAlertasByUsuarioId(usuarioActual.getId());
	    }
	    
	    public List<Alerta> getAlertasActivas() {
	        if (usuarioActual == null) {
	            return new ArrayList<>();
	        }
	        
	        return repoAlertas.findAlertasActivasByUsuarioId(usuarioActual.getId());
	    }
	   
	    public void setActiva(Alerta alerta) {
	        if (usuarioActual == null) return;
	        
	        try {
	            alerta.setActiva(!alerta.isActiva());
	            repoAlertas.actualizarAlerta(alerta, usuarioActual.getId());
	        } catch (Exception e) {
	            System.out.println("Error al actualizar alerta: " + e.getMessage());
	        }
	    }
	    
	    public void actualizarAlerta(Alerta alerta) {
	        if (usuarioActual == null) return;
	        
	        try {
	            repoAlertas.actualizarAlerta(alerta, usuarioActual.getId());
	            // También actualizar en memoria si es necesario
	        } catch (ErrorPersistenciaException e) {
	            System.out.println("Error al actualizar alerta: " + e.getMessage());
	        }
	    }
	    
	  ///////////////////////////NOTIFICACIONES///////////////////////////////
	    public void agregarNotificacion(String mensaje, Alerta alerta) {
	        if (usuarioActual == null) return;
	        
	        try {
	            Notificacion notificacion = new Notificacion(mensaje, alerta);
	            repoNotificaciones.guardarNotificacion(notificacion, usuarioActual.getId());
	            
	            // También agregar en memoria
	            usuarioActual.agregarNotificacion(notificacion);
	        } catch (Exception e) {
	            System.out.println("Error al agregar notificación: " + e.getMessage());
	        }
	    }
	    
	    public List<Notificacion> getNotificaciones() {
	        if (usuarioActual == null) {
	            return new ArrayList<>();
	        }
	        
	        return repoNotificaciones.findNotificacionesByUsuarioId(usuarioActual.getId());
	    }
	    
	    public List<Notificacion> getNotificacionesNoLeidas() {
	        if (usuarioActual == null) {
	            return new ArrayList<>();
	        }
	        
	        return repoNotificaciones.findNotificacionesNoLeidasByUsuarioId(usuarioActual.getId());
	    }
	    
	    public void marcarTodasComoLeidas() {
	        if (usuarioActual == null) return;
	        
	        try {
	            repoNotificaciones.marcarTodasComoLeidas(usuarioActual.getId());
	            
	            // También actualizar en memoria
	            for (Notificacion n : usuarioActual.getNotificaciones()) {
	                n.marcarComoLeida();
	            }
	        } catch (Exception e) {
	            System.out.println("Error al marcar notificaciones: " + e.getMessage());
	        }
	    }
	    
	    public void marcarComoLeida(Notificacion notificacion) {
	        if (usuarioActual == null) return;
	        
	        try {
	            notificacion.marcarComoLeida();
	            repoNotificaciones.actualizarNotificacion(notificacion, usuarioActual.getId());
	        } catch (Exception e) {
	            System.out.println("Error al actualizar notificación: " + e.getMessage());
	        }
	    }
	    
	    public void actualizarNotificacion(Notificacion notificacion) {
	        if (usuarioActual == null) return;
	        
	        try {
	            repoNotificaciones.actualizarNotificacion(notificacion, usuarioActual.getId());
	        } catch (ErrorPersistenciaException e) {
	            System.out.println("Error al actualizar notificación: " + e.getMessage());
	        }
	    }
	  ////////////////////////////////////VERIFICACION ALERTAS////////////////////////////
	    public void verificarAlertas() {
	        if (usuarioActual == null) return;
	        
	        List<Gasto> gastos = getGastos(); // Ahora usa repositorio
	        List<Alerta> alertasActivas = getAlertasActivas();
	        
	        for (Alerta alerta : alertasActivas) {
	            verificarAlertaIndividual(alerta, gastos);
	        }
	    }
	    
	    private void verificarAlertaIndividual(Alerta alerta, List<Gasto> gastos) {
	        if (alerta.estaSuperada(gastos)) {
	            generarNotificacionAlerta(alerta, gastos);
	        }
	    }
	    
	    private void generarNotificacionAlerta(Alerta alerta, List<Gasto> gastos) {
	        String mensaje = alerta.getMensajeNotificacion(gastos);
	        agregarNotificacion(mensaje, alerta);
	        System.out.println("Notificación generada: " + mensaje);
	    }
	    
	    // Método para verificar alertas cada vez que se añade un gasto
	    public void crearGastoConVerificacion(double cantidad, Categoria categoria, String descripcion) {
	        crearGasto(cantidad, categoria, descripcion);
	        verificarAlertas(); // Verificar alertas después de crear un gasto
	    }
	    
	    
	    ///////////////////////////////////CUENTASS///////////////////////////////////////
	    public CuentaEquitativa crearCuentaEquitativa(String nombre, List<String> nombresPersonas) {
	        if (usuarioActual == null) return null;
	        
	        try {
	            CuentaEquitativa cuenta = new CuentaEquitativa(nombre);
	            
	            // Crear y agregar personas
	            for (String nombrePersona : nombresPersonas) {
	                Persona persona = new Persona(nombrePersona, 0.0);
	                cuenta.agregarPersona(persona);
	            }
	            
	            repoCuentas.guardarCuenta(cuenta, usuarioActual.getId());
	            
	            // También actualizar en memoria
	            usuarioActual.agregarCuenta(cuenta);
	            
	            System.out.println("Cuenta equitativa creada: " + nombre + " con " + nombresPersonas.size() + " personas");
	            return cuenta;
	            
	        } catch (Exception e) {
	            System.out.println("Error al crear cuenta equitativa: " + e.getMessage());
	            return null;
	        }
	    }
	    
	    public CuentaProporcional crearCuentaProporcional(String nombre, Map<String, Double> porcentajes) {
	        if (usuarioActual == null) return null;
	        
	        try {
	            CuentaProporcional cuenta = new CuentaProporcional(nombre);
	            
	            // Crear personas y mapear porcentajes
	            Map<Persona, Double> porcentajesPersonas = new HashMap<>();
	            for (Map.Entry<String, Double> entry : porcentajes.entrySet()) {
	                Persona persona = new Persona(entry.getKey(), 0.0);
	                // Asignar ID temporal
	                persona.setId(porcentajesPersonas.size() + 1);
	                cuenta.agregarPersona(persona);
	                porcentajesPersonas.put(persona, entry.getValue());
	            }
	            
	            // Establecer porcentajes usando el nuevo método
	            if (cuenta.establecerPorcentajes(porcentajesPersonas)) {
	                repoCuentas.guardarCuenta(cuenta, usuarioActual.getId());
	                
	                // También actualizar en memoria
	                usuarioActual.agregarCuenta(cuenta);
	                
	                System.out.println("Cuenta proporcional creada: " + nombre);
	                return cuenta;
	            } else {
	                System.out.println("Error: Los porcentajes no suman 100%");
	                return null;
	            }
	            
	        } catch (Exception e) {
	            System.out.println("Error al crear cuenta proporcional: " + e.getMessage());
	            return null;
	        }
	    }
	    
	    public boolean agregarGastoACuenta(double cantidad, Categoria categoria, String descripcion, 
                String nombreCuenta, String nombrePagador) {
				if (usuarioActual == null) return false;
				
					try {
						CuentaGasto cuenta = repoCuentas.findCuentaByNombre(nombreCuenta, usuarioActual.getId());
				if (cuenta == null) {
					System.out.println("Error: Cuenta no encontrada");
					return false;
				}
				
				Persona pagador = cuenta.getPersonaPorNombre(nombrePagador);
				if (pagador == null) {
					System.out.println("Error: Persona no encontrada en la cuenta");
					return false;
				}
				
				// Crear el gasto - NO asignarlo al usuario
				Gasto gasto = new Gasto(cantidad, categoria, descripcion, pagador, cuenta);
				gasto.setUsuarioId(usuarioActual.getId());
				
				// IMPORTANTE: NO agregar a repoGastos - solo a la cuenta
				// repoGastos.guardarGasto(gasto, usuarioActual.getId()); // ← ELIMINA ESTA LÍNEA
				
				// Solo agregar a la cuenta
				cuenta.agregarGasto(gasto, pagador);
				
				// Actualizar solo la cuenta en el repositorio
				repoCuentas.actualizarCuenta(cuenta, usuarioActual.getId());
				
				System.out.println("Gasto agregado a cuenta compartida: " + cantidad + "€ pagado por " + nombrePagador);
				return true;
				
				} catch (Exception e) {
				System.out.println("Error al agregar gasto a cuenta: " + e.getMessage());
				return false;
				}
		}
	    
	    public List<CuentaGasto> getCuentas() {
	        if (usuarioActual != null) {
	            return repoCuentas.findCuentasByUsuarioId(usuarioActual.getId());
	        }
	        return new ArrayList<>();
	    }
	    
	    public List<Persona> getPersonasDeCuenta(String nombreCuenta) {
	        if (usuarioActual == null) return new ArrayList<>();
	        
	        CuentaGasto cuenta = repoCuentas.findCuentaByNombre(nombreCuenta, usuarioActual.getId());
	        if (cuenta != null) {
	            return cuenta.getPersonas();
	        }
	        return new ArrayList<>();
	    }
	    
	    public String getResumenCuenta(String nombreCuenta) {
	        if (usuarioActual == null) return "Usuario no autenticado";
	        
	        CuentaGasto cuenta = repoCuentas.findCuentaByNombre(nombreCuenta, usuarioActual.getId());
	        if (cuenta == null) {
	            return "Cuenta no encontrada";
	        }
	        
	        StringBuilder sb = new StringBuilder();
	        sb.append("=== RESUMEN CUENTA: ").append(cuenta.getNombre()).append(" ===\n");
	        sb.append("Tipo: ").append(cuenta.getTipo()).append("\n");
	        sb.append("Total gastado: ").append(String.format("%.2f", cuenta.getTotalGastado())).append("€\n");
	        sb.append("Número de gastos: ").append(cuenta.getGastos().size()).append("\n");
	        sb.append("\n=== SALDOS ===\n");
	        
	        for (Persona persona : cuenta.getPersonas()) {
	            String saldoFormato = String.format("%.2f", persona.getSaldo());
	            String estado = persona.getSaldo() > 0 ? " (DEBEN)" : persona.getSaldo() < 0 ? " (DEBE)" : " (A PUNTO)";
	            sb.append(String.format("- %s: %s€%s\n", persona.getNombre(), saldoFormato, estado));
	        }
	        
	        // Información específica según el tipo
	        if (cuenta instanceof CuentaEquitativa) {
	            sb.append("\n").append(((CuentaEquitativa) cuenta).getInformacionDistribucion());
	        } else if (cuenta instanceof CuentaProporcional) {
	            sb.append("\n").append(((CuentaProporcional) cuenta).getInformacionDistribucion());
	        }
	        
	        return sb.toString();
	    }
	    
	    public boolean eliminarCuenta(String nombreCuenta) {
	        if (usuarioActual == null) return false;
	        
	        try {
	            CuentaGasto cuenta = repoCuentas.findCuentaByNombre(nombreCuenta, usuarioActual.getId());
	            if (cuenta != null) {
	                // Eliminar los gastos asociados de la cuenta
	                for (Gasto gasto : cuenta.getGastos()) {
	                    repoGastos.eliminarGasto(gasto, usuarioActual.getId());
	                }
	                
	                // Eliminar la cuenta
	                repoCuentas.eliminarCuenta(cuenta, usuarioActual.getId());
	                
	                // Actualizar en memoria
	                usuarioActual.eliminarCuenta(cuenta);
	                
	                return true;
	            }
	            return false;
	            
	        } catch (Exception e) {
	            System.out.println("Error al eliminar cuenta: " + e.getMessage());
	            return false;
	        }
	    }
	    

	  
	  //////////////////////////BORRAR CUANDO ESTE LA PERSISTENCIA//////////////////////////////////
		
		 public void crearGasto(double cantidad, LocalDate fecha, Categoria categoria, String descripcion) {
		        Gasto gasto = new Gasto(cantidad, fecha, categoria, descripcion);
		        
		        // Simplemente añadimos el gasto a la lista del usuario actual
		        if (usuarioActual != null) {
		            usuarioActual.getGastos().add(gasto);
		            System.out.println("Gasto añadido: " + cantidad + "€ en " + categoria.getNombre());
		        }
		    }
		
	    // ACTUALIZA el método de inicialización:  
		 
		 
		
	    public void inicializarDatosDemo() {
	        try {
	            // Crear usuario
	        	crearUsuario("Lucia", "1234");

	            // Obtener usuario desde repositorio
	            Usuario lucia = repoUsuarios.findByNombre("Lucia");
	            if (lucia != null) {
	                setUsuarioActual(lucia);
	                
	                // Obtener categorías desde repositorio
	                Categoria comida = repoCategorias.findByNombre("comida");
	                Categoria transporte = repoCategorias.findByNombre("transporte");
	                Categoria entretenimiento = repoCategorias.findByNombre("entretenimiento");
	                Categoria gato = repoCategorias.findByNombre("gato");
	                Categoria cosplay = repoCategorias.findByNombre("cosplay");
	                
	                // Agregar gastos usando el repositorio
	                if (comida != null) {
	                    Gasto gasto1 = new Gasto(26.50, gato, "comida gato");
	                    gasto1.setFecha(LocalDate.of(2023, 1, 10));
	                    repoGastos.guardarGasto(gasto1, lucia.getId());
	                    
	                    Gasto gasto2 = new Gasto(35.37, cosplay, "Tela azul cielo");
	                    repoGastos.guardarGasto(gasto2, lucia.getId());
	                }
	                
	                // ... agregar más gastos según sea necesario
	                
	                setUsuarioActual(null);
	            }
	        } catch (Exception e) {
	            System.out.println("Error en inicialización demo: " + e.getMessage());
	        }
	    }
		 

	  
}
