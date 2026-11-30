package com.pos_magistral.app.entidades;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
@Document(collection = "pedidos")
public class pedido {
    public static final String TOMADO = "TOMADO";
    public static final String PAGADO = "PAGADO";
    public static final String CANCELADO = "CANCELADO";
    public static final String FINALIZADO = "FINALIZADO"; // solo por pedidos viejos
    // Tipo de pedido: en una mesa del restaurante o a domicilio por la página
    public static final String TIPO_MESA = "MESA";
    public static final String TIPO_DOMICILIO = "DOMICILIO";
    // Estado de la cocina (va aparte del estado de cobro)
    public static final String COCINA_PENDIENTE = "PENDIENTE";
    public static final String COCINA_PREPARANDO = "EN_PREPARACION";
    public static final String COCINA_LISTO = "LISTO";
    public static final String COCINA_SERVIDO = "SERVIDO";
    // Estado de la entrega (solo pedidos a domicilio)
    public static final String ENTREGA_SIN_ASIGNAR = "SIN_ASIGNAR";
    public static final String ENTREGA_ASIGNADO = "ASIGNADO";
    public static final String ENTREGA_EN_CAMINO = "EN_CAMINO";
    public static final String ENTREGA_ENTREGADO = "ENTREGADO";
    @Id
    private String id;
    private int numeroOrden;
    private String tipo = TIPO_MESA;
    // Pedidos de mesa (en domicilio quedan vacíos: mesaId null y numeroMesa 0)
    private String mesaId;
    private int numeroMesa;
    private String nombreCliente;
    // Pedidos a domicilio
    private String clienteId;
    private String nombreRecibe;
    private String telefono;
    private String direccion;
    private String metodoPagoElegido; // EFECTIVO, TARJETA o TRANSFERENCIA (lo escoge el cliente al pedir)
    private List<Item> items = new ArrayList<>();
    private Double total = 0.0;
    private String estado = TOMADO;
    private LocalDateTime fecha = LocalDateTime.now();
    // Cocina y entrega
    private String estadoCocina = COCINA_PENDIENTE;
    private String estadoEntrega;          // vacío en pedidos de mesa
    private String domiciliarioId;
    private String domiciliarioNombre;
    private List<Cambio> historial = new ArrayList<>();
    private boolean prioritario = false;
    public boolean isPrioritario() { return prioritario; }
    public void setPrioritario(boolean prioritario) { this.prioritario = prioritario; }
    public pedido() {
    }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public int getNumeroOrden() { return numeroOrden; }
    public void setNumeroOrden(int numeroOrden) { this.numeroOrden = numeroOrden; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getMesaId() { return mesaId; }
    public void setMesaId(String mesaId) { this.mesaId = mesaId; }
    public int getNumeroMesa() { return numeroMesa; }
    public void setNumeroMesa(int numeroMesa) { this.numeroMesa = numeroMesa; }
    public String getNombreCliente() { return nombreCliente; }
    public void setNombreCliente(String nombreCliente) { this.nombreCliente = nombreCliente; }
    public String getClienteId() { return clienteId; }
    public void setClienteId(String clienteId) { this.clienteId = clienteId; }
    public String getNombreRecibe() { return nombreRecibe; }
    public void setNombreRecibe(String nombreRecibe) { this.nombreRecibe = nombreRecibe; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public String getMetodoPagoElegido() { return metodoPagoElegido; }
    public void setMetodoPagoElegido(String metodoPagoElegido) { this.metodoPagoElegido = metodoPagoElegido; }
    public List<Item> getItems() { return items; }
    public void setItems(List<Item> items) { this.items = items; }
    public Double getTotal() { return total; }
    public void setTotal(Double total) { this.total = total; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
    public String getEstadoCocina() { return estadoCocina; }
    public void setEstadoCocina(String estadoCocina) { this.estadoCocina = estadoCocina; }
    public String getEstadoEntrega() { return estadoEntrega; }
    public void setEstadoEntrega(String estadoEntrega) { this.estadoEntrega = estadoEntrega; }
    public String getDomiciliarioId() { return domiciliarioId; }
    public void setDomiciliarioId(String domiciliarioId) { this.domiciliarioId = domiciliarioId; }
    public String getDomiciliarioNombre() { return domiciliarioNombre; }
    public void setDomiciliarioNombre(String domiciliarioNombre) { this.domiciliarioNombre = domiciliarioNombre; }
    public List<Cambio> getHistorial() { return historial; }
    public void setHistorial(List<Cambio> historial) { this.historial = historial; }
    // ¿Es un pedido a domicilio? (los pedidos viejos no tienen tipo y cuentan como de mesa)
    public boolean isDomicilio() {
        return TIPO_DOMICILIO.equals(tipo);
    }
    // Lo que todavía falta por cobrar (se calcula, no se guarda en la base)
    public double getTotalPendiente() {
        double pendiente = 0;
        for (Item linea : items) {
            pendiente += linea.getSubtotalPendiente();
        }
        return pendiente;
    }
    // Guarda quién cambió el estado y cuándo (trazabilidad)
    public void registrarCambio(String estado, String por) {
        historial.add(new Cambio(estado, por));
    }
    // Estado de entrega de un domicilio (los viejos sin estado cuentan como sin asignar)
    public String getEstadoEntregaActual() {
        if (!isDomicilio()) {
            return null;
        }
        return estadoEntrega == null ? ENTREGA_SIN_ASIGNAR : estadoEntrega;
    }
    public String getEstadoEntregaTexto() {
        String e = getEstadoEntregaActual();
        if (e == null) return "—";
        if (ENTREGA_ASIGNADO.equals(e)) return "Asignado";
        if (ENTREGA_EN_CAMINO.equals(e)) return "En camino";
        if (ENTREGA_ENTREGADO.equals(e)) return "Entregado";
        return "Sin asignar";
    }
    public String getEstadoCocinaTexto() {
        if (COCINA_PREPARANDO.equals(estadoCocina)) return "En preparación";
        if (COCINA_LISTO.equals(estadoCocina)) return "Listo";
        if (COCINA_SERVIDO.equals(estadoCocina)) return "Servido";
        return "Pendiente";
    }
    // ¿Algo de este pedido lo prepara la cocina? (si solo hay bebidas, no)
    public boolean isRequiereCocina() {
        for (Item linea : items) {
            if (linea.isParaCocina()) {
                return true;
            }
        }
        return false;
    }
    // Texto que ve el cliente en "Mis pedidos"
    public String getEstadoParaCliente() {
        if (CANCELADO.equals(estado)) return "Cancelado";
        if (isDomicilio()) {
            String e = getEstadoEntregaActual();
            if (ENTREGA_ENTREGADO.equals(e)) return "Entregado";
            if (ENTREGA_EN_CAMINO.equals(e)) return "En camino";
            if (ENTREGA_ASIGNADO.equals(e)) return "Domiciliario asignado";
        }
        if (COCINA_PREPARANDO.equals(estadoCocina)) return "En preparación";
        if (COCINA_LISTO.equals(estadoCocina)) return isDomicilio() ? "Listo para despachar" : "Listo";
        return "Recibido";
    }
    // Línea del pedido (va guardada dentro del documento del pedido)
    public static class Item {
        private String comidaId;
        private String nombre;
        private Double precioUnitario;
        private int cantidad;
        private int cantidadPagada = 0;
        private Double subtotal;
        private String categoria;
        public Item() {
        }
        public Item(String comidaId, String nombre, Double precioUnitario, int cantidad) {
            this.comidaId = comidaId;
            this.nombre = nombre;
            this.precioUnitario = precioUnitario;
            this.cantidad = cantidad;
            this.cantidadPagada = 0;
            this.subtotal = precioUnitario * cantidad;
        }
        public String getComidaId() { return comidaId; }
        public void setComidaId(String comidaId) { this.comidaId = comidaId; }
        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }
        public Double getPrecioUnitario() { return precioUnitario; }
        public void setPrecioUnitario(Double precioUnitario) { this.precioUnitario = precioUnitario; }
        public int getCantidad() { return cantidad; }
        public void setCantidad(int cantidad) { this.cantidad = cantidad; }
        public int getCantidadPagada() { return cantidadPagada; }
        public void setCantidadPagada(int cantidadPagada) { this.cantidadPagada = cantidadPagada; }
        public Double getSubtotal() { return subtotal; }
        public void setSubtotal(Double subtotal) { this.subtotal = subtotal; }
        public String getCategoria() { return categoria; }
        public void setCategoria(String categoria) { this.categoria = categoria; }
        // ¿Esta línea la prepara la cocina? (las bebidas no; las líneas viejas sin categoría sí)
        public boolean isParaCocina() {
            return categoria == null
                    || comida.CAT_HAMBURGUESA.equals(categoria)
                    || comida.CAT_SALCHIPAPA.equals(categoria);
        }
        // Unidades de esta línea que todavía no se han pagado
        public int getCantidadPendiente() {
            return cantidad - cantidadPagada;
        }
        // Lo que falta por cobrar de esta línea
        public double getSubtotalPendiente() {
            return precioUnitario * getCantidadPendiente();
        }
    }
    // Un cambio de estado: cuál, quién y cuándo
    public static class Cambio {
        private String estado;
        private String por;
        private LocalDateTime fecha = LocalDateTime.now();
        public Cambio() {
        }
        public Cambio(String estado, String por) {
            this.estado = estado;
            this.por = por;
            this.fecha = LocalDateTime.now();
        }
        public String getEstado() { return estado; }
        public void setEstado(String estado) { this.estado = estado; }
        public String getPor() { return por; }
        public void setPor(String por) { this.por = por; }
        public LocalDateTime getFecha() { return fecha; }
        public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
    }
}