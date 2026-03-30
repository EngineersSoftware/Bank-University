# BancoJava S.A. — Sistema bancario (Java)

Proyecto académico que simula un banco en consola con capas separadas (modelo, repositorio, servicio, patrones y excepciones). Los datos viven **en memoria**; no hay base de datos externa.

---

## Cómo compilar y ejecutar

Desde la carpeta raíz del proyecto (`Bank`):

```bash
javac -d out -encoding UTF-8 src/exception/*.java src/model/*.java src/repository/*.java src/pattern/*.java src/service/*.java src/App.java
java -cp out App
```

En **PowerShell** (Windows), si el comodín `*` no expande bien en `javac`, compila listando los archivos o usa:

```powershell
javac -d out -encoding UTF-8 (Get-ChildItem -Path src -Recurse -Filter *.java).FullName
java -cp out App
```

---

## Flujo general (paso a paso)

1. **Arranque:** `App.main` crea los servicios (`ClienteService`, `CuentaService`, `ReporteService`). Al construir el primero que use `BancoSistema`, se inicializa el **singleton** y los repositorios en memoria.
2. **Clientes:** `ClienteService` valida y registra clientes; los persiste vía `ClienteRepository`.
3. **Cuentas:** `CuentaService` pide a `CuentaFactory` instanciar `CuentaAhorros` o `CuentaCorriente`, enlaza la cuenta al `Cliente` y opera depósitos, retiros y transferencias.
4. **Historial:** Cada operación relevante deja un registro en `TransaccionRepository` como objetos `Transaccion`.
5. **Reportes:** `ReporteService` recorre clientes, cuentas y transacciones con **Streams** para estadísticas y resúmenes.
6. **Errores:** Reglas de negocio y persistencia lanzan `BancoException` (o se envuelven excepciones de validación) para fallos controlados.

---

## Capas del proyecto

| Capa / paquete | Rol |
|----------------|-----|
| **(default)** | Punto de entrada: solo orquesta la demo, sin lógica de negocio. |
| **`model`** | Entidades del dominio: cliente, cuentas, transacciones. Herencia y composición. |
| **`repository`** | “Persistencia” simulada: listas en memoria, búsquedas y copias defensivas. |
| **`service`** | Casos de uso: registrar clientes, abrir cuentas, mover dinero, reportes. |
| **`pattern`** | Singleton del sistema (`BancoSistema`) y Factory de cuentas (`CuentaFactory`). |
| **`exception`** | Excepción de dominio con código de error legible. |

Dependencias entre capas (resumen): **App → service → repository / pattern / model**; **service** también usa **exception** para errores uniformes.

---

## Archivo por archivo

### Raíz de `src/`

| Archivo | Qué hace |
|---------|-----------|
| **`App.java`** | `main`: imprime cabecera, instancia servicios y ejecuta `ejecutarDemo` en fases (registro, cuentas, operaciones, transferencias, pruebas de errores, streams/reportes, reporte completo). Incluye `demostrarManejoDeErrores` con `try/catch` de `BancoException`. |

### `model/`

| Archivo | Qué hace |
|---------|-----------|
| **`Cliente.java`** | Cliente con identificación, nombre, email, teléfono y lista de `CuentaBancaria`. Valida ID (6–12 dígitos), nombre y email en el constructor y setters. `getCuentas()` devuelve lista no modificable; `agregarCuenta` enlaza una cuenta al cliente. |
| **`CuentaBancaria.java`** | Clase abstracta: número `COL-` + UUID corto, saldo, titular (`Cliente`), fecha de creación, bandera `activa`. Define `depositar`/`retirar` con validaciones; subclases implementan `getTipoCuenta` y `calcularInteresMensual`. |
| **`CuentaAhorros.java`** | Extiende `CuentaBancaria`: tasa de interés mensual fija, límite de retiros por “mes” lógico (contador en memoria). `retirar` incrementa el contador y puede bloquearse al superar el límite. |
| **`CuentaCorriente.java`** | Extiende `CuentaBancaria`: sobregiro permitido hasta `limiteSobregiro`. `retirar` permite fondos hasta saldo + límite; interés mensual con tasa distinta a ahorros. |
| **`Transaccion.java`** | Registro inmutable de una operación: id, `TipoTransaccion` (depósito, retiro, transferencia origen/destino), montos, saldos antes/después, fecha, cuenta origen, descripción. |

