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

public class Controlador {
	
	private static Controlador unicaInsatancia = new Controlador();
	private Usuario usuarioActual;
	private Map<String, Usuario> usuarios; // Para almacenar usuarios temporalmente
	private Map<String, Categoria> categorias; // Para almacenar categorias temporalmente
	
	private Controlador() {
		usuarioActual = null;
		usuarios = new HashMap<>(); //eliminar esto cuando este la persistencia
		categorias = new HashMap<>(); // Inicializar categorías
	    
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
	
	public void crearUsuario(String nombre, String password) {
		Usuario nuevoUsuario = new Usuario(nombre, password);
        usuarios.put(nombre, nuevoUsuario);
	}
	
	public Usuario validarUsuario(String nombre, String password) {
		Usuario usuario = usuarios.get(nombre);
		
		if(usuario != null && usuario.validarPasswd(password)) {
			return usuario;
		}
		return null;
		//return repoUsuarios.validarUsuario(password);
	}
	
	 public boolean logIn(String nombre, String passwd) {
	        Usuario usuario = validarUsuario(nombre, passwd);
	        
	        if(usuario == null) {
	            return false;
	        } else {
	            setUsuarioActual(usuario);
	            return true;
	        }
	    }
	 
	 public void crearCategoria(String nombre, String descripcion) {
			Categoria categoria = new Categoria(nombre, descripcion);
	        categorias.put(nombre, categoria);
		}
	 /////////////////////////////GASTOS////////////////////////////////////////////////
	 public void crearGasto(double cantidad, Categoria categoria, String descripcion) {
	        Gasto gasto = new Gasto(cantidad, categoria, descripcion);
	        
	        // Simplemente añadimos el gasto a la lista del usuario actual
	        if (usuarioActual != null) {
	            usuarioActual.getGastos().add(gasto);
	            System.out.println("Gasto añadido: " + cantidad + "€ en " + categoria.getNombre());
	            
	        }
	    }	 	  
	 
	 public Map<String, Categoria> getCategorias() {
	        return categorias;
	    }
	 
	 public List<Gasto> getGastos() {
	        if (usuarioActual != null) {
	            return usuarioActual.getGastos();
	        }
	        return new java.util.ArrayList<>(); // Lista vacía si no hay usuario
	    }
	    
	  public List<Gasto> getGastosPorCategoria(String nombreCategoria) {
	      if (usuarioActual == null) {
	          return new java.util.ArrayList<>();
	      }
	        
	      return usuarioActual.getGastos().stream()
	          .filter(gasto -> gasto.getCategoria().getNombre().equals(nombreCategoria))
	          .collect(java.util.stream.Collectors.toList());
	  }
	    
	  public List<Gasto> getGastosPorMeses(Set<Integer> meses) {
	      if (usuarioActual == null) {
	          return new ArrayList<>();
	      }
	        
	      return usuarioActual.getGastos().stream()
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
	    	  usuarioActual.getGastos().remove(gasto);    	
	    	  return true;
	          
	      }
	      return false;
	  }
	  
	  public boolean actualizarGasto(Gasto gastoOriginal, Gasto gastoActualizado) {
	      if (usuarioActual != null) {
	          int index = usuarioActual.getGastos().indexOf(gastoOriginal);
	          if (index != -1) {
	              usuarioActual.getGastos().set(index, gastoActualizado);	           
	              return true;
	          }
	      }
	      return false;
	  }
	  ///////////////////////////////ALERTAS////////////////////////////////////////
	  public void crearAlerta(Tipo tipo, double limite, Categoria categoria) {
	        if (usuarioActual != null) {
	            Alerta alerta;
	            if (categoria == null) {
	                alerta = new Alerta(tipo, limite);
	            } else {
	                alerta = new Alerta(tipo, limite, categoria);
	            }
	            usuarioActual.getAlertas().add(alerta);
	            System.out.println("Alerta creada: " + alerta.getDescripcion());
	        }
	    }

	  public void eliminarAlerta(Alerta alerta) {
	        if (usuarioActual != null) {
	            usuarioActual.getAlertas().remove(alerta);
	        }
	    }
	    
