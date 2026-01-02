4. Breve explicación de la arquitectura de la aplicación y decisiones de diseño que se consideren de interés
para la comprensión del trabajo.

┌─────────────────────────────────────────────────────┐
│                   CAPA DE VISTA                      │
│                  (JavaFX / FXML)                     │
├─────────────────────────────────────────────────────┤
│ VentanaPrincipal.fxml  VentanaInsertarGasto.fxml    │
│ VentanaAlertas.fxml    VentanaCuentas.fxml          │
│ ControladorAnimaciones.java                         │
└─────────────────────────────────────────────────────┘
                            ↓ (Eventos JavaFX)
┌─────────────────────────────────────────────────────┐
│                 CAPA DE CONTROLADOR                  │
│                (Lógica de Negocio)                   │
├─────────────────────────────────────────────────────┤
│ Controlador.java (Singleton)                        │
│  - Gestión de Usuario Actual                        │
│  - Coordinación entre Modelo y Vista                │
│  - Validación de Reglas de Negocio                  │
└─────────────────────────────────────────────────────┘
                            ↓ (LLamadas a métodos)
┌─────────────────────────────────────────────────────┐
│            CAPA DE DOMINIO / MODELO                 │
│              (Entidades de Negocio)                 │
├─────────────────────────────────────────────────────┤
│ Usuario.java      Gasto.java      Categoria.java    │
│ Alerta.java       Notificacion.java Persona.java    │
│ CuentaGasto.java (abstract)                         │
│   ├─ CuentaEquitativa.java                          │
│   └─ CuentaProporcional.java                        │
│ Tipo.java (enum)                                    │
└─────────────────────────────────────────────────────┘
                            ↓ (Patrón Repository)
┌─────────────────────────────────────────────────────┐
│            CAPA DE PERSISTENCIA                     │
│                (Acceso a Datos)                     │
├─────────────────────────────────────────────────────┤
│ Repositorio.java (interface)                        │
│ RepoUsuarios.java  RepoGastos.java                  │
│ RepoAlertas.java   RepoNotificaciones.java          │
│ RepoCuentas.java                                    │
│                                                     │
│ RepoUsuariosJSONImpl.java (implementación JSON)     │
│ RepositorioFactory.java (Factory Pattern)           │
│ JsonUtil.java (utilidades Jackson)                  │
└─────────────────────────────────────────────────────┘
                            ↓ (Serialización/IO)
┌─────────────────────────────────────────────────────┐
│                ALMACENAMIENTO                       │
│                 (Archivos JSON)                     │
├─────────────────────────────────────────────────────┤
│ data/                                              │
│   ├── usuarios.json                                │
│   ├── gastos.json                                  │
│   ├── categorias.json                              │
│   ├── alertas.json                                 │
│   ├── notificaciones.json                          │
│   └── cuentas.json                                 │
└─────────────────────────────────────────────────────┘

DECISIONES DE DISEÑO CLAVE
1. Separación Estricta MVC
Decisión: Implementar Modelo-Vista-Controlador de forma estricta
Justificación:

Mantenibilidad: Cambios en interfaz no afectan lógica de negocio

Testeabilidad: Modelo y Controlador pueden testearse sin UI

Responsabilidad Única: Cada clase tiene una razón para cambiar

2. Persistencia con JSON (no Base de Datos)
Decisión: Usar archivos JSON en lugar de base de datos SQL
Justificación:

Simplicidad: Sin configuración de BD, funciona "out of the box"

Portabilidad: Archivos fácil de mover/copiar/backup

Transparencia: Datos visibles y editables manualmente

Requisitos del proyecto: Especificado por el profesor

3. Singleton en Controlador
Decisión: Un solo Controlador para toda la aplicación
Justificación:

Estado Global: Usuario actual debe ser accesible desde cualquier ventana

Consistencia: Evita múltiples instancias con estados diferentes

Patrón Común: Estándar en aplicaciones JavaFX

4. Polimorfismo en Cuentas de Gasto
Decisión: Clase abstracta CuentaGasto con implementaciones concretas
Justificación:

Extensibilidad: Fácil añadir nuevos tipos de cuentas

Principio Abierto/Cerrado: Nuevas funcionalidades sin modificar código existente

Claridad: Diferencia clara entre equitativo y proporcional

