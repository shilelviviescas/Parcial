package com.pos_magistral.app.repositorio;
import com.pos_magistral.app.entidades.pedido;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
public interface pedido_repositorio extends MongoRepository<pedido, String> {
    List<pedido> findAllByOrderByFechaDesc();
    List<pedido> findByMesaId(String mesaId);
    // Pedidos de un estado, los más antiguos primero (el cajero ve los TOMADOS en orden de llegada)
    List<pedido> findByEstadoOrderByFechaAsc(String estado);
    // Los pedidos de un cliente (a domicilio), el más reciente primero: es "Mis pedidos"
    List<pedido> findByClienteIdOrderByFechaDesc(String clienteId);
    // El último pedido creado, para darle al siguiente su número de orden consecutivo
    Optional<pedido> findTopByOrderByNumeroOrdenDesc();
    // Pedidos en ciertos estados de cocina, los más antiguos primero
    List<pedido> findByEstadoCocinaInOrderByFechaAsc(List<String> estados);
    // Pedidos por tipo (MESA o DOMICILIO), el más reciente primero
    List<pedido> findByTipoOrderByFechaDesc(String tipo);
    // Pedidos asignados a un domiciliario
    List<pedido> findByDomiciliarioIdOrderByFechaAsc(String domiciliarioId);
    // Pedidos de un rango de fechas (reportes)
    List<pedido> findByFechaBetween(LocalDateTime desde, LocalDateTime hasta);
}