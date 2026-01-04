# 2. Especificación de las Historias de Usuario del Proyecto

## Especificación de Historias de Usuario

### **Usuario 1: Registro y Autenticación**
**Como** usuario nuevo del sistema  
**Quiero** poder registrarme y autenticarme  
**Para** gestionar mis gastos personales de forma segura  

**Criterios de aceptación:**
- Crear cuenta con nombre y contraseña
- Iniciar sesión con credenciales válidas
- Rechazar inicio con credenciales incorrectas
- Mantener sesión durante el uso

---

### **Usuario 2: Gestión de Gastos Personales**
**Como** usuario autenticado  
**Quiero** registrar mis gastos diarios  
**Para** llevar un control de mis finanzas personales  

**Criterios de aceptación:**
- Añadir gasto con cantidad, categoría y descripción
- Ver lista de todos mis gastos
- Filtrar gastos por categoría
- Filtrar gastos por mes
- Eliminar gastos

---

### **Usuario 3: Categorización de Gastos**
**Como** usuario organizado  
**Quiero** categorizar mis gastos  
**Para** analizar en qué gasto más dinero  

**Criterios de aceptación:**
- Crear nuevas categorías (comida, transporte, ocio...)
- Asignar categorías a gastos
- Ver gastos por categoría específica
- Modificar categorías existentes

---

### **Usuario 4: Sistema de Alertas**
**Como** usuario que quiere controlar sus gastos  
**Quiero** configurar alertas  
**Para** ser notificado cuando gaste demasiado  

**Criterios de aceptación:**
- Crear alerta con límite mensual/semanal/por categoría
- Recibir notificación cuando se supere el límite
- Activar/desactivar alertas
- Ver historial de alertas activadas

---

### **Usuario 5: Cuentas Compartidas**
**Como** usuario que comparte gastos con otras personas  
**Quiero** crear cuentas compartidas  
**Para** dividir gastos de forma equitativa o proporcional  

**Criterios de aceptación:**
- Crear cuenta equitativa (todos pagan igual)
- Crear cuenta proporcional (cada uno paga porcentaje diferente)
- Añadir personas a la cuenta
- Registrar gastos compartidos
- Ver saldos (quién debe a quién)
- Generar resumen de la cuenta

---

### **Usuario 6: Notificaciones**
**Como** usuario que necesita estar informado  
**Quiero** recibir notificaciones  
**Para** estar al tanto de eventos importantes  

**Criterios de aceptación:**
- Ver notificaciones no leídas
- Marcar notificaciones como leídas
- Notificaciones automáticas por alertas
- Historial de notificaciones

---

### **Usuario 7: Análisis y Estadísticas**
**Como** usuario que quiere mejorar sus finanzas  
**Quiero** ver estadísticas de mis gastos  
**Para** tomar mejores decisiones financieras  

**Criterios de aceptación:**
- Ver distribución por categorías (gráfico)
- Identificar categorías con mayor gasto

---

## **Flujos de Usuario**

### **Flujo 1: Registro y Primer Uso**
1. Usuario se registra → 2. Crea categorías → 3. Añade primeros gastos

### **Flujo 2: Control Diario**
1. Inicia sesión → 2. Añade gastos del día → 3. Revisa alertas → 4. Marca notificaciones

### **Flujo 3: Gastos Compartidos**
1. Crea cuenta compartida → 2. Añade personas → 3. Registra gastos → 4. Verifica saldos

---

# 3. Diagrama de Interacción para la Historia de Usuario 2

## **Diagrama de Secuencia: "Añadir Gasto"**

![ ](../imagenes/diagrama_de_secuencia.png)