	  public List<Alerta> getAlertas() {
		  if (usuarioActual != null) {
			  return usuarioActual.getAlertas();
			  }
		  return new ArrayList<>();
		  
	  }
	    
	  public List<Alerta> getAlertasActivas() {
		  return getAlertas().stream()
				  .filter(Alerta::isActiva)
				  .collect(Collectors.toList());
	    }
	   
	  public void setActiva (Alerta alerta) {
		  alerta.setActiva(!alerta.isActiva());
	  }
	    
	  ///////////////////////////NOTIFICACIONES///////////////////////////////
	    public void agregarNotificacion(String mensaje, Alerta alerta) {
	        if (usuarioActual != null) {
	            Notificacion notificacion = new Notificacion(mensaje, alerta);
	            usuarioActual.agregarNotificacion(notificacion);
	        }
	    }
	    
	    public List<Notificacion> getNotificaciones() {
	        if (usuarioActual != null) {
	            return usuarioActual.getNotificaciones();
	        }
	        return new ArrayList<>();
	    }
	    
	    public List<Notificacion> getNotificacionesNoLeidas() {
	        return getNotificaciones().stream()
	            .filter(n -> !n.isLeida())
	            .collect(Collectors.toList());
	    }
	    
	    public void marcarTodasComoLeidas() {
	        for (Notificacion n : getNotificaciones()) {
	            n.marcarComoLeida();
	        }
	    }
	    
	    public void marcarComoLeida(Notificacion notificacion) {
	    	notificacion.marcarComoLeida();
	    }
	  ////////////////////////////////////VERIFICACION ALERTAS////////////////////////////
	    public void verificarAlertas() {
	        if (usuarioActual == null) return;
	        
	        List<Gasto> gastos = usuarioActual.getGastos();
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
	        
	        CuentaEquitativa cuenta = new CuentaEquitativa(nombre);
	        
	        // Crear y agregar personas
	        for (String nombrePersona : nombresPersonas) {
	            Persona persona = new Persona(nombrePersona, 0.0);
	            cuenta.agregarPersona(persona);
	        }
	        
	        usuarioActual.agregarCuenta(cuenta);
	        System.out.println("Cuenta equitativa creada: " + nombre + " con " + nombresPersonas.size() + " personas");
	        return cuenta;
	    }
	    
	    public CuentaProporcional crearCuentaProporcional(String nombre, Map<String, Double> porcentajes) {
	        if (usuarioActual == null) return null;
	        
	        CuentaProporcional cuenta = new CuentaProporcional(nombre);
	        
	        // Crear personas y mapear porcentajes
	        Map<Persona, Double> porcentajesPersonas = new HashMap<>();
	        for (Map.Entry<String, Double> entry : porcentajes.entrySet()) {
	            Persona persona = new Persona(entry.getKey(), 0.0);
	            cuenta.agregarPersona(persona);
	            porcentajesPersonas.put(persona, entry.getValue());
	        }
	        
	        // Establecer porcentajes
	        if (cuenta.establecerPorcentajes(porcentajesPersonas)) {
	            usuarioActual.agregarCuenta(cuenta);
	            System.out.println("Cuenta proporcional creada: " + nombre);
	            return cuenta;
	        } else {
	            System.out.println("Error: Los porcentajes no suman 100%");
	            return null;
	        }
	    }
	    
	    public boolean agregarGastoACuenta(double cantidad, Categoria categoria, String descripcion, 
	                                      String nombreCuenta, String nombrePagador) {
	        if (usuarioActual == null) return false;
	        
	        CuentaGasto cuenta = usuarioActual.getCuentaPorNombre(nombreCuenta);
	        if (cuenta == null) {
	            System.out.println("Error: Cuenta no encontrada");
	            return false;
	        }
	        
	        Persona pagador = cuenta.getPersonaPorNombre(nombrePagador);
	        if (pagador == null) {
	            System.out.println("Error: Persona no encontrada en la cuenta");
	            return false;
	        }
	        
	        // Crear el gasto
	        Gasto gasto = new Gasto(cantidad, categoria, descripcion, pagador, cuenta);
	        
	        // Agregar el gasto a la cuenta
	        cuenta.agregarGasto(gasto, pagador);
	        
	        // También agregar el gasto a la lista general del usuario
	        usuarioActual.getGastos().add(gasto);
	        
	        System.out.println("Gasto agregado a cuenta compartida: " + cantidad + "€ pagado por " + nombrePagador);
	        
	        // Verificar alertas después de añadir el gasto
	        verificarAlertas();
	        
	        return true;
	    }
	    
