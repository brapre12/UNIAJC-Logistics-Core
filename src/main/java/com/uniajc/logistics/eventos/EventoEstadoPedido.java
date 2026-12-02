package com.uniajc.logistics.eventos;
import java.time.LocalDateTime;
public record EventoEstadoPedido(long pedidoId, String estadoAnterior, String estadoNuevo, LocalDateTime fecha) {}