┌─────────┐     ┌─────────────┐     ┌─────────────┐     ┌──────────────┐     ┌──────────┐
│  Vista  │     │ Controlador │     │ RepoGastos  │     │ RepoUsuarios │     │  JSON    │
│ JavaFX  │     │             │     │             │     │              │     │  File    │
└─────────┘     └─────────────┘     └─────────────┘     └──────────────┘     └──────────┘
     │                 │                    │                    │                  │
     │ 1. click        │                    │                    │                  │
     │ "Añadir Gasto"  │                    │                    │                  │
     │───────────────> │                    │                    │                  │
     │                 │                    │                    │                  │
     │                 │ 2. mostrarVentana()│                    │                  │
     │<─────────────── │                    │                    │                  │
     │                 │                    │                    │                  │
     │ 3. usuario      │                    │                    │                  │
     │ rellena datos   │                    │                    │                  │
     │ (50€, comida)   │                    │                    │                  │
     │                 │                    │                    │                  │
     │ 4. click        │                    │                    │                  │
     │ "Guardar"       │                    │                    │                  │
     │───────────────> │                    │                    │                  │
     │                 │                    │                    │                  │
     │                 │ 5. validarDatos()  │                    │                  │
     │                 │<───────────────────│                    │                  │
     │                 │                    │                    │                  │
     │                 │ 6. crearGasto()    │                    │                  │
     │                 │───────────────────>│                    │                  │
     │                 │                    │                    │                  │
     │                 │                    │ 7. findById()      │                  │
     │                 │                    │───────────────────>│                  │
     │                 │                    │                    │ 8. cargar JSON   │
     │                 │                    │                    │─────────────────>│
     │                 │                    │                    │                  │─┐
     │                 │                    │                    │<─────────────────│ │ 9. leer
     │                 │                    │                    │    usuario       │ │    archivo
     │                 │                    │<───────────────────│                  │<┘
     │                 │                    │                    │                  │
     │                 │                    │ 10. agregarGasto() │                  │
     │                 │                    │<───────────────────│                  │
     │                 │                    │                    │                  │
     │                 │                    │ 11. actualizar()   │                  │
     │                 │                    │───────────────────>│                  │
     │                 │                    │                    │ 12. guardar JSON │
     │                 │                    │                    │─────────────────>│
     │                 │                    │                    │                  │─┐
     │                 │                    │                    │                  │ │ 13. escribir
     │                 │                    │                    │<─────────────────│ │    JSON
     │                 │                    │<───────────────────│                  │<┘
     │                 │                    │                    │                  │
     │                 │ 14. verificarAlertas()                  │                  │
     │                 │<───────────────────│                    │                  │
     │                 │                    │                    │                  │
     │                 │ 15. respuesta éxito│                    │                  │
     │<─────────────── │                    │                    │                  │
     │                 │                    │                    │                  │
     │ 16. mostrar     │                    │                    │                  │
     │ mensaje "Gasto  │                    │                    │                  │
     │ guardado"       │                    │                    │                  │
 
 
## **Detalle de Pasos del Flujo "Añadir Gasto"**

### **Flujo Principal (Éxito)**

1. **Usuario hace click en botón "Añadir Gasto"** en la interfaz principal
2. **Se abre ventana modal** con formulario para introducir datos
3. **Usuario introduce los datos:**
   - **Cantidad:** 50.00
   - **Categoría:** "comida" (seleccionada de combo box)
   - **Descripción:** "Cena en restaurante"
4. **Usuario hace click en "Guardar"**
5. **Controlador valida datos:**
   - Verifica que cantidad > 0
   - Verifica que categoría no esté vacía
6. **Controlador crea objeto `Gasto`** con los datos validados
7. **`RepoGastos` busca usuario actual por ID**
8. **`RepoUsuarios` carga datos del usuario desde JSON:**
   - Lee archivo `usuarios.json` del disco
9. **Agrega el gasto** a la lista de gastos del usuario
10. **Actualiza usuario** en memoria
11. **Guarda cambios en archivo JSON:**
    - Escribe el JSON actualizado al disco
12. **Verifica alertas:**
    - Si hay alertas activas, verifica si se supera algún límite
13. **Retorna éxito** al Controlador
14. **Muestra mensaje de confirmación** al usuario: "Gasto guardado"
### **Flujo Alternativo (Error)**

15. **Si la validación falla** (ejemplo: cantidad = 0):
    - Controlador detecta el error
    - Retorna mensaje de error: "Error: cantidad debe ser mayor que 0"
    - Vista muestra el mensaje de error al usuario
    - El formulario permanece abierto para corrección

┌─────────┐     ┌─────────────┐
│  Vista  │     │ Controlador │
└─────────┘     └─────────────┘
     │                 │
     │ click "Guardar" │
     │───────────────> │
     │                 │
     │                 │─┐
     │                 │ │ 1. Validación falla
     │                 │ │    (ej: cantidad = 0)
     │                 │<┘
     │                 │
     │<─────────────── │
     │   "Error:       │
     │   cantidad > 0" │
     │                 │
