package modelo;

public class CuentaEquitativa extends CuentaGasto {
    
    public CuentaEquitativa(String nombre) {
        super(nombre);
    }
    
    @Override
    public void agregarGasto(Gasto gasto, Persona pagador) {
        // Agregar el gasto a la lista
        getGastos().add(gasto);
        
        // Calcular la parte que corresponde a cada persona
        double cantidad = gasto.getCantidad();
        int numPersonas = getPersonas().size();
        
        if (numPersonas > 0) {
            double partePorPersona = cantidad / numPersonas;
            
            // Actualizar saldos
            for (Persona persona : getPersonas()) {
                if (persona.equals(pagador)) {
                    // El pagador recibe dinero (los demás le deben)
                    persona.setSaldo(persona.getSaldo() + (cantidad - partePorPersona));
                } else {
                    // Los demás deben dinero
                    persona.setSaldo(persona.getSaldo() - partePorPersona);
                }
            }
        }
    }
    
    @Override
    public void calcularSaldos() {
        // Reiniciar saldos
        for (Persona persona : getPersonas()) {
            persona.setSaldo(0.0);
        }
        
        // Recalcular todos los gastos
        for (Gasto gasto : getGastos()) {
            // Necesitamos saber quién pagó cada gasto
            // Asumimos que el primer parámetro es el pagador (lo manejaremos en Controlador)
            // Por ahora, recalculamos con información que falta
        }
    }
    
    @Override
    public String getTipo() {
        return "Equitativa";
    }
    
    public String getInformacionDistribucion() {
        int numPersonas = getPersonas().size();
        if (numPersonas > 0) {
            double porcentaje = 100.0 / numPersonas;
            return String.format("Distribución equitativa: %.1f%% por persona", porcentaje);
        }
        return "Sin personas en la cuenta";
    }
}