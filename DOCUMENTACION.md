# Documentación — UNIAJC Logistics Core

> Prototipo académico que integra los cinco patrones de diseño de comportamiento
> (Chain of Responsibility, State, Strategy, Observer y Command) en un núcleo de
> procesamiento de pedidos de comercio electrónico.

---

## Tabla de contenidos

1. [Descripción general del proyecto](#1-descripción-general-del-proyecto)
2. [Planteamiento del problema y solución propuesta](#2-planteamiento-del-problema-y-solución-propuesta)
3. [Objetivos del sistema](#3-objetivos-del-sistema)
4. [Arquitectura del software](#4-arquitectura-del-software)
5. [Estructura completa de paquetes](#5-estructura-completa-de-paquetes)
6. [Responsabilidad de cada clase e interfaz](#6-responsabilidad-de-cada-clase-e-interfaz)
7. [Explicación de la integración de los cinco patrones](#7-explicación-de-la-integración-de-los-cinco-patrones)
8. [Explicación de la aplicación de los principios SOLID](#8-explicación-de-la-aplicación-de-los-principios-solid)
9. [Pruebas unitarias y sus resultados](#9-pruebas-unitarias-y-sus-resultados)
10. [Ejemplo de ejecución del sistema](#10-ejemplo-de-ejecución-del-sistema)
11. [Guía de configuración y ejecución del proyecto](#11-guía-de-configuración-y-ejecución-del-proyecto)
12. [Plan de commits incrementales para Git](#12-plan-de-commits-incrementales-para-git)
13. [Conclusiones técnicas](#13-conclusiones-técnicas)
14. [Rúbrica de autoevaluación](#14-rúbrica-de-autoevaluación)
15. [Diagramas UML](#15-diagramas-uml)

---

## 1. Descripción general del proyecto

**UNIAJC Logistics Core** es el núcleo de procesamiento de pedidos de una plataforma
de comercio electrónico y logística. Se trata de un prototipo académico desarrollado
en **Java 17**, construido con **Maven** y probado con **JUnit 5**.

El sistema cubre el ciclo completo de vida de un pedido: creación, validación,
pago, preparación, envío, entrega y cancelación; permitiendo además operaciones
administrativas reversibles (descuentos, cambios de dirección) y notificaciones
automáticas a clientes, bodega y auditoría.

La arquitectura está organizada en **diez paquetes** desacoplados, cada uno con
una responsabilidad clara, e integra cinco patrones de diseño de comportamiento
del catálogo **Gang of Four (GoF)**.

---

## 2. Planteamiento del problema y solución propuesta

### Problema

La versión previa de UNIAJC Logistics presentaba:

- **Alto acoplamiento:** las clases principales (`Pedido`, `ProcesadorPedidos`)
  contenían lógica de validación, cálculo de envío, gestión de estado, notificaciones
  y operaciones administrativas todo mezclado.
- **Alta complejidad ciclomática:** el comportamiento dependía de largas cadenas
  `if/else` y bloques `switch` sobre el estado del pedido y sobre la modalidad de envío.
- **Violación del OCP:** cada nueva validación, modalidad de envío, estado, tipo de
  notificación u operación administrativa obligaba a modificar las clases existentes,
  generando riesgo de regresión.

### Solución propuesta

Rediseñar el núcleo aplicando cinco patrones de diseño de comportamiento,
siguiendo los principios SOLID, especialmente el **OCP**. Cada patrón encapsula
una dimensión de variabilidad del sistema:

| Dimensión de variabilidad      | Patrón aplicado          |
|--------------------------------|--------------------------|
| Reglas de validación           | Chain of Responsibility  |
| Comportamiento según estado    | State                    |
| Modalidad de cálculo de envío  | Strategy                 |
| Reacción a transiciones        | Observer                 |
| Operaciones reversibles        | Command                  |

Cada patrón se implementó mediante interfaces, polimorfismo y delegación,
eliminando por completo las cadenas `if/else` y los `switch` para decidir
comportamientos según estado o estrategia.

---

## 3. Objetivos del sistema

### Objetivo general

Diseñar, desarrollar, documentar e implementar un prototipo funcional que
demuestre la correcta integración de los cinco patrones de diseño de
comportamiento en un único sistema de procesamiento de pedidos.

### Objetivos específicos

1. Eliminar las cadenas `if/else` y `switch` para decidir comportamientos según
   estado del pedido o tipo de envío.
2. Permitir incorporar nuevas validaciones, estados, estrategias de envío,
   observadores y comandos sin modificar las clases existentes (OCP).
3. Garantizar bajo acoplamiento y alta cohesión entre paquetes.
4. Proveer un historial de comandos reversibles respetando las restricciones
   de estado del pedido.
5. Implementar un sistema de eventos tipado que evite condicionales internos
   en los observadores (en particular `BodegaListener`).
6. Proveer al menos ocho pruebas unitarias JUnit 5 que cubran los
   comportamientos críticos de cada patrón y la integración entre ellos.

---

## 4. Arquitectura del software

### Estilo arquitectónico

**Arquitectura hexagonal simplificada (Ports & Adapters)** con capas:

```
                ┌─────────────────────────────────────────────┐
                │                  app (CLI)                  │
                │                  Main                       │
                └──────────────────────┬──────────────────────┘
                                       │  usa
                ┌──────────────────────▼──────────────────────┐
                │              servicio (orquestador)         │
                │            ServicioPedidos                  │
                └───┬───────┬───────┬───────┬───────┬─────┬───┘
                    │       │       │       │       │     │
        ┌───────────▼┐  ┌──▼───┐ ┌─▼────┐ ┌▼──────┐ ┌▼────┐ ┌▼─────────────┐
        │ validacion │  │estado│ │ envio│ │eventos│ │cmds │ │ repository   │
        │  (Chain)   │  │(State)│ │(Strat)│ │(Obs) │ │(Cmd)│ │   (Port)     │
        └────────────┘  └──────┘ └──────┘ └───────┘ └─────┘ └──────┬───────┘
                                                                   │
                                                            ┌──────▼───────┐
                                                            │  dominio     │
                                                            │ (entidades)  │
                                                            │   exception  │
                                                            └──────────────┘
```

### Flujo de dependencias

- `app` → `servicio`
- `servicio` → `validacion`, `estado`, `envio`, `eventos`, `comandos`, `repository`
- Todos los paquetes anteriores → `dominio`, `exception`
- `dominio` y `exception` no dependen de ningún otro paquete del proyecto.

### Sin dependencias circulares

El diseño garantiza que no existan ciclos de dependencia entre paquetes.
`dominio` y `exception` son los cimientos; ningún paquete de patrón depende
de `servicio` ni de `app`.

---

## 5. Estructura completa de paquetes

| Paquete          | Responsabilidad                                                                       |
|------------------|---------------------------------------------------------------------------------------|
| `dominio`        | Entidades principales y objetos de valor (Pedido, Cliente, Producto, Línea, Dirección).|
| `validacion`     | Interfaz `Validador`, `CadenaValidacion`, validadores concretos, `ResultadoValidacion`.|
| `estado`         | Interfaz `EstadoPedido`, `EstadoAbstracto`, los 6 estados concretos, `CatalogoEstados`.|
| `envio`          | Interfaz `EstrategiaEnvio` y 4 estrategias concretas (Estandar, Express, Internacional, Dron).|
| `eventos`        | `EventoPedido` (base), 5 eventos concretos, `PublicadorEventos`, `Observador`, 3 observadores.|
| `comandos`       | Interfaz `Comando`, `AplicarDescuentoCommand`, `CambiarDireccionCommand`, `HistorialComandos`.|
| `servicio`       | `ServicioPedidos`: orquesta los cinco patrones.                                       |
| `repository`     | Interfaz `PedidoRepository` e implementación en memoria.                              |
| `exception`      | Jerarquía de excepciones de dominio.                                                  |
| `app`            | `Main`: CLI interactiva separada de la lógica de negocio.                             |
| `test`           | Pruebas JUnit 5 (6 clases de test + helper `DatosDePrueba`).                          |

---

## 6. Responsabilidad de cada clase e interfaz

### `dominio`

| Clase           | Tipo                | Responsabilidad                                                            |
|-----------------|---------------------|----------------------------------------------------------------------------|
| `Pedido`        | Agregado raíz       | Centraliza los datos del pedido y delega el comportamiento a `EstadoPedido` (State) y `EstrategiaEnvio` (Strategy). |
| `Cliente`       | Entidad             | Datos del cliente (incluye `tieneHistorialPrevio`, usado por ValidadorDeFraude).|
| `Producto`      | Entidad             | Datos del producto y stock disponible.                                     |
| `LineaPedido`   | Objeto de valor      | Asociación inmutable Producto + cantidad. Calcula subtotal y peso.         |
| `Direccion`     | Objeto de valor      | Inmutable; identifica zona geográfica para cobertura y envío internacional.|

### `validacion`

| Clase / Interfaz        | Tipo                  | Responsabilidad                                          |
|-------------------------|-----------------------|----------------------------------------------------------|
| `Validador`             | Interfaz              | Define `validar(Pedido, ResultadoValidacion)` con lógica default de cadena y `ejecutar(Pedido)` abstracto. |
| `ValidadorAbstracto`    | Clase abstracta       | Mantiene el puntero `siguiente` (DRY).                   |
| `ValidadorDeStock`      | Implementación        | Verifica stock por línea.                                |
| `ValidadorDeFraude`     | Implementación        | Rechaza montos > umbral cuando el cliente no tiene historial. |
| `ValidadorDeCobertura`  | Implementación        | Verifica que la zona de destino esté cubierta.           |
| `CadenaValidacion`      | Orquestador           | Permite agregar, quitar, reordenar y procesar la cadena. |
| `ResultadoValidacion`   | Objeto de valor       | Resultado inmutable con `valido`, `nombreValidador`, `motivo`. |

### `estado`

| Clase / Interfaz        | Tipo                  | Responsabilidad                                          |
|-------------------------|-----------------------|----------------------------------------------------------|
| `EstadoPedido`          | Interfaz              | Define transiciones, cambio de estrategia y permisos administrativos. |
| `EstadoAbstracto`       | Clase abstracta       | Lanza `TransicionEstadoException` por defecto para todas las transiciones; las subclases sobrescriben solo las válidas (Template Method). |
| `PendienteEstado`       | Implementación        | Permite `pagar()`, `cancelar()`, cambiar envío y comandos administrativos. |
| `PagadoEstado`          | Implementación        | Permite `preparar()`, `cancelar()` y comandos administrativos. |
| `EnPreparacionEstado`   | Implementación        | Permite `enviar()`, `cancelar()` y comandos administrativos. |
| `EnviadoEstado`         | Implementación        | Permite `entregar()`. Prohíbe `cancelar()` (lanza excepción). |
| `EntregadoEstado`       | Implementación        | Estado terminal: ningún método válido.                   |
| `CanceladoEstado`       | Implementación        | Estado terminal: ningún método válido.                   |
| `CatalogoEstados`       | Utilidad              | Mapa estático nombre→estado para consulta.               |

### `envio`

| Clase / Interfaz        | Tipo                  | Responsabilidad                                          |
|-------------------------|-----------------------|----------------------------------------------------------|
| `EstrategiaEnvio`       | Interfaz              | Define `calcularCosto(Pedido)` y `getNombre()`.          |
| `EnvioEstandar`         | Implementación        | Tarifa base + costo por kg.                              |
| `EnvioExpress`          | Implementación        | Tarifa base × 1,8 + recargo por prioridad.               |
| `EnvioInternacional`    | Implementación        | Tarifa por zona + recargo arancelario.                   |
| `EnvioDron`             | Implementación        | Nueva estrategia agregada para demostrar OCP.            |
| `CatalogoEstrategiasEnvio` | Registro            | Resuelve modalidad a fábrica de estrategia sin `switch`. |

### `eventos`

| Clase / Interfaz        | Tipo                  | Responsabilidad                                          |
|-------------------------|-----------------------|----------------------------------------------------------|
| `EventoPedido`          | Clase abstracta base  | Mantiene pedido, estadoAnterior, estadoNuevo, timestamp. |
| `EventoPedidoPagado`    | Evento concreto       | Publicado al pagar.                                      |
| `EventoPedidoEnPreparacion` | Evento concreto    | Publicado al preparar.                                   |
| `EventoPedidoEnviado`   | Evento concreto       | Publicado al enviar.                                     |
| `EventoPedidoEntregado` | Evento concreto       | Publicado al entregar.                                   |
| `EventoPedidoCancelado` | Evento concreto       | Publicado al cancelar.                                   |
| `Observador<T>`         | Interfaz funcional    | `manejar(T evento)`.                                     |
| `PublicadorEventos`     | Orquestador           | Mantiene suscripciones por tipo y publica eventos.       |
| `ClienteNotificador`    | Observador            | Se suscribe a `EventoPedido` (recibe todo). Notifica al cliente. |
| `BodegaListener`        | Observador tipado     | Se suscribe SOLO a `EventoPedidoPagado`. Genera orden de alistamiento. |
| `AuditoriaLogger`       | Observador            | Se suscribe a `EventoPedido`. Registra cada transición. |

### `comandos`

| Clase / Interfaz        | Tipo                  | Responsabilidad                                          |
|-------------------------|-----------------------|----------------------------------------------------------|
| `Comando`               | Interfaz              | Define `execute()`, `undo()`, `puedeDeshacer()`, `descripcion()`. |
| `AplicarDescuentoCommand` | Implementación      | Aplica % descuento; conserva valor anterior para undo.   |
| `CambiarDireccionCommand` | Implementación      | Cambia dirección; conserva la anterior para undo.        |
| `HistorialComandos`     | Orquestador           | Pila LIFO de comandos; soporta `deshacerUltimo()`.       |

### `servicio`

| Clase                | Tipo            | Responsabilidad                                                            |
|----------------------|-----------------|----------------------------------------------------------------------------|
| `ServicioPedidos`    | Servicio        | Único punto que orquesta los cinco patrones. Expone operaciones de negocio.|

### `repository`

| Interfaz / Clase            | Tipo                | Responsabilidad                                  |
|-----------------------------|---------------------|--------------------------------------------------|
| `PedidoRepository`          | Interfaz (port)     | Contrato de persistencia (`guardar`, `buscarPorId`, `buscarTodos`). |
| `PedidoRepositoryEnMemoria` | Adaptador           | Implementación con `ConcurrentHashMap`.          |

### `exception`

| Clase                       | Responsabilidad                                                  |
|-----------------------------|------------------------------------------------------------------|
| `LogisticsException`        | Raíz de la jerarquía.                                            |
| `ValidacionException`       | Lanzada cuando la cadena de validación rechaza un pedido.        |
| `TransicionEstadoException` | Lanzada cuando una transición de estado no es permitida.         |
| `EstadoTerminalException`   | Lanzada al intentar operar sobre un estado terminal.             |
| `ComandoException`          | Lanzada ante errores de ejecución/deshacer de comandos.          |

### `app`

| Clase | Responsabilidad                                              |
|-------|--------------------------------------------------------------|
| `Main`| CLI interactiva; configura la infraestructura y ofrece menú. |

---

## 7. Explicación de la integración de los cinco patrones

### 7.1 Chain of Responsibility — Cadena de validación

- **Interfaz:** `Validador` con método default `validar(Pedido, ResultadoValidacion)`
  que orquesta la cadena (si el validador actual aprueba, llama al siguiente;
  si rechaza, detiene).
- **Clase base:** `ValidadorAbstracto` mantiene el puntero `siguiente`.
- **Validadores concretos:** `ValidadorDeStock`, `ValidadorDeFraude`,
  `ValidadorDeCobertura`, cada uno con una sola responsabilidad.
- **Orquestador:** `CadenaValidacion` permite `agregar`, `quitar`, `reordenar`
  validadores en tiempo de ejecución sin tocar el núcleo del sistema.
- **Integración:** `ServicioPedidos.procesarPedido(Pedido)` invoca la cadena
  antes de aceptar el pedido; el `ResultadoValidacion` contiene el motivo exacto
  del rechazo cuando aplica.

### 7.2 State — Ciclo de vida del pedido

- **Interfaz:** `EstadoPedido` define `pagar`, `preparar`, `enviar`, `entregar`,
  `cancelar`, `getNombre`.
- **Clase base:** `EstadoAbstracto` lanza `TransicionEstadoException` por defecto
  en todos los métodos (Template Method); las subclases sobrescriben solo las
  transiciones válidas desde su estado.
- **Estados concretos:** `PendienteEstado`, `PagadoEstado`, `EnPreparacionEstado`,
  `EnviadoEstado`, `EntregadoEstado`, `CanceladoEstado`.
- **Sin switch/if-else:** el `Pedido` simplemente delega en `estado.pagar(this)`
  etc.; el polimorfismo decide el comportamiento.
- **Integración:** `ServicioPedidos` llama a los métodos del `Pedido` (`pagar()`,
  `preparar()`, ...) y publica el evento correspondiente tras cada transición exitosa.

### 7.3 Strategy — Modalidades de envío

- **Interfaz:** `EstrategiaEnvio` define `calcularCosto(Pedido)` y `getNombre()`.
- **Estrategias concretas:** `EnvioEstandar`, `EnvioExpress`, `EnvioInternacional`.
- **Nueva estrategia (OCP):** `EnvioDron` se añadió sin tocar ninguna clase
  existente; el `Pedido` simplemente la usa vía `setEstrategiaEnvio(...)`.
- **Integración:** `Pedido.getCostoEnvio()` delega en la estrategia actual;
  `ServicioPedidos.cambiarEstrategiaEnvio` permite al cliente cambiarla antes
  del pago, y `Pedido.getTotal()` recalcula automáticamente.

### 7.4 Observer — Notificaciones tipadas

- **Interfaz:** `Observador<T extends EventoPedido>` (funcional).
- **Eventos:** jerarquía con `EventoPedido` como base y 5 subclases concretas
  (`EventoPedidoPagado`, `EventoPedidoEnPreparacion`, `EventoPedidoEnviado`,
  `EventoPedidoEntregado`, `EventoPedidoCancelado`).
- **Publicador:** `PublicadorEventos` mantiene `Map<Class<? extends EventoPedido>,
  List<Observador<?>>>` y publica usando `isAssignableFrom` para que un suscriptor
  a `EventoPedido` reciba todos los subtipos.
- **BodegaListener sin condicionales:** se suscribe ÚNICAMENTE a
  `EventoPedidoPagado.class`. El publicador nunca le entrega otros eventos,
  evitando cualquier `if (estado == Pagado)`.
- **ClienteNotificador y AuditoriaLogger** se suscriben a `EventoPedido.class`
  (clase base), recibiendo todos los eventos.
- **Integración:** tras cada transición exitosa, `ServicioPedidos` construye el
  evento concreto y llama a `publicador.publicar(evento)`.

### 7.5 Command — Operaciones reversibles

- **Interfaz:** `Comando` define `execute()`, `undo()`, `puedeDeshacer()`, `descripcion()`.
- **Comandos concretos:** `AplicarDescuentoCommand` (conserva % anterior),
  `CambiarDireccionCommand` (conserva dirección anterior).
- **Historial:** `HistorialComandos` apila comandos ejecutados y soporta
  `deshacerUltimo()`, validando previamente `puedeDeshacer()`.
- **Restricción de estado:** los comandos delegan la autorización al estado
  actual mediante `validarComandoAdministrativo`; Pendiente, Pagado y
  EnPreparacion permiten la operación, mientras Enviado, Entregado y Cancelado
  la rechazan mediante una excepción de dominio. No se comparan clases de estado.
- **Integración:** `ServicioPedidos.aplicarDescuento` y `cambiarDireccion`
  ejecutan los comandos a través del historial; al enviar el pedido, el servicio
  invoca `historial.bloquear()` para impedir futuras reversiones.

### 7.6 Colaboración entre los cinco patrones

Un mismo flujo de pedido (crear → validar → pagar → preparar → enviar →
entregar) involucra a los cinco patrones simultáneamente:

1. `ServicioPedidos.crearPedido` construye un `Pedido` (dominio) con una
   `EstrategiaEnvio` inicial (Strategy).
2. `ServicioPedidos.procesarPedido` pasa el pedido por la `CadenaValidacion`
   (Chain of Responsibility). Si se rechaza, se registra el motivo exacto.
3. Si la validación es exitosa, el cliente puede cambiar la estrategia
   (Strategy) antes del pago; el total se recalcula automáticamente.
4. `ServicioPedidos.pagarPedido` invoca `Pedido.pagar()`, que delega al estado
   actual (State). Si la transición es exitosa, el servicio publica un
   `EventoPedidoPagado` (Observer), notificando al cliente, bodega y auditoría.
5. Antes del envío, el operador puede ejecutar comandos administrativos
   (Command): aplicar descuento, cambiar dirección. Estos quedan en el
   historial y pueden deshacerse.
6. Al enviar el pedido, `ServicioPedidos.enviarPedido` bloquea el historial
   de comandos: ninguna reversión es posible a partir de aquí (regla del
   proyecto).
7. La auditoría registra cada transición con timestamp y estado anterior/nuevo.

---

## 8. Explicación de la aplicación de los principios SOLID

### S — Single Responsibility Principle

Cada clase tiene **una sola razón para cambiar**:

- `ValidadorDeStock` solo cambia si cambian las reglas de stock.
- `PagadoEstado` solo cambia si cambian las transiciones válidas desde Pagado.
- `EnvioExpress` solo cambia si cambia la fórmula de envío express.
- `BodegaListener` solo cambia si cambia la lógica de alistamiento.
- `AplicarDescuentoCommand` solo cambia si cambia la lógica de descuento.

### O — Open/Closed Principle

Cada patrón está diseñado para extensión sin modificación:

- **Nuevos validadores:** implementar `Validador` y agregarlos a la `CadenaValidacion`.
- **Nuevos estados:** extender `EstadoAbstracto` (en la práctica, los estados son
  cerrados por la naturaleza del dominio, pero la arquitectura lo permitiría).
- **Nuevas estrategias:** implementar `EstrategiaEnvio`. **Demostrado con `EnvioDron`**,
  que se añadió sin tocar `EnvioEstandar`, `EnvioExpress`, `EnvioInternacional`,
  `Pedido` ni `EstrategiaEnvio`.
- **Nuevos observadores:** implementar `Observador<T>` y suscribirse al tipo de
  evento deseado.
- **Nuevos comandos:** implementar `Comando` y pasarlos al `HistorialComandos`.

### L — Liskov Substitution Principle

Cualquier `EstadoPedido` puede sustituir a otro sin romper el comportamiento del
`Pedido`. Lo mismo aplica para `EstrategiaEnvio`, `Validador`, `Observador<T>` y
`Comando`. Las pruebas verifican esta sustituibilidad implícitamente al cambiar
estrategias y estados sin romper el pedido.

### I — Interface Segregation Principle

- `Observador<T>` es una interfaz funcional con un solo método.
- `Comando` declara solo los métodos necesarios.
- `Validador` no mezcla responsabilidades de orquestación (eso lo hace `CadenaValidacion`).
- `EstadoPedido` no expone métodos internos: solo las operaciones de transición.

### D — Dependency Inversion Principle

- `ServicioPedidos` depende de **interfaces**: `CadenaValidacion` (que internamente
  usa `Validador`), `PublicadorEventos`, `PedidoRepository`.
- Las implementaciones concretas (`PedidoRepositoryEnMemoria`,
  `ValidadorDeStock`, etc.) se inyectan en el constructor.
- `Pedido` depende de la abstracción `EstadoPedido` y `EstrategiaEnvio`, no de
  clases concretas.

---

## 9. Pruebas unitarias y sus resultados

La última ejecución de Maven compartida para este proyecto reportó **57 pruebas**
con 0 fallos, 0 errores y 0 omitidas, superando el mínimo de 8 pruebas exigido.
El número debe confirmarse ejecutando nuevamente `mvn clean test` después de
estos últimos cambios.

### Resumen de ejecución

```
[INFO] Results:
[INFO] Tests run: 57, Failures: 0, Errors: 0, Skipped: 0 (última ejecución compartida; repetir tras los cambios actuales)
[INFO] BUILD SUCCESS
```

### Cobertura de las 8 pruebas obligatorias (y las adicionales)

| #  | Comportamiento verificado                                        | Resultado esperado                              | Clase / Método                                            |
|----|------------------------------------------------------------------|--------------------------------------------------|------------------------------------------------------------|
| 1  | Validación correcta de disponibilidad de stock                   | `ResultadoValidacion.isValido() == true`        | `CadenaValidacionTest.validadorDeStock_aceptaPedidoConStockSuficiente` |
| 2  | Rechazo por fraude (monto > umbral + sin historial)              | `isValido() == false` y `nombreValidador = ValidadorDeFraude` | `CadenaValidacionTest.validadorDeFraude_rechazaPedidoRiesgoso` |
| 3  | Rechazo por falta de cobertura                                   | `isValido() == false` y motivo contiene la zona | `CadenaValidacionTest.validadorDeCobertura_rechazaZonaNoCubierta` |
| 4  | Transición inválida entre estados (Preparar desde Pendiente)     | Lanza `TransicionEstadoException`               | `EstadoPedidoTest.noSePuedePrepararDesdePendiente`        |
| 5  | Cancelación de pedido Enviado restringida                         | Lanza `TransicionEstadoException`               | `EstadoPedidoTest.noSePuedeCancelarPedidoEnviado`         |
| 6  | Cambio dinámico de estrategia recalcula el total                  | Los totales difieren al cambiar estrategia       | `EstrategiaEnvioTest.cambioDinamicoDeEstrategia_recalculaTotal` |
| 7  | BodegaListener solo reacciona al evento de pago                   | Solo 1 orden de alistamiento al publicar 4 eventos | `ObservadoresTest.bodegaListener_soloReaccionaAPago`      |
| 8  | Incorporación de nueva estrategia (EnvioDron) sin modificar clases| El costo se calcula y el total es coherente      | `EstrategiaEnvioTest.nuevaEstrategiaDron_noModificaClasesExistentes` |
| +  | AplicarDescuentoCommand: execute y undo                           | Aplica y revierte correctamente                  | `ComandosTest.aplicarDescuento_execute` y `_undoRestauraDescuento` |
| +  | CambiarDireccionCommand: execute y undo                           | Aplica y revierte correctamente                  | `ComandosTest.cambiarDireccion_executeYUndo`              |
| +  | Restricción undo tras envío                                       | Lanza `ComandoException`                         | `ComandosTest.noSePuedeDeshacerTrasEnviado`               |
| +  | Estado terminal Entregado                                         | Lanza `EstadoTerminalException` en cualquier transición | `EstadoPedidoTest.estadoEntregadoEsTerminal`              |
| +  | Estado terminal Cancelado                                         | Lanza `EstadoTerminalException`                  | `EstadoPedidoTest.estadoCanceladoEsTerminal`              |
| +  | Cadena configurable (agregar/quitar/reordenar) — OCP             | Sin un validador, el pedido pasa                 | `CadenaValidacionTest.cadena_esConfigurableDinamicamente` |
| +  | Flujo end-to-end completo                                         | 4 transiciones, 4 notificaciones, 1 orden bodega | `ServicioPedidosTest.flujoCompletoExitoso`                |
| +  | Repository almacena y recupera                                    | `buscarPorId` y `buscarTodos` funcionan          | `ServicioPedidosTest.repository_almacenaYRecupera`        |

---

## 10. Ejemplo de ejecución del sistema

```text
==========================================================
  UNIAJC LOGISTICS CORE — Prototipo de Pedidos
  Patrones: Chain of Responsibility · State · Strategy ·
            Observer · Command
==========================================================

--- MENÚ PRINCIPAL ---
 1. Crear pedido de demostración
 2. Listar pedidos
 3. Consultar pedido por ID
 4. Procesar pedido (validar)
 5. Cambiar estrategia de envío
 6. Pagar pedido
 7. Pasar a preparación
 8. Enviar pedido
 9. Entregar pedido
10. Cancelar pedido
11. Aplicar descuento
12. Cambiar dirección de envío
13. Deshacer último comando
14. Ver notificaciones enviadas
15. Ver auditoría de transiciones
16. Ver historial de comandos
17. Ver órdenes de bodega
 0. Salir
Seleccione una opción: 1

Nombre del cliente: Ana Pérez
Email del cliente: ana@correo.com
¿Tiene historial previo? (s/n): s
Zona geográfica (...): Sudamérica
Ciudad: Cali
País: Colombia
Calle: Calle 12 #34-56
Productos disponibles:
  1. Laptop Dell (P001) - $2500000 - stock: 10
  2. Mouse Logitech (P002) - $80000 - stock: 50
  3. Teclado Mecánico (P003) - $180000 - stock: 20
  4. Monitor 27" (P004) - $1200000 - stock: 5
Seleccione producto (1-4): 2
Cantidad: 3
Modalidad de envío:
  1. Estándar
  2. Express
  3. Internacional
  4. Dron (OCP demo)
Seleccione (1-4): 1
Pedido creado y validado: PED-AB12CD34
  Subtotal: $240000
  Envío (Envío Estándar): $5600.00
  Total:    $245600.00

El pedido se registra únicamente después de superar los tres validadores.

Seleccione una opción: 11
ID del pedido: PED-AB12CD34
Porcentaje de descuento (0-100): 10
Descuento aplicado. Total antes: $245600.00 | ahora: $221600.00

Seleccione una opción: 13
Último comando deshecho correctamente.

Seleccione una opción: 6
ID del pedido: PED-AB12CD34
Pedido pagado. Estado actual: Pagado

Seleccione una opción: 14
[NOTIFICACIÓN → ana@correo.com] Hola Ana Pérez, tu pedido PED-AB12CD34 ha cambiado al estado 'Pagado'.

Seleccione una opción: 17
[ORDEN DE ALISTAMIENTO] Pedido PED-AB12CD34 | Cliente: Ana Pérez | Productos: 1 | Dirección: Calle 12 #34-56, Cali, Colombia (zona: Sudamérica)

Seleccione una opción: 15
 - [2026-11-27T10:30:15] Pedido PED-AB12CD34: Pendiente → Pagado
```

---

## 11. Guía de configuración y ejecución del proyecto

### Requisitos

- JDK 17 o superior (Temurin, OpenJDK, Oracle, etc.)
- Maven 3.8 o superior
- (Opcional) IntelliJ IDEA, Eclipse o VS Code con soporte Maven.

### Pasos

```bash
# 1. Clonar el repositorio (o descomprimir el ZIP entregado)
git clone https://github.com/USUARIO/uniajc-logistics-core.git
cd uniajc-logistics-core

# 2. Compilar
mvn clean compile

# 3. Ejecutar pruebas
mvn test

# 4. Ejecutar la interfaz JavaFX
mvn javafx:run

# 5. Ejecutar la CLI interactiva (opcional)
mvn exec:java

# 6. Empaquetar para distribución — opcional
mvn clean package
```

### Configuración del entorno (si Java no está en el PATH)

```bash
export JAVA_HOME=/ruta/al/jdk-17
export PATH=$JAVA_HOME/bin:$PATH
```

---

## 12. Plan de commits incrementales para Git

Se recomienda subir el proyecto en commits separados, uno por patrón,
siguiendo esta secuencia (Conventional Commits):

```bash
# Inicialización del repositorio
git init
git add .gitignore pom.xml
git commit -m "chore: inicializa proyecto Maven con Java 17 y JUnit 5"

# Paquetes base
git add src/main/java/co/uniajc/logistics/core/exception
git commit -m "feat(exception): añade jerarquía de excepciones de dominio"

git add src/main/java/co/uniajc/logistics/core/dominio
git commit -m "feat(dominio): añade entidades Pedido, Cliente, Producto, LineaPedido, Direccion"

# Patrón 1: State
git add src/main/java/co/uniajc/logistics/core/estado
git commit -m "feat(estado): implementa patrón State con 6 estados concretos"

# Patrón 2: Strategy
git add src/main/java/co/uniajc/logistics/core/envio
git commit -m "feat(envio): implementa patrón Strategy con 3 modalidades + EnvioDron (OCP)"

# Patrón 3: Chain of Responsibility
git add src/main/java/co/uniajc/logistics/core/validacion
git commit -m "feat(validacion): implementa Chain of Responsibility con validadores de stock, fraude y cobertura"

# Patrón 4: Observer
git add src/main/java/co/uniajc/logistics/core/eventos
git commit -m "feat(eventos): implementa Observer con suscripción tipada; BodegaListener solo reacciona a EventoPedidoPagado"

# Patrón 5: Command
git add src/main/java/co/uniajc/logistics/core/comandos
git commit -m "feat(comandos): implementa patrón Command con historial reversible y restricción post-envío"

# Repositorio + servicio
git add src/main/java/co/uniajc/logistics/core/repository
git commit -m "feat(repository): añade interfaz PedidoRepository e implementación en memoria"

git add src/main/java/co/uniajc/logistics/core/servicio
git commit -m "feat(servicio): orquesta los cinco patrones en ServicioPedidos"

# App CLI
git add src/main/java/co/uniajc/logistics/core/app
git commit -m "feat(app): añade CLI interactiva en Main"

# Pruebas
git add src/test
git commit -m "test: amplía pruebas JUnit 5 para los cinco patrones y la integración"

# Documentación
git add README.md DOCUMENTACION.md
git commit -m "docs: añade README y documentación académica completa"

# Push a GitHub
git remote add origin https://github.com/USUARIO/uniajc-logistics-core.git
git branch -M main
git push -u origin main
```

### Mensajes de commit sugeridos (resumen)

| Commit sugerido                                                                  | Patrón / módulo                  |
|----------------------------------------------------------------------------------|----------------------------------|
| `feat(exception): añade jerarquía de excepciones de dominio`                     | exception                        |
| `feat(dominio): añade entidades y objetos de valor`                              | dominio                          |
| `feat(estado): implementa patrón State con 6 estados concretos`                  | State                            |
| `feat(envio): implementa patrón Strategy con EnvioDron (OCP)`                    | Strategy                         |
| `feat(validacion): implementa Chain of Responsibility`                           | Chain of Responsibility          |
| `feat(eventos): implementa Observer con suscripción tipada`                      | Observer                         |
| `feat(comandos): implementa Command con historial reversible`                    | Command                          |
| `feat(servicio): orquesta los cinco patrones en ServicioPedidos`                 | servicio                         |
| `test: amplía pruebas JUnit 5`                                                   | pruebas                          |
| `docs: añade README y documentación académica`                                   | documentación                    |

---

## 13. Conclusiones técnicas

1. **Integración efectiva de los cinco patrones:** cada patrón se implementó de
   forma independiente y, al mismo tiempo, colabora dentro del `ServicioPedidos`
   para resolver un mismo flujo de negocio. No son ejemplos aislados.

2. **Eliminación de condicionales rígidos:** el `Pedido` no contiene ningún
   `switch` ni cadena `if/else` para decidir comportamiento según estado o tipo
   de envío. El polimorfismo (State y Strategy) resuelve el despacho.

3. **OCP demostrado en la práctica:** `EnvioDron` se añadió sin modificar
   ninguna clase existente; las pruebas lo verifican explícitamente.

4. **BodegaListener sin condicionales:** la suscripción tipada a
   `EventoPedidoPagado.class` elimina la necesidad de cualquier `if`
   sobre el estado dentro del observador.

5. **Bajo acoplamiento / alta cohesión:** las dependencias fluyen en un solo
   sentido (app → servicio → patrones → dominio/exception), sin ciclos.

6. **Robustez:** todas las operaciones inválidas (transiciones prohibidas,
   undo post-envío, operaciones sobre estados terminales) lanzan excepciones
   de dominio controladas y descriptivas.

7. **Verificabilidad:** la última ejecución compartida reportó 57 pruebas JUnit 5
   exitosas. Se debe repetir la suite después de los cambios descritos en esta versión.

### Aspectos que podrían mejorarse

- **Persistencia real:** la implementación actual es en memoria. Podría añadirse
  un adaptador JPA o MongoDB implementando `PedidoRepository`.
- **Concurrencia:** el `HistorialComandos` no es thread-safe; podría envolverse
  en una pila sincronizada si se requiere concurrencia.
- **Eventos asíncronos:** la publicación actual es síncrona; en un sistema real
  podría usarse un bus de eventos o un `ExecutorService`.
- **Serialización de eventos:** para persistencia/auditoría externa, los
  eventos podrían implementar serialización JSON.
- **Internacionalización de mensajes:** los textos están en español; podría
  externalizarse a un `ResourceBundle`.

---

## 14. Rúbrica de autoevaluación

| Criterio                                                                 | Peso  | Implementado | Cómo se comprobó                                                                                     | Cumple | Mejoras posibles                              |
|--------------------------------------------------------------------------|-------|---------------|-------------------------------------------------------------------------------------------------------|--------|------------------------------------------------|
| Aplicación correcta de los patrones de diseño                            | 35%   | Sí            | Cada patrón tiene su paquete, su interfaz y al menos una implementación concreta; las pruebas verifican su comportamiento. | Sí     | Añadir patrón Decorator para validadores extras.|
| Eliminación de condicionales rígidos y cumplimiento de OCP               | 20%   | Sí            | State delega transiciones en los estados concretos; `CatalogoEstrategiasEnvio` resuelve modalidades mediante un registro de fábricas. | Sí | Mantener el registro actualizado al añadir modalidades. |
| Coherencia y organización entre arquitectura y código                    | 15%   | Sí            | La estructura de paquetes coincide con el diseño documentado; diagramas de clases y secuencia incluidos en `docs/DIAGRAMAS_UML.md`. | Sí | Mantener diagramas sincronizados con cambios futuros. |
| Integración y funcionamiento del flujo completo                          | 15%   | Sí            | Prueba `ServicioPedidosTest.flujoCompletoExitoso` recorre las transiciones y los observadores en un flujo integrado. | Sí | Añadir más escenarios de error de interfaz. |
| Pruebas unitarias, manejo de excepciones y validación de resultados      | 15%   | Sí            | La última ejecución compartida reportó 57 pruebas; los cambios actuales requieren repetir `mvn clean test`. Excepciones personalizadas y motivos de rechazo registrados. | Por confirmar tras recompilar | Añadir pruebas con Mockito para aislar dependencias. |

### Ponderación final

No se asigna una nota estimada en este documento. La calificación corresponde al
docente y depende de la revisión del código, los diagramas, la demostración en
JavaFX y la ejecución de la suite de pruebas después de los últimos cambios.

---

**Fin del documento.**


## 15. Diagramas UML

Los diagramas UML de clases y secuencia se mantienen en el archivo
[`docs/DIAGRAMAS_UML.md`](docs/DIAGRAMAS_UML.md), en formato Mermaid para que
puedan visualizarse directamente desde GitHub.
