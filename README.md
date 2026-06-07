# TallerGes — Prototipo Java (TP3)

Prototipo de consola que demuestra los conceptos de POO del módulo 3.

## Requisitos

- Java 8 o superior (`javac` y `java` disponibles en el PATH)

## Compilar

Desde la carpeta raiz:

```bash
javac ar/tallerges/*.java
```

## Ejecutar

Desde la misma carpeta:

```bash
java ar.tallerges.GestionTallerGes
```

## Estructura de paquetes

```
src/
└── ar/tallerges/
    ├── GestionTallerGes.java   # Punto de entrada (main) y menú de consola
    ├── Taller.java             # Fachada de negocio
    ├── ItemCatalogo.java       # Clase abstracta base del catálogo
    ├── Servicio.java           # Subclase de ItemCatalogo
    ├── Repuesto.java           # Subclase de ItemCatalogo
    ├── Cliente.java
    ├── Vehiculo.java
    ├── Mecanico.java
    ├── OrdenTrabajo.java
    ├── Presupuesto.java
    ├── DetallePresupuesto.java
    ├── OrdenException.java     # Excepción propia (checked)
    ├── EstadoOrden.java        # Enum de estados de la orden
    ├── TipoItem.java           # Enum de tipos de ítem
    └── Rol.java                # Enum de roles de mecánico
```

## Notas

- El programa carga datos de demostración al iniciar (clientes, vehículos, catálogo, órdenes).
- No requiere base de datos; toda la persistencia es en memoria.
- La conexión a MySQL se incorpora en el TP4 (módulo 4).
