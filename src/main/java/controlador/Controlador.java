package controlador;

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
}
