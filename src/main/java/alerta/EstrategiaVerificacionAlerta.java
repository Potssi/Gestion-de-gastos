package alerta;

import java.util.List;

import modelo.Gasto;

public interface EstrategiaVerificacionAlerta {
    double calcularGasto(List<Gasto> gastos, Alerta alerta);
    String getDescripcion();
}