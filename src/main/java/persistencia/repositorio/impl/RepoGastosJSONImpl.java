package persistencia.repositorio.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import modelo.Categoria;
import modelo.Gasto;
import modelo.Usuario;
import persistencia.exceptions.ElementoExistenteException;
import persistencia.exceptions.ElementoNoEncontradoException;
import persistencia.exceptions.ErrorPersistenciaException;
import persistencia.repositorio.RepoGastos;
import persistencia.repositorio.RepoUsuarios;

public class RepoGastosJSONImpl implements RepoGastos {
    
    private final RepoUsuarios repoUsuarios;
    
    public RepoGastosJSONImpl(RepoUsuarios repoUsuarios) {
        this.repoUsuarios = repoUsuarios;
    }
    
    @Override
    public void guardarGasto(Gasto gasto, int usuarioId) throws ElementoExistenteException, ErrorPersistenciaException {
        try {
            Usuario usuario = repoUsuarios.findById(usuarioId);
            
            // Verificar si ya existe un gasto con el mismo ID
            if (gasto.getId() != 0) {
                boolean existe = usuario.getGastos().stream()
                    .anyMatch(g -> g.getId() == gasto.getId());
                if (existe) {
                    throw new ElementoExistenteException("Gasto con ID " + gasto.getId() + " ya existe");
                }
            }
            
            // Asignar ID si no lo tiene
            if (gasto.getId() == 0) {
                int siguienteId = usuario.getGastos().stream()
                    .mapToInt(Gasto::getId)
                    .max()
                    .orElse(0) + 1;
                gasto.setId(siguienteId);
            }
            
            // Asignar referencia al usuario
            gasto.setUsuarioId(usuarioId);
            
            // Agregar el gasto al usuario
            usuario.agregarGasto(gasto);
            
            // Actualizar el usuario
            repoUsuarios.actualizar(usuario);
            
        } catch (ElementoNoEncontradoException e) {
            throw new ErrorPersistenciaException("Usuario no encontrado: " + usuarioId, e);
        }
    }
    
    @Override
    public void eliminarGasto(Gasto gasto, int usuarioId) throws ErrorPersistenciaException {
        try {
            Usuario usuario = repoUsuarios.findById(usuarioId);
            
            // Eliminar el gasto del usuario
            boolean eliminado = usuario.getGastos().removeIf(g -> g.getId() == gasto.getId());
            
            if (eliminado) {
                repoUsuarios.actualizar(usuario);
            }
            
        } catch (ElementoNoEncontradoException e) {
            throw new ErrorPersistenciaException("Usuario no encontrado: " + usuarioId, e);
        }
    }
    
    @Override
    public Gasto actualizarGasto(Gasto gasto, int usuarioId) throws ErrorPersistenciaException {
        try {
            Usuario usuario = repoUsuarios.findById(usuarioId);
            
            // Buscar y actualizar el gasto
            for (int i = 0; i < usuario.getGastos().size(); i++) {
                Gasto g = usuario.getGastos().get(i);
                if (g.getId() == gasto.getId()) {
                    // Mantener la referencia al usuario
                    gasto.setUsuarioId(usuarioId);
                    usuario.getGastos().set(i, gasto);
                    repoUsuarios.actualizar(usuario);
                    return gasto;
                }
            }
            
            throw new ErrorPersistenciaException("Gasto no encontrado para actualizar");
            
        } catch (ElementoNoEncontradoException e) {
            throw new ErrorPersistenciaException("Usuario no encontrado: " + usuarioId, e);
        }
    }
    
    @Override
    public List<Gasto> findGastosByCategoria(Categoria categoria, int usuarioId) {
        try {
            Usuario usuario = repoUsuarios.findById(usuarioId);
            return usuario.getGastos().stream()
                .filter(g -> g.getCategoria() != null && g.getCategoria().equals(categoria))
                .collect(Collectors.toList());
        } catch (ElementoNoEncontradoException e) {
            return new ArrayList<>();
        }
    }
    
    @Override
    public List<Gasto> findGastosByMesYAnio(int mes, int año, int usuarioId) {
        try {
            Usuario usuario = repoUsuarios.findById(usuarioId);
            return usuario.getGastos().stream()
                .filter(g -> g.getFecha() != null && 
                            g.getFecha().getMonthValue() == mes && 
                            g.getFecha().getYear() == año)
                .collect(Collectors.toList());
        } catch (ElementoNoEncontradoException e) {
            return new ArrayList<>();
        }
    }
    
    @Override
    public List<Gasto> findGastosByUsuarioId(int usuarioId) {
        try {
            Usuario usuario = repoUsuarios.findById(usuarioId);
            return new ArrayList<>(usuario.getGastos());
        } catch (ElementoNoEncontradoException e) {
            return new ArrayList<>();
        }
    }
}