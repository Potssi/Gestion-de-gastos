// alerta/Alerta.java (actualizado)
package alerta;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonFormat;

import modelo.Categoria;
import modelo.Gasto;
import modelo.Tipo;

public class Alerta {
    
    @JsonProperty("codigo")
    private int codigo;
    
    @JsonProperty("tipo")
    private Tipo tipo;
    
    @JsonProperty("limite")
    private double limite;
    
    @JsonProperty("categoria")
    private Categoria categoria;  // es opcional (puede ser null)
    
    @JsonProperty("activa")
    private boolean activa;
    
    @JsonProperty("fechaCreacion")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate fechaCreacion;
    
    @JsonProperty("usuarioId")
    private int usuarioId; // Referencia al usuario propietario
    
    // Estrategia NO se serializa - se reconstruye a partir del tipo
    @JsonIgnore
    private EstrategiaVerificacionAlerta estrategia;
    
    // Mapa estático para mapear tipos a estrategias
    @JsonIgnore
    private static final Map<Tipo, EstrategiaVerificacionAlerta> estrategiasPorTipo = new HashMap<>();
    
    static {
        estrategiasPorTipo.put(Tipo.MENSUAL, new EstrategiaMensual());
        estrategiasPorTipo.put(Tipo.SEMANAL, new EstrategiaSemanal());
        estrategiasPorTipo.put(Tipo.CATEGORIA, new EstrategiaPorCategoria());
    }
    
    // Constructor vacío necesario para Jackson
    public Alerta() {
        this.activa = true;
        this.fechaCreacion = LocalDate.now();
    }
    
    public Alerta(Tipo tipo, double limite, Categoria categoria) {
        this();
        this.tipo = tipo;
        this.limite = limite;
        this.categoria = categoria;
        this.estrategia = estrategiasPorTipo.get(tipo);
        this.usuarioId = 0;
    }
    
    // Constructor sin categoría (para alertas generales)
    public Alerta(Tipo tipo, double limite) {
        this(tipo, limite, null);
    }

    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public void setTipo(Tipo tipo) {
        this.tipo = tipo;
        this.estrategia = estrategiasPorTipo.get(tipo);
    }

    public double getLimite() {
        return limite;
    }

    public void setLimite(double limite) {
        this.limite = limite;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }
    
    public LocalDate getFechaCreacion() {
        return fechaCreacion;
    }
    
    public void setFechaCreacion(LocalDate fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
    
    @JsonIgnore
    public EstrategiaVerificacionAlerta getEstrategia() {
        if (estrategia == null && tipo != null) {
            estrategia = estrategiasPorTipo.get(tipo);
        }
        return estrategia;
    }
    
    public int getUsuarioId() {
        return usuarioId;
    }
    
    public void setUsuarioId(int usuarioId) {
        this.usuarioId = usuarioId;
    }
    
    // Método para verificar la alerta usando la estrategia
    public double calcularGastoActual(List<Gasto> gastos) {
        if (!activa || getEstrategia() == null) {
            return 0.0;
        }
        return getEstrategia().calcularGasto(gastos, this);
    }
    
    public boolean estaSuperada(List<Gasto> gastos) {
        double gastoActual = calcularGastoActual(gastos);
        return gastoActual > limite;
    }
    
    public String getDescripcion() {
        String desc = String.format("Límite: %.2f€ - %s", limite, tipo.toString());
        if (categoria != null) {
            desc += " - " + categoria.getNombre();
        }
        desc += " - " + (activa ? "ACTIVA" : "INACTIVA");
        return desc;
    }
    
    public String getMensajeNotificacion(List<Gasto> gastos) {
        double gastoActual = calcularGastoActual(gastos);
        return String.format("ALERTA %s: Has superado el límite de %.2f€. " +
            "Gasto actual: %.2f€.%s", 
            tipo.toString(),
            limite,
            gastoActual,
            categoria != null ? " Categoría: " + categoria.getNombre() : "");
    }
}