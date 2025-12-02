package alerta;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import modelo.Categoria;
import modelo.Gasto;
import modelo.Tipo;

public class Alerta {
    private Tipo tipo;
    private double limite;
    private Categoria categoria;  // es opcional (puede ser null)
    private boolean activa;
    private LocalDate fechaCreacion;
    private EstrategiaVerificacionAlerta estrategia;
    
    // Mapa estático para mapear tipos a estrategias
    private static final Map<Tipo, EstrategiaVerificacionAlerta> estrategiasPorTipo = new HashMap<>();
    
    static {
        estrategiasPorTipo.put(Tipo.MENSUAL, new EstrategiaMensual());
        estrategiasPorTipo.put(Tipo.SEMANAL, new EstrategiaSemanal());
        estrategiasPorTipo.put(Tipo.CATEGORIA, new EstrategiaPorCategoria());
    }
    
    public Alerta(Tipo tipo, double limite, Categoria categoria) {
        super();
        this.tipo = tipo;
        this.limite = limite;
        this.categoria = categoria;
        this.activa = true;
        this.fechaCreacion = LocalDate.now();
        this.estrategia = estrategiasPorTipo.get(tipo);
    }
    
    // Constructor sin categoría (para alertas generales)
    public Alerta(Tipo tipo, double limite) {
        this(tipo, limite, null);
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
    
    public EstrategiaVerificacionAlerta getEstrategia() {
        return estrategia;
    }
    
    // Método para verificar la alerta usando la estrategia
    public double calcularGastoActual(List<Gasto> gastos) {
        if (!activa || estrategia == null) {
            return 0.0;
        }
        return estrategia.calcularGasto(gastos, this);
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