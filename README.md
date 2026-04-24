# SPAEB — Sistema de Procesamiento Automatizado de Extractos Bancarios

**Versión:** 1.0 — Prototipo Operacional (Iteración 1 del PUD)  
**Autor:** Juan Ignacio Segura  
**Materia:** Seminario de Práctica de Informática  
**Universidad:** Siglo 21 — Licenciatura en Informática  
**Fecha:** Abril 2026

---

## Descripción

SPAEB es una aplicación de escritorio en Java que automatiza el proceso de conciliación bancaria. Permite cargar extractos bancarios en formato PDF, clasificar automáticamente sus movimientos según criterios contables configurables, ejecutar la conciliación y exportar los resultados.

---

## Tecnologías

| Tecnología | Versión | Rol |
|---|---|---|
| Java | JDK 17 | Lenguaje principal (POO, JDBC, Swing) |
| MySQL | 8.0 | Persistencia de datos (3FN) |
| Apache PDFBox | 3.0.1 | Parseo de extractos PDF (Iteración 2+) |
| Apache POI | 5.2.5 | Exportación Excel/CSV (Iteración 3+) |
| Maven | 3.9+ | Gestión de dependencias y build |

---

## Arquitectura

El sistema sigue el patrón **MVC (Modelo-Vista-Controlador)** con arquitectura en **3 capas**:

```
┌─────────────────────────────────────────────┐
│           Capa de Presentación              │
│         com.spaeb.view (Swing)              │
├─────────────────────────────────────────────┤
│         Capa de Lógica de Negocio           │
│  com.spaeb.controller + com.spaeb.service  │
├─────────────────────────────────────────────┤
│           Capa de Persistencia              │
│      com.spaeb.dao + MySQL 8.0 (JDBC)      │
└─────────────────────────────────────────────┘
```

### Paquetes

| Paquete | Descripción |
|---|---|
| `com.spaeb.model` | Entidades del dominio (Extracto, Movimiento, etc.) |
| `com.spaeb.dao` | Acceso a datos (CRUD sobre MySQL vía JDBC) |
| `com.spaeb.service` | Lógica de negocio: parseo PDF, clasificación, conciliación |
| `com.spaeb.controller` | Controladores MVC: orquestan vista ↔ servicio ↔ DAO |
| `com.spaeb.view` | Interfaz gráfica Swing |
| `com.spaeb.config` | Configuración de conexión MySQL (Singleton) |

---

## Estructura del proyecto

```
SPAEB/
├── pom.xml                          # Dependencias Maven
├── README.md
├── sql/
│   ├── 01_schema.sql                # DDL: creación del esquema MySQL
│   └── 02_seed.sql                  # DML: datos iniciales
└── src/main/java/com/spaeb/
    ├── Main.java                    # Punto de entrada
    ├── config/
    │   └── DatabaseConfig.java      # Singleton de conexión MySQL
    ├── model/
    │   ├── Usuario.java
    │   ├── EntidadBancaria.java
    │   ├── ColumnaContable.java
    │   ├── CriterioClasificacion.java
    │   ├── Movimiento.java
    │   ├── Extracto.java
    │   └── Conciliacion.java
    ├── dao/
    │   ├── ExtractoDAO.java
    │   ├── MovimientoDAO.java
    │   ├── CriterioClasificacionDAO.java
    │   └── ConciliacionDAO.java
    ├── service/
    │   ├── PdfParserService.java
    │   ├── ClasificacionService.java
    │   └── ConciliacionService.java
    ├── controller/
    │   ├── ExtractoController.java
    │   └── ConciliacionController.java
    └── view/
        └── MainView.java
```

---

## Instalación y configuración

### Prerrequisitos

- Java JDK 17+
- MySQL Server 8.0+
- Maven 3.9+ (o IDE con soporte Maven: IntelliJ IDEA, Eclipse, NetBeans)

### Paso 1: Configurar la base de datos

```sql
-- Ejecutar en MySQL Workbench o línea de comandos:
mysql -u root -p < sql/01_schema.sql
mysql -u root -p < sql/02_seed.sql
```

### Paso 2: Configurar la conexión

Editar `src/main/java/com/spaeb/config/DatabaseConfig.java`:

```java
private static final String USER     = "root";      // tu usuario MySQL
private static final String PASSWORD = "";           // tu contraseña MySQL (en xampp no se requiere pw)
```

### Paso 3: Compilar y ejecutar

```bash
# Con Maven:
mvn clean package
java -jar target/SPAEB-1.0.jar

# O directamente desde IDE:
# Ejecutar com.spaeb.Main
```

---

## Plan de iteraciones (PUD)

| Iteración | Fase PUD | Estado |
|---|---|---|
| **1** | Inicio + Elaboración | ✅ Prototipo operacional (este entregable) |
| **2** | Construcción fase 1 | Motor clasificación + BD completa + UI básica |
| **3** | Construcción fase 2 | Conciliación + exportación + multi-entidad |
| **4** | Transición | Pruebas + documentación + video presentación |

---

## Casos de uso implementados (Iteración 1)

- **CU01** — Cargar extracto bancario PDF
- **CU02** — Clasificar movimientos (automático + manual)
- **CU03** — Ejecutar conciliación bancaria
- **CU04** — Consultar detalle de columna contable
- **CU06** — Gestionar criterios de clasificación

---

## Referencias

- Kendall, K., & Kendall, J. (2011). *Análisis y diseño de sistemas* (8.ª ed.). Pearson Education.
- Jacobson, I., Booch, G., & Rumbaugh, J. (2000). *El Proceso Unificado de Desarrollo de Software*. Addison-Wesley.
- Apache PDFBox: https://pdfbox.apache.org
- MySQL 8.0 Reference Manual: https://dev.mysql.com/doc/refman/8.0/en
- Oracle Java SE 17: https://docs.oracle.com/en/java/javase/17/