5. Strategy Pattern para Alertas
Decisión: Interfaz EstrategiaVerificacionAlerta con múltiples implementaciones
Justificación:

Flexibilidad: Añadir nuevos tipos de alertas (diarias, anuales)

Separación: Cálculo específico separado de la lógica de alerta

Mantenible: Cada estrategia en su propia clase

6. Repository Pattern para Persistencia
Decisión: Interfaz Repositorio<T> con implementación JSON
Justificación:

Abstracción: Lógica de negocio no conoce detalles de almacenamiento

Cambiabilidad: Fácil cambiar a BD, API REST, etc.

Testeable: Mock de repositorios para testing

7. IDs en lugar de Referencias Objeto-Completas en JSON
Decisión: Serializar IDs en lugar de objetos completos
Justificación:

Evitar Referencias Cíclicas: Problema común en Jackson con objetos anidados

JSON Más Liviano: No duplicar datos

Deserialización Controlada: Reconstruir relaciones manualmente

8. Factory Pattern para Repositorios
Decisión: RepositorioFactory centraliza creación de repositorios
Justificación:

Encapsulación: Oculta detalles de implementación

Singleton por Tipo: Una instancia por tipo de repositorio

Configuración Centralizada: Rutas de archivos en un solo lugar

5. Explicación de los patrones de diseño usados.

1. SINGLETON - Controlador
Propósito: Asegurar que solo existe una instancia del Controlador en toda la aplicación.

public class Controlador {
    private static Controlador unicaInstancia = new Controlador();
    
    private Controlador() {} // Constructor privado
    
    public static Controlador getInstancia() {
        return unicaInstancia;
    }
}

Ventajas:

Acceso global desde cualquier parte de la aplicación

Control centralizado del estado (usuario actual)

Evita inconsistencia de datos

2. STRATEGY - Sistema de Alertas
Propósito: Permite cambiar el algoritmo de cálculo de gastos para diferentes tipos de alertas.
// Interfaz Estrategia
public interface EstrategiaVerificacionAlerta {
    double calcularGasto(List<Gasto> gastos, Alerta alerta);
}

// Implementaciones concretas
public class EstrategiaMensual implements EstrategiaVerificacionAlerta {
    public double calcularGasto(List<Gasto> gastos, Alerta alerta) {
        // Calcula gastos del mes actual
    }
}

public class EstrategiaSemanal implements EstrategiaVerificacionAlerta {
    public double calcularGasto(List<Gasto> gastos, Alerta alerta) {
        // Calcula gastos de la semana actual
    }
}
Ventajas:

Fácil añadir nuevos tipos de alertas (diaria, anual, etc.)

Código mantenible y extensible

Separación de responsabilidades

3. REPOSITORY - Persistencia JSON
Propósito: Abstraer el acceso a datos, separando la lógica de negocio del almacenamiento.
public interface Repositorio<T, ID> {
    List<T> getAll();
    T findById(ID id);
    void guardar(T elemento);
    void eliminar(T elemento);
    T actualizar(T elemento);
}

public class RepoUsuariosJSONImpl implements RepoUsuarios {
    // Implementación específica para JSON
}
Ventajas:

Cambiar el almacenamiento (JSON → BD) sin afectar el negocio

Código testeable

Separación de preocupaciones

4. FACTORY - RepositorioFactory
Propósito: Centralizar la creación de repositorios.
public class RepositorioFactory {
    private static RepoUsuarios repoUsuarios;
    
    public static RepoUsuarios getRepoUsuarios() {
        if (repoUsuarios == null) {
            repoUsuarios = new RepoUsuariosJSONImpl("data/usuarios.json");
        }
        return repoUsuarios;
    }
}
Ventajas:

Encapsula la lógica de creación

Fácil cambiar implementaciones

Singleton para cada repositorio

5. TEMPLATE METHOD - CuentaGasto
Propósito: Definir la estructura común dejando partes específicas a las subclases.
public abstract class CuentaGasto {
    // Método concreto
    public void agregarPersona(Persona persona) {
        // Implementación común
    }
    
    // Métodos abstractos (template)
    public abstract void agregarGasto(Gasto gasto, Persona pagador);
    public abstract void calcularSaldos();
    public abstract String getTipo();
}
Ventajas:

Reutilización de código común

Forzar estructura consistente

Flexibilidad en implementaciones específicas



