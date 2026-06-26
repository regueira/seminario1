# TallerGes — Prototipo Java (TP4)

Prototipo operacional del **Sistema de Gestión para Taller Mecánico (TallerGes)**, desarrollado
para la cuarta entrega del Seminario de Práctica de Informática (Universidad Siglo 21).

A diferencia del TP3 (prototipo de consola, en memoria), esta versión aplica el patrón **MVC**,
una **interfaz gráfica Swing** y **persistencia en MySQL mediante JDBC** con el patrón **DAO**.

## Requisitos

- **JDK 17 o superior** (`javac` y `java` en el PATH). Probado con OpenJDK 25.
- **MySQL 8.x** en ejecución.
- **Driver JDBC de MySQL**: incluido en `lib/mysql-connector-java-8.0.18.jar`.

## 1. Crear la base de datos

Ejecutar el script `../tallerges.sql` (o `modulo-2/tp/Sebastian-Regueira-AP2.sql`) en MySQL.
Crea la base `tallerges`, sus ocho tablas y carga datos de prueba:

```bash
mysql -u root -p < ../tallerges.sql
```

> Para cargar correctamente los acentos, usar el cliente con `--default-character-set=utf8mb4`.

## 2. Configurar la conexión

Las credenciales **no están en el código**: se leen del archivo `config.properties`
(en esta misma carpeta) mediante `java.io` + `java.util.Properties`. Ajustar host, puerto,
usuario y contraseña según la instalación:

```properties
db.url=jdbc:mysql://localhost:3307/tallerges?useSSL=false&allowPublicKeyRetrieval=true&useUnicode=true&characterEncoding=UTF-8
db.user=root
db.password=tallerges
db.driver=com.mysql.cj.jdbc.Driver
```

## 3. Compilar

Desde esta carpeta (`./src`):

```bash
# Linux / macOS
javac -d out $(find ar -name "*.java")

# Windows (PowerShell)
javac -d out (Get-ChildItem -Recurse -Filter *.java ar | % FullName)
```

## 4. Ejecutar

El programa lee `config.properties` desde el directorio actual, por lo que conviene ejecutarlo
**desde esta carpeta**:

```bash
# Linux / macOS
java -cp "out:lib/mysql-connector-java-8.0.18.jar" ar.tallerges.AppTallerGes

# Windows
java -cp "out;lib/mysql-connector-java-8.0.18.jar" ar.tallerges.AppTallerGes
```

## Estructura de paquetes (MVC + DAO)

```
src/
├── config.properties                  # credenciales de conexión (leído con java.io/Properties)
├── lib/mysql-connector-java-8.0.18.jar # driver JDBC
└── ar/tallerges/
    ├── AppTallerGes.java               # punto de entrada (main); lanza la interfaz Swing
    ├── modelo/                         # Entidades del dominio + enums + OrdenException
    │   ├── Cliente, Vehiculo, Mecanico
    │   ├── ItemCatalogo (abstracta), Servicio, Repuesto
    │   ├── OrdenTrabajo, Presupuesto, DetallePresupuesto
    │   └── EstadoOrden, TipoItem, Rol (enums)
    ├── modelo/dao/                     # Capa de persistencia (patrón DAO)
    │   ├── XxxDAO.java                  # interfaces (contrato)
    │   ├── XxxDAOJdbc.java              # implementaciones JDBC
    │   └── DAOException.java            # excepción de la capa de datos
    ├── controlador/                    # Gestores: orquestan vista ↔ DAO
    │   └── GestorCliente, GestorCatalogo, GestorOrdenTrabajo, GestorPresupuesto
    ├── vista/                          # Interfaz gráfica Swing
    │   ├── VentanaPrincipal (menú principal con pestañas)
    │   └── PanelClientes, PanelCatalogo, PanelOrdenes, PanelPresupuestos
    └── util/
        └── ConexionBD.java             # obtención de conexiones JDBC
```

## Características técnicas demostradas (módulo 4)

- **Patrón MVC**: separación en `modelo`, `vista` y `controlador`.
- **Persistencia JDBC**: conexión, consultas, inserciones y actualizaciones sobre MySQL.
- **Patrón DAO**: una interfaz por entidad y su implementación JDBC.
- **Clase abstracta** (`ItemCatalogo`) e **interfaces** (los `DAO`).
- **Arreglos y ArrayList complementarios**: encabezados de tabla y conteo por estado con
  arreglos (`String[]`, `int[]`); colecciones dinámicas con `ArrayList`/`List`.
- **Manejo de excepciones**: `OrdenException` (negocio) y `DAOException` (persistencia, envuelve
  `SQLException`); la vista las informa con diálogos.
- **Transacciones**: el alta de un presupuesto y sus detalles se realiza de forma atómica
  (`commit`/`rollback`).
- **Manejo de archivos**: lectura del archivo externo `config.properties`.
