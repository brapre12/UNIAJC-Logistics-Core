# Diagramas UML — UNIAJC Logistics Core

Estos diagramas representan la estructura implementada y el flujo principal de aceptación y procesamiento de pedidos.

## 1. Diagrama de clases

```mermaid
classDiagram
    direction LR
    class Pedido {
      -String id
      -EstadoPedido estado
      -EstrategiaEnvio estrategiaEnvio
      +pagar()
      +preparar()
      +enviar()
      +entregar()
      +cancelar()
      +setEstrategiaEnvio(EstrategiaEnvio)
    }
    class EstadoPedido {
      <<interface>>
      +getNombre() String
      +pagar(Pedido)
      +preparar(Pedido)
      +enviar(Pedido)
      +entregar(Pedido)
      +cancelar(Pedido)
      +cambiarEstrategiaEnvio(Pedido, EstrategiaEnvio)
      +permiteComandosAdministrativos() boolean
      +validarComandoAdministrativo(Pedido)
    }
    class EstadoAbstracto
    class PendienteEstado
    class PagadoEstado
    class EnPreparacionEstado
    class EnviadoEstado
    class EntregadoEstado
    class CanceladoEstado
    EstadoPedido <|.. EstadoAbstracto
    EstadoAbstracto <|-- PendienteEstado
    EstadoAbstracto <|-- PagadoEstado
    EstadoAbstracto <|-- EnPreparacionEstado
    EstadoAbstracto <|-- EnviadoEstado
    EstadoAbstracto <|-- EntregadoEstado
    EstadoAbstracto <|-- CanceladoEstado
    Pedido --> EstadoPedido : delega transiciones

    class EstrategiaEnvio {
      <<interface>>
      +calcularCosto(Pedido) BigDecimal
      +getNombre() String
    }
    class EnvioEstandar
    class EnvioExpress
    class EnvioInternacional
    class EnvioDron
    class CatalogoEstrategiasEnvio {
      +modalidades() List~String~
      +crear(String) EstrategiaEnvio
    }
    EstrategiaEnvio <|.. EnvioEstandar
    EstrategiaEnvio <|.. EnvioExpress
    EstrategiaEnvio <|.. EnvioInternacional
    EstrategiaEnvio <|.. EnvioDron
    Pedido --> EstrategiaEnvio : calcula costo
    CatalogoEstrategiasEnvio ..> EstrategiaEnvio : crea

    class Validador {
      <<interface>>
      +validar(Pedido, ResultadoValidacion) ResultadoValidacion
    }
    class ValidadorAbstracto
    class ValidadorDeStock
    class ValidadorDeFraude
    class ValidadorDeCobertura
    Validador <|.. ValidadorAbstracto
    ValidadorAbstracto <|-- ValidadorDeStock
    ValidadorAbstracto <|-- ValidadorDeFraude
    ValidadorAbstracto <|-- ValidadorDeCobertura
    class CadenaValidacion {
      +agregar(Validador) CadenaValidacion
      +quitar(Class) boolean
      +reordenar(Validador...) CadenaValidacion
      +validar(Pedido) ResultadoValidacion
    }
    CadenaValidacion o--> Validador : encadena

    class ServicioPedidos {
      +crearPedido(...) Pedido
      +procesarPedido(Pedido) ResultadoValidacion
      +cambiarEstrategiaEnvio(Pedido, EstrategiaEnvio)
      +pagarPedido(Pedido)
      +prepararPedido(Pedido)
      +enviarPedido(Pedido)
      +entregarPedido(Pedido)
      +cancelarPedido(Pedido)
    }
    ServicioPedidos --> CadenaValidacion
    ServicioPedidos --> PedidoRepository
    ServicioPedidos --> PublicadorEventos
    ServicioPedidos --> HistorialComandos

    class PedidoRepository {
      <<interface>>
      +guardar(Pedido) Pedido
      +buscarPorId(String) Optional~Pedido~
      +buscarTodos() List~Pedido~
    }
    class PedidoRepositoryEnMemoria
    PedidoRepository <|.. PedidoRepositoryEnMemoria

    class PublicadorEventos {
      +suscribir(Class, Observador)
      +publicar(EventoPedido)
    }
    class Observador {
      <<interface>>
      +actualizar(EventoPedido)
    }
    class ClienteNotificador
    class BodegaListener
    class AuditoriaLogger
    class InventarioListener
    Observador <|.. ClienteNotificador
    Observador <|.. BodegaListener
    Observador <|.. AuditoriaLogger
    Observador <|.. InventarioListener
    PublicadorEventos --> Observador : notifica

    class Comando {
      <<interface>>
      +ejecutar()
      +deshacer()
    }
    class AplicarDescuentoCommand
    class CambiarDireccionCommand
    class HistorialComandos
    Comando <|.. AplicarDescuentoCommand
    Comando <|.. CambiarDireccionCommand
    HistorialComandos o--> Comando : historial reversible
```

