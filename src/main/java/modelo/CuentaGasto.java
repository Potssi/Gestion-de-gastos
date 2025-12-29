// modelo/CuentaGasto.java (actualizado)
package modelo;

import java.util.LinkedList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "tipo"
)
@JsonSubTypes({
    @JsonSubTypes.Type(value = CuentaEquitativa.class, name = "EQUITATIVA"),
    @JsonSubTypes.Type(value = CuentaProporcional.class, name = "PROPORCIONAL")
})
public abstract class CuentaGasto {
    
    @JsonProperty("codigo")
    private int codigo;
    
    @JsonProperty("nombre")
    private String nombre;
    
    @JsonProperty("personas")
    private LinkedList<Persona> personas;
    
    @JsonProperty("gastos")
    private LinkedList<Gasto> gastos;
    
    @JsonProperty("usuarioId")
    private int usuarioId; // Referencia al usuario propietario
    
    @JsonBackReference("usuario-cuentas")
    @JsonProperty("usuario")
    private Usuario usuario;
    
    // Constructor vacío para Jackson
    public CuentaGasto() {
        this.personas = new LinkedList<>();
        this.gastos = new LinkedList<>();
        this.codigo = 0;
        this.usuarioId = 0;
        this.usuario = null;
    }
    
    public CuentaGasto(String nombre) {
        this();
        this.nombre = nombre;
    }
    
    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }
    
    public int getUsuarioId() {
        return usuarioId;
    }
    
    public void setUsuarioId(int usuarioId) {
        this.usuarioId = usuarioId;
    }
    
    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
        if (usuario != null) {
            this.usuarioId = usuario.getId();
        }
    }
    
    // Métodos abstractos que las subclases deben implementar
    @JsonIgnore
    public abstract void agregarGasto(Gasto gasto, Persona pagador);
    
    @JsonIgnore
    public abstract void calcularSaldos();
    
    
    public abstract String getTipo();
    
    // Métodos concretos
    public void agregarPersona(Persona persona) {
        if (!personas.contains(persona)) {
            personas.add(persona);
        }
    }
    
    public boolean agregarPersonas(List<Persona> nuevasPersonas) {
        // Solo se pueden agregar personas si la cuenta está vacía
        if (personas.isEmpty() && gastos.isEmpty()) {
            personas.addAll(nuevasPersonas);
            return true;
        }
        return false;
    }
    
    public String getNombre() {
        return nombre;
    }
    
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    
    public LinkedList<Persona> getPersonas() {
        return personas;
    }
    
    public void setPersonas(LinkedList<Persona> personas) {
        this.personas = personas;
    }
    
    public LinkedList<Gasto> getGastos() {
        return gastos;
    }
    
    public void setGastos(LinkedList<Gasto> gastos) {
        this.gastos = gastos;
    }
    @JsonIgnore
    public double getTotalGastado() {
        return gastos.stream()
            .mapToDouble(Gasto::getCantidad)
            .sum();
    }
    @JsonIgnore
    public Persona getPersonaPorNombre(String nombre) {
        return personas.stream()
            .filter(p -> p.getNombre().equals(nombre))
            .findFirst()
            .orElse(null);
    }
    
    @Override
    public String toString() {
        return nombre + " (" + getTipo() + ") - " + personas.size() + " personas";
    }
    
}