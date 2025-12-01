package controlador;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import modelo.Categoria;
import modelo.Gasto;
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
	    
	  public boolean borrarGasto(Gasto gasto) {
	      if (usuarioActual != null) {
	          return usuarioActual.getGastos().remove(gasto);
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
	  
	  
	  
	  
	  
	  
	  ////////////////////////////////////////////////////////////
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
