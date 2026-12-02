package com.uniajc.logistics.repository;
import com.uniajc.logistics.dominio.Pedido;
import java.util.List;
public interface PedidoRepository { void guardar(Pedido pedido); List<String> listarResumenes(); }
