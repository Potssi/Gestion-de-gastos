// modelo/CuentaEquitativa.java (actualizado)
package modelo;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class CuentaEquitativa extends CuentaGasto {
    
    // Constructor vacío para Jackson
    public CuentaEquitativa() {
        super();
    }
    
    @JsonCreator
    public CuentaEquitativa(@JsonProperty("nombre") String nombre) {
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
            
            // Actualizar saldos usando Stream
            getPersonas().stream()
                .forEach(persona -> {
                    if (persona.equals(pagador)) {
                        // El pagador recibe dinero (los demás le deben)
                        persona.setSaldo(persona.getSaldo() + (cantidad - partePorPersona));
                    } else {
                        // Los demás deben dinero
                        persona.setSaldo(persona.getSaldo() - partePorPersona);
                    }
                });
        }
    }
    

    @JsonProperty("tipo")
    @Override
    public String getTipo() {
        return "EQUITATIVA";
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