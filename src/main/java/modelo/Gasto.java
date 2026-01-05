// modelo/Gasto.java (actualización completa)
package modelo;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;

public class Gasto {
    
    @JsonProperty("id")
    private int id;
    
    @JsonProperty("cantidad")
    private double cantidad;
    
    @JsonProperty("categoria")
    private Categoria categoria;
    
    @JsonProperty("descripcion")
    private String descripcion;
    
    @JsonProperty("fecha")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate fecha;
    
    @JsonProperty("pagador")
    private Persona pagador;
    
    @JsonBackReference("gasto-cuenta")
    @JsonProperty("cuenta")
    private CuentaGasto cuenta;
    
    @JsonProperty("usuarioId")
    private int usuarioId; // Referencia al usuario propietario
    
    @JsonProperty("pagadorId")
    private Integer pagadorId; // Referencia a Persona (puede ser null)
    
    @JsonProperty("cuentaId")
    private Integer cuentaId;	// Referencia a Persona (puede ser null)
    
    @JsonBackReference("usuario-gastos")
    @JsonProperty("usuario")
    private Usuario usuario;
    
    // Constructores
    public Gasto() {
        // Constructor vacío para Jackson
    }
    
    public Gasto(double cantidad, Categoria categoria, String descripcion) {
        this.cantidad = cantidad;
        this.categoria = categoria;
        this.descripcion = descripcion;
        this.fecha = LocalDate.now();
        this.pagador = null;
        this.cuenta = null;
        this.usuarioId = 0;
        this.pagadorId = null;
        this.cuentaId = null;
        this.usuario = null;
    }
    
    public Gasto(double cantidad, LocalDate fecha, Categoria categoria, String descripcion) {
        this.cantidad = cantidad;
        this.fecha = fecha;
        this.categoria = categoria;
        this.descripcion = descripcion;
        this.pagador = null;
        this.cuenta = null;
        this.usuarioId = 0;
        this.pagadorId = null;
        this.cuentaId = null;
        this.usuario = null;
    }
    
    public Gasto(double cantidad, Categoria categoria, String descripcion, Persona pagador, CuentaGasto cuenta) {
        this(cantidad, categoria, descripcion);
        this.pagador = pagador;
        this.cuenta = cuenta;
        this.usuarioId = 0;
        this.usuario = null;
        this.pagadorId = pagador.getId();
        this.cuentaId = cuenta.getCodigo();
    }
    
    // Getters y setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public double getCantidad() {
        return cantidad;
    }
    
    public void setCantidad(double cantidad) {
        this.cantidad = cantidad;
    }
    
    public Categoria getCategoria() {
        return categoria;
    }
    
    public String getNombreCategoria() {
        return this.categoria.getNombre();
    }
    
    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
    
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    
    public LocalDate getFecha() {
        return fecha;
    }
    
    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }
    
    public int getMes() {
        return fecha.getMonthValue();
    }
    
    public int getAnio() {
        return fecha.getYear();
    }
    
    public String getFechaFormateada() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return fecha.format(formatter);
    }
    // Getters y setters para IDs (serializados en JSON)
    public int getUsuarioId() {
        return usuarioId;
    }
    
    public void setUsuarioId(int usuarioId) {
        this.usuarioId = usuarioId;
    }
    
    public Integer getPagadorId() {
        return pagadorId;
    }
    
    public void setPagadorId(Integer pagadorId) {
        this.pagadorId = pagadorId;
    }
    
    public Integer getCuentaId() {
        return cuentaId;
    }
    
    public void setCuentaId(Integer cuentaId) {
        this.cuentaId = cuentaId;
    }
    
    // Getters y setters para objetos (no serializados)
    @JsonIgnore
    public Persona getPagador() {
        return pagador;
    }
    
    public void setPagador(Persona pagador) {
        this.pagador = pagador;
        this.pagadorId = pagador != null ? pagador.getId() : null;
    }
    
    @JsonIgnore
    public CuentaGasto getCuenta() {
        return cuenta;
    }
    
    public void setCuenta(CuentaGasto cuenta) {
        this.cuenta = cuenta;
        this.cuentaId = cuenta != null ? cuenta.getCodigo() : null;
    }
    
    @JsonIgnore
    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
        if (usuario != null) {
            this.usuarioId = usuario.getId();
        }
    }
    

    // Métodos de negocio
    @JsonIgnore
    public boolean esGastoCompartido() {
        return cuentaId != null || cuenta != null;
    }
    @JsonIgnore
    public String getInfoCompleta() {
        String info = String.format("%.2f€ - %s - %s", cantidad, categoria.getNombre(), descripcion);
        if (esGastoCompartido()) {
            info += String.format(" (Compartido: %s, Pagado por: %s)", 
                cuenta.getNombre(), pagador != null ? pagador.getNombre() : "Desconocido");
        }
        return info;
    }


}