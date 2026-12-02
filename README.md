# UNIAJC Logistics Core

Prototipo académico de Ingeniería de Software II que rediseña el núcleo de
procesamiento de pedidos de una plataforma de comercio electrónico y logística
integrando **cinco patrones de diseño de comportamiento** (Chain of Responsibility,
State, Strategy, Observer y Command), aplicando los **principios SOLID** — en
especial el **principio Abierto/Cerrado (OCP)** — y manteniendo un bajo
acoplamiento y una alta cohesión.

- **Java:** 17 o superior
- **Build:** Maven
- **Pruebas:** JUnit 5
- **Sin Switch/if-else para comportamiento por estado o tipo de envío.**

---

## 1. Requisitos previos

| Herramienta | Versión       |
|-------------|---------------|
| JDK         | 17 o superior |
| Maven       | 3.8+          |

Verificar:

```bash
java --version
mvn --version
```

## 2. Compilar y ejecutar pruebas

```bash
mvn clean test
```

La última ejecución compartida antes de los ajustes finales reportó 57 pruebas,
0 fallos y `BUILD SUCCESS`. Después de aplicar esta versión, vuelve a ejecutar
el comando para confirmar el resultado actualizado.

## 3. Ejecutar la aplicación JavaFX

```bash
mvn javafx:run
```

La aplicación abre una interfaz gráfica con inicio de sesión de demostración,
panel de indicadores, gestión de pedidos, inventario, modalidades de envío y
actividad de auditoría.

## 4. Ejecutar la CLI interactiva (opcional)

```bash
mvn exec:java
```

La CLI permite ejercitar el flujo completo desde un menú de consola: crear y
validar pedidos, cambiar estrategia, pagar, preparar, enviar, entregar,
cancelar, aplicar descuentos, cambiar dirección y deshacer comandos.

## 5. Estructura del proyecto

```
uniajc-logistics-core/
├── pom.xml
├── README.md
├── DOCUMENTACION.md
├── SUBIR_A_GITHUB.md
├── docs/
│   └── DIAGRAMAS_UML.md
├── .gitignore
└── src/
    ├── main/java/co/uniajc/logistics/core/
    │   ├── dominio/      Cliente, Direccion, LineaPedido, Pedido, Producto
    │   ├── validacion/   CadenaValidacion, Validador(Interface), Validadores concretos
    │   ├── estado/       EstadoPedido(Interface), EstadoAbstracto, 6 estados concretos, CatalogoEstados
    │   ├── envio/        EstrategiaEnvio(Interface), CatalogoEstrategiasEnvio,
    │   │                 EnvioEstandar, EnvioExpress, EnvioInternacional, EnvioDron
    │   ├── eventos/      EventoPedido(base) + 5 eventos concretos, PublicadorEventos,
    │   │                 Observador(Interface), ClienteNotificador, BodegaListener, AuditoriaLogger
    │   ├── comandos/     Comando(Interface), AplicarDescuentoCommand, CambiarDireccionCommand,
    │   │                 HistorialComandos
    │   ├── servicio/     ServicioPedidos (orquestador)
    │   ├── repository/   PedidoRepository(Interface), PedidoRepositoryEnMemoria
    │   ├── exception/    LogisticsException, ValidacionException, TransicionEstadoException,
    │   │                 EstadoTerminalException, ComandoException
    │   └── app/          Main (CLI interactiva)
    └── test/java/co/uniajc/logistics/core/
        ├── DatosDePrueba.java
        ├── validacion/CadenaValidacionTest.java
        ├── estado/EstadoPedidoTest.java
        ├── envio/EstrategiaEnvioTest.java
        ├── eventos/ObservadoresTest.java
        ├── comandos/ComandosTest.java
        └── servicio/ServicioPedidosTest.java
```

## 6. Patrones implementados

| Patrón                   | Ubicación principal                       | Propósito                                                                       |
|--------------------------|-------------------------------------------|---------------------------------------------------------------------------------|
| Chain of Responsibility  | `validacion`                              | Cadena configurable de validadores (stock, fraude, cobertura).                  |
| State                    | `estado`                                  | Ciclo de vida del pedido (6 estados) sin switch/if-else.                        |
| Strategy                 | `envio`                                   | Modalidades de envío (4 estrategias) intercambiables dinámicamente.             |
| Observer                 | `eventos`                                 | Notificaciones tipadas (BodegaListener solo reacciona al evento de pago).       |
| Command                  | `comandos`                                | Operaciones administrativas reversibles (descuento, dirección) con historial.   |

## 7. Principios SOLID aplicados

- **S**RP: cada clase tiene una única responsabilidad (validador, estado, estrategia, comando, observador).
- **O**CP: nuevos validadores, estados, estrategias, observadores y comandos se agregan sin tocar los existentes.
- **L**SP: todos los subtipos de `EstadoPedido`, `EstrategiaEnvio`, `Validador`, `Observador`, `Comando` son sustituibles por su tipo base.
- **I**SP: interfaces pequeñas y específicas (`Comando` no mezcla responsabilidades, `Observador<T>` es funcional).
- **D**IP: el `ServicioPedidos` depende de interfaces (`PedidoRepository`, `PublicadorEventos`, `CadenaValidacion`), no de implementaciones concretas.

## 8. Documentación completa

La documentación académica detallada (arquitectura, diagramas de paquetes,
explicación de cada patrón, plan de commits Git, rúbrica de autoevaluación y
ejemplo de ejecución) está en [DOCUMENTACION.md](DOCUMENTACION.md).

## 9. Licencia

Proyecto académico para la asignatura Ingeniería de Software II — UNIAJC.
Uso libre con fines educativos.

## Interfaz gráfica modernizada (JavaFX)

Requiere JDK 17 o superior y Maven. La interfaz presenta dashboard, indicadores,
pedidos, catálogo, modalidades y actividad de auditoría. Los pedidos de esta
versión se almacenan en memoria y se reinician al cerrar la aplicación.


## Acceso a la interfaz gráfica

La aplicación JavaFX solicita inicio de sesión antes de mostrar el panel. Para esta versión académica de demostración usa:

- **Usuario:** `admin`
- **Contraseña:** `Admin123*`

> Estas credenciales están codificadas para demostración local. Para producción se debe implementar autenticación segura con contraseñas cifradas y usuarios persistidos en base de datos.

## Descuentos en pedidos

En Dashboard o Pedidos, selecciona una fila y pulsa **Descuento**. Ingresa un porcentaje entre 0 y 100. El valor descontado y el total actualizado se muestran en una confirmación y en la columna **DESCUENTO** de la tabla. Solo se permiten cambios mientras el pedido no haya sido enviado, entregado o cancelado.

## Inventario

El stock se descuenta al pasar el pedido a **Entregado**. Abre Inventario para consultar las existencias actualizadas; se muestra también si el producto está disponible, tiene stock bajo o está agotado.

## Validación antes de registrar

El método `crearPedido` construye el pedido, pero no lo incorpora todavía al
repositorio. `procesarPedido` ejecuta la cadena de validación y únicamente
registra el pedido cuando todos los validadores lo aceptan. Si se rechaza, se
conserva el motivo exacto y el pedido no aparece en la lista de pedidos.

La selección de modalidad se resuelve mediante `CatalogoEstrategiasEnvio`, un
registro de fábricas (`Supplier`) que evita `switch`/`if-else` para decidir qué
estrategia de envío instanciar. El patrón State también controla el cambio de
modalidad: solo `PendienteEstado` permite cambiarla.

Los diagramas UML de clases y secuencia están en
[`docs/DIAGRAMAS_UML.md`](docs/DIAGRAMAS_UML.md).