	    public List<CuentaGasto> getCuentas() {
	        if (usuarioActual != null) {
	            return usuarioActual.getCuentas();
	        }
	        return new ArrayList<>();
	    }
	    
	    public List<Persona> getPersonasDeCuenta(String nombreCuenta) {
	        CuentaGasto cuenta = usuarioActual != null ? 
	            usuarioActual.getCuentaPorNombre(nombreCuenta) : null;
	        
	        if (cuenta != null) {
	            return cuenta.getPersonas();
	        }
	        return new ArrayList<>();
	    }
	    
	    public String getResumenCuenta(String nombreCuenta) {
	        CuentaGasto cuenta = usuarioActual != null ? 
	            usuarioActual.getCuentaPorNombre(nombreCuenta) : null;
	        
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
	        
	        CuentaGasto cuenta = usuarioActual.getCuentaPorNombre(nombreCuenta);
	        if (cuenta != null) {
	            // También debemos eliminar los gastos de esta cuenta de la lista general
	            usuarioActual.getGastos().removeAll(cuenta.getGastos());
	            return usuarioActual.eliminarCuenta(cuenta);
	        }
	        return false;
	    }
	    

	  
	  //////////////////////////BORRAR CUANDO ESTE LA PERSISTENCIA//////////////////////////////////
	  public Categoria getCategoriaPorNombre(String nombre) {
		    return categorias.get(nombre);
		}

		public Usuario getUsuarioPorNombre(String nombre) {
		    return usuarios.get(nombre);
		}
		
		 public void crearGasto(double cantidad, LocalDate fecha, Categoria categoria, String descripcion) {
		        Gasto gasto = new Gasto(cantidad, fecha, categoria, descripcion);
		        
		        // Simplemente añadimos el gasto a la lista del usuario actual
		        if (usuarioActual != null) {
		            usuarioActual.getGastos().add(gasto);
		            System.out.println("Gasto añadido: " + cantidad + "€ en " + categoria.getNombre());
		        }
		    }
		
		public void inicializarDatosDemo() {
		    crearUsuario("Lucia", "1234");
		    crearCategoria("comida", "tanto compras como salir a comer");
		    crearCategoria("transporte", "gasolina cochee, bus, tranvia,...");
		    crearCategoria("entretenimiento", "cine, conciertos, hobbies");
		    crearCategoria("gato", "cosas para mi gato");
		    crearCategoria("cosplay", "gastos de materiales, pelucas, etc");
		    
		    Usuario lucia = getUsuarioPorNombre("Lucia");
		    setUsuarioActual(lucia);
		    
		    LocalDate enero2023 = LocalDate.of(2023, 1, 10);
		    LocalDate octubre2024 = LocalDate.of(2024, 10, 31);
		    
		    // Agregar gastos
		    crearGasto(25.50,enero2023, getCategoriaPorNombre("comida"), "Cena en restaurante italiano");
		    crearGasto(45.30, getCategoriaPorNombre("comida"), "Compra semanal en supermercado");
		    crearGasto(40.00,enero2023, getCategoriaPorNombre("transporte"), "Gasolina del coche");
		    crearGasto(24.00,octubre2024, getCategoriaPorNombre("entretenimiento"), "Entradas de cine");
		    crearGasto(35.00, getCategoriaPorNombre("gato"), "Comida para gato premium");
		    crearGasto(45.00, getCategoriaPorNombre("cosplay"), "Tela para traje nuevo");
		    
		    // ... más gastos según necesites
		    
		    setUsuarioActual(null);
		}
	  
	  
}