## 2. Diagrama de secuencia — creación, validación y ciclo de vida

```mermaid
sequenceDiagram
    actor Operador
    participant UI as JavaFX / CLI
    participant Servicio as ServicioPedidos
    participant Pedido
    participant Cadena as CadenaValidacion
    participant Stock as ValidadorDeStock
    participant Fraude as ValidadorDeFraude
    participant Cobertura as ValidadorDeCobertura
    participant Repo as PedidoRepository
    participant Estado as EstadoPedido
    participant Eventos as PublicadorEventos
    participant Cliente as ClienteNotificador
    participant Bodega as BodegaListener
    participant Auditoria as AuditoriaLogger

    Operador->>UI: Ingresa datos y modalidad
    UI->>Servicio: crearPedido(datos)
    Servicio->>Pedido: new Pedido(...)
    Pedido-->>Servicio: pedido Pendiente (no persistido)
    Servicio-->>UI: pedido
    UI->>Servicio: procesarPedido(pedido)
    Servicio->>Cadena: validar(pedido)
    Cadena->>Stock: validar(pedido)
    Stock->>Fraude: continuar si stock válido
    Fraude->>Cobertura: continuar si riesgo aceptable
    Cobertura-->>Cadena: resultado final
    alt Validación aprobada
        Cadena-->>Servicio: ResultadoValidacion OK
        Servicio->>Repo: guardar(pedido)
        Servicio-->>UI: pedido aceptado y registrado
        Operador->>UI: Pagar pedido
        UI->>Servicio: pagarPedido(pedido)
        Servicio->>Pedido: pagar()
        Pedido->>Estado: pagar()
        Estado-->>Pedido: estado Pagado
        Servicio->>Eventos: publicar(EventoPedidoPagado)
        Eventos-->>Cliente: notificar nuevo estado
        Eventos-->>Bodega: generar orden de alistamiento
        Eventos-->>Auditoria: registrar transición
        Servicio->>Repo: guardar(pedido)
        Operador->>UI: Preparar / Enviar / Entregar
        UI->>Servicio: ejecutar transición solicitada
        Servicio->>Pedido: delegar transición al estado actual
        Pedido-->>Servicio: nuevo estado o excepción controlada
        Servicio->>Eventos: publicar evento de transición exitosa
        Eventos-->>Cliente: notificación
        Eventos-->>Auditoria: historial anterior/nuevo
        Servicio->>Repo: guardar(pedido)
    else Validación rechazada
        Cadena-->>Servicio: resultado con validador y motivo
        Servicio-->>UI: pedido rechazado; no se registra
    end
```

## 3. Correspondencia con los patrones

| Patrón | Elementos principales |
|---|---|
| Chain of Responsibility | `CadenaValidacion`, `ValidadorDeStock`, `ValidadorDeFraude`, `ValidadorDeCobertura` |
| State | `EstadoPedido`, seis estados concretos y `Pedido` |
| Strategy | `EstrategiaEnvio`, estrategias concretas y `CatalogoEstrategiasEnvio` |
| Observer | `PublicadorEventos`, `Observador` y suscriptores |
| Command | `Comando`, comandos concretos y `HistorialComandos` |
