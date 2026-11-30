package com.pos_magistral.app.entidades;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
@Document(collection = "insumos")
public class insumo {
    public static final String ENTRADA = "ENTRADA";
    public static final String SALIDA = "SALIDA";
    public static final String AJUSTE = "AJUSTE";
    // Se guardan solo los últimos movimientos para que el documento no crezca sin fin
    private static final int MAXIMO_MOVIMIENTOS = 100;
    @Id
    private String id;
    private String nombre;
    private String unidad = "unidades";
    private double stock = 0;
    private double stockMinimo = 0;
    private LocalDateTime ultimaActualizacion = LocalDateTime.now();
    private List<Movimiento> movimientos = new ArrayList<>();
    public insumo() {
    }
    public insumo(String nombre, String unidad, double stock, double stockMinimo) {
        this.nombre = nombre;
        this.unidad = unidad;
        this.stock = stock;
        this.stockMinimo = stockMinimo;
    }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getUnidad() { return unidad; }
    public void setUnidad(String unidad) { this.unidad = unidad; }
    public double getStock() { return stock; }
    public void setStock(double stock) { this.stock = stock; }
    public double getStockMinimo() { return stockMinimo; }
    public void setStockMinimo(double stockMinimo) { this.stockMinimo = stockMinimo; }
    public LocalDateTime getUltimaActualizacion() { return ultimaActualizacion; }
    public void setUltimaActualizacion(LocalDateTime ultimaActualizacion) { this.ultimaActualizacion = ultimaActualizacion; }
    public List<Movimiento> getMovimientos() { return movimientos; }
    public void setMovimientos(List<Movimiento> movimientos) { this.movimientos = movimientos; }
    public boolean isAgotado() {
        return stock <= 0;
    }
    public boolean isStockBajo() {
        return stock > 0 && stock <= stockMinimo;
    }
    // Aplica un movimiento. Devuelve null si salió bien o el mensaje de error si no se pudo.
    //   ENTRADA: suma al stock | SALIDA: resta (sin pasar de lo que hay) | AJUSTE: fija el conteo físico
    public String aplicar(String tipo, double cantidad, String motivo, String por) {
        if (!ENTRADA.equals(tipo) && !SALIDA.equals(tipo) && !AJUSTE.equals(tipo)) {
            return "Tipo de movimiento no válido.";
        }
        if (Double.isNaN(cantidad) || Double.isInfinite(cantidad) || cantidad < 0) {
            return "La cantidad no es válida.";
        }
        if (!AJUSTE.equals(tipo) && cantidad == 0) {
            return "La cantidad debe ser mayor a 0.";
        }
        if (ENTRADA.equals(tipo)) {
            stock += cantidad;
        } else if (SALIDA.equals(tipo)) {
            if (cantidad > stock) {
                return "No hay suficiente " + nombre + ": quedan " + texto(stock) + " " + unidad + ".";
            }
            stock -= cantidad;
        } else {
            stock = cantidad;
        }
        // Redondeo para evitar cosas como 0.30000000000000004
        stock = Math.round(stock * 1000.0) / 1000.0;
        movimientos.add(new Movimiento(tipo, cantidad, motivo, por, stock));
        while (movimientos.size() > MAXIMO_MOVIMIENTOS) {
            movimientos.remove(0);
        }
        ultimaActualizacion = LocalDateTime.now();
        return null;
    }
    private static String texto(double valor) {
        return valor == Math.floor(valor) ? String.valueOf((long) valor) : String.valueOf(valor);
    }
    // Un movimiento del inventario: qué pasó, cuánto, por qué, quién y cuándo
    public static class Movimiento {
        private String tipo;
        private double cantidad;
        private String motivo;
        private String por;
        private double stockResultante;
        private LocalDateTime fecha = LocalDateTime.now();
        public Movimiento() {
        }
        public Movimiento(String tipo, double cantidad, String motivo, String por, double stockResultante) {
            this.tipo = tipo;
            this.cantidad = cantidad;
            this.motivo = motivo;
            this.por = por;
            this.stockResultante = stockResultante;
            this.fecha = LocalDateTime.now();
        }
        public String getTipo() { return tipo; }
        public void setTipo(String tipo) { this.tipo = tipo; }
        public double getCantidad() { return cantidad; }
        public void setCantidad(double cantidad) { this.cantidad = cantidad; }
        public String getMotivo() { return motivo; }
        public void setMotivo(String motivo) { this.motivo = motivo; }
        public String getPor() { return por; }
        public void setPor(String por) { this.por = por; }
        public double getStockResultante() { return stockResultante; }
        public void setStockResultante(double stockResultante) { this.stockResultante = stockResultante; }
        public LocalDateTime getFecha() { return fecha; }
        public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
    }
}