### `repository/`

| Archivo | Qué hace |
|---------|-----------|
| **`ClienteRepository.java`** | Lista en memoria de `Cliente`. `guardar` evita duplicados por identificación (`BancoException` si falla). `buscarPorIdentificacion` devuelve `Optional`; `obtenerTodos` copia la lista. |
| **`TransaccionRepository.java`** | Lista en memoria de `Transaccion`. `registrar` añade al historial; `buscarPorCuenta` filtra por número de cuenta con Streams; `obtenerTodas` devuelve copia. |

### `service/`

| Archivo | Qué hace |
|---------|-----------|
| **`ClienteService.java`** | Obtiene `ClienteRepository` desde `BancoSistema`. `registrarCliente` crea `Cliente` y persiste; traduce `IllegalArgumentException` a `BancoException`. Búsquedas y `mostrarClientesConMultiplesCuentas` (Stream sobre clientes con más de una cuenta). |
| **`CuentaService.java`** | Obtiene `TransaccionRepository` desde el singleton. `abrirCuenta` usa `CuentaFactory` y asocia la cuenta al titular. `depositar`, `retirar` y `transferir` validan cuenta activa, delegan en el modelo, registran `Transaccion` y usan `try/finally` para mensajes de auditoría en consola. Incluye consultas con Streams: cuentas activas, agrupación por tipo, saldo total, depósitos sobre umbral, historial por cuenta. |
| **`ReporteService.java`** | Solo lectura/análisis: cuentas activas ordenadas por saldo, estadísticas (`summaryStatistics`), cuenta con mayor saldo (`Optional`), resumen por cliente, volumen de depósitos/retiros, y `generarReporteCompleto` que encadena todo y muestra el estado del `BancoSistema`. |

### `pattern/`

| Archivo | Qué hace |
|---------|-----------|
| **`BancoSistema.java`** | **Singleton** (doble comprobación sincronizada): una instancia con nombre y versión del banco, un `ClienteRepository` y un `TransaccionRepository`. Expone getters y `mostrarEstado` (conteos). |
| **`CuentaFactory.java`** | **Factory Method** estático: enum `TipoCuenta` (`AHORROS`, `CORRIENTE`); `crearCuenta` devuelve `CuentaBancaria` concreta sin que el llamador use `new` directo sobre subclases (facilita extender tipos de cuenta). |

### `exception/`

| Archivo | Qué hace |
|---------|-----------|
| **`BancoException.java`** | `RuntimeException` con `codigoError` (p. ej. `CLI-001`, `DEP-001`) y mensaje; constructor con causa opcional; `toString` formateado para logs o consola. |

---

## Patrones y conceptos destacados

- **Singleton:** `BancoSistema` — un solo “núcleo” con repositorios compartidos.
- **Factory:** `CuentaFactory` — creación centralizada de tipos de cuenta.
- **Herencia:** `CuentaAhorros` y `CuentaCorriente` extienden `CuentaBancaria`.
- **Streams:** filtros, `map`, `flatMap`, `collect`, `summaryStatistics`, `Optional` en servicios de cuenta y reportes.

---

## Estructura de carpetas

```
Bank/
├── src/
│   ├── App.java
│   ├── exception/
│   │   └── BancoException.java
│   ├── model/
│   │   ├── Cliente.java
│   │   ├── CuentaBancaria.java
│   │   ├── CuentaAhorros.java
│   │   ├── CuentaCorriente.java
│   │   └── Transaccion.java
│   ├── pattern/
│   │   ├── BancoSistema.java
│   │   └── CuentaFactory.java
│   ├── repository/
│   │   ├── ClienteRepository.java
│   │   └── TransaccionRepository.java
│   └── service/
│       ├── ClienteService.java
│       ├── CuentaService.java
│       └── ReporteService.java
└── README.md
```

---

## Nota académica

El proyecto prioriza **OOP**, **SOLID** (especialmente responsabilidad única), separación por capas y demostración de **manejo de excepciones** y **API de Streams** de Java. Para un entorno real se sustituirían los repositorios en memoria por JDBC/JPA u otro almacenamiento y se añadirían pruebas automatizadas y registro de logs profesional.
