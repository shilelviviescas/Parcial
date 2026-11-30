package com.pos_magistral.app.controladores;
import com.pos_magistral.app.entidades.insumo;
import com.pos_magistral.app.entidades.pago;
import com.pos_magistral.app.entidades.pedido;
import com.pos_magistral.app.repositorio.insumo_repositorio;
import com.pos_magistral.app.repositorio.pago_repositorio;
import com.pos_magistral.app.repositorio.pedido_repositorio;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
@Controller
public class reporte_web {
    private final pago_repositorio pagoRepositorio;
    private final pedido_repositorio pedidoRepositorio;
    private final insumo_repositorio insumoRepositorio;
    public reporte_web(pago_repositorio pagoRepositorio,
                       pedido_repositorio pedidoRepositorio,
                       insumo_repositorio insumoRepositorio) {
        this.pagoRepositorio = pagoRepositorio;
        this.pedidoRepositorio = pedidoRepositorio;
        this.insumoRepositorio = insumoRepositorio;
    }
    // ===================== ADMIN =====================
    @GetMapping({"/admin/reportes", "/gerente/reportes"})
    public String reportes(@RequestParam(name = "dias", defaultValue = "7") int dias, Model model,
                           jakarta.servlet.http.HttpServletRequest request) {
        final boolean esGerente = request.getRequestURI().contains("/gerente/");
        model.addAttribute("base", esGerente ? "/gerente/reportes" : "/admin/reportes");
        model.addAttribute("rolNav", esGerente ? "GERENTE" : "ADMIN");
        final int rango = (dias == 30) ? 30 : 7;
        LocalDate hoy = LocalDate.now();
        LocalDateTime desde = hoy.minusDays(rango - 1L).atStartOfDay();
        LocalDateTime hasta = hoy.plusDays(1).atStartOfDay();
        List<pago> pagos = pagoRepositorio.findByFechaBetweenOrderByFechaAsc(desde, hasta);
        List<pedido> pedidos = pedidoRepositorio.findByFechaBetween(desde, hasta);
        // ---------- Ventas ----------
        Map<LocalDate, Double> porDia = new LinkedHashMap<>();
        for (int i = 0; i < rango; i++) {
            porDia.put(hoy.minusDays(rango - 1L - i), 0.0);
        }
        Map<String, Double> porMetodo = new LinkedHashMap<>();
        porMetodo.put(pago.EFECTIVO, 0.0);
        porMetodo.put(pago.TARJETA, 0.0);
        porMetodo.put(pago.TRANSFERENCIA, 0.0);
        Map<String, Integer> unidades = new HashMap<>();
        double ventasTotal = 0;
        double propinas = 0;
        for (pago p : pagos) {
            double t = p.getTotal() == null ? 0 : p.getTotal();
            ventasTotal += t;
            propinas += p.getPropina() == null ? 0 : p.getPropina();
            porDia.merge(p.getFecha().toLocalDate(), t, Double::sum);
            porMetodo.merge(p.getMetodo() == null ? "OTRO" : p.getMetodo(), t, Double::sum);
            for (pago.Linea linea : p.getLineas()) {
                unidades.merge(linea.getNombre(), linea.getCantidad(), Integer::sum);
            }
        }
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM");
        Map<String, Double> diasConEtiqueta = new LinkedHashMap<>();
        for (Map.Entry<LocalDate, Double> e : porDia.entrySet()) {
            diasConEtiqueta.put(e.getKey().format(formato), e.getValue());
        }
        // Los 5 productos más vendidos
        List<Map.Entry<String, Integer>> orden = new ArrayList<>(unidades.entrySet());
        orden.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));
        Map<String, Double> top = new LinkedHashMap<>();
        for (int i = 0; i < Math.min(5, orden.size()); i++) {
            top.put(orden.get(i).getKey(), orden.get(i).getValue().doubleValue());
        }
        // ---------- Pedidos ----------
        int tomados = 0;
        int pagados = 0;
        int cancelados = 0;
        int domicilios = 0;
        int entregados = 0;
        long sumaMinutos = 0;
        int conTiempo = 0;
        for (pedido p : pedidos) {
            if (pedido.CANCELADO.equals(p.getEstado())) {
                cancelados++;
            } else if (pedido.TOMADO.equals(p.getEstado())) {
                tomados++;
            } else {
                pagados++;
            }
            if (p.isDomicilio()) {
                domicilios++;
                if (pedido.ENTREGA_ENTREGADO.equals(p.getEstadoEntrega())) {
                    entregados++;
                }
            }
            // Tiempo de preparación: de "en preparación" a "listo"
            LocalDateTime inicio = null;
            LocalDateTime fin = null;
            for (pedido.Cambio c : p.getHistorial()) {
                if (inicio == null && pedido.COCINA_PREPARANDO.equals(c.getEstado())) {
                    inicio = c.getFecha();
                }
                if (fin == null && pedido.COCINA_LISTO.equals(c.getEstado())) {
                    fin = c.getFecha();
                }
            }
            if (inicio != null && fin != null && !fin.isBefore(inicio)) {
                sumaMinutos += Duration.between(inicio, fin).toMinutes();
                conTiempo++;
            }
        }
        // ---------- Inventario ----------
        List<insumo> alertas = new ArrayList<>();
        for (insumo i : insumoRepositorio.findAllByOrderByNombreAsc()) {
            if (i.isAgotado() || i.isStockBajo()) {
                alertas.add(i);
            }
        }
        model.addAttribute("titulo", "Reportes | MAGISTRAL");
        model.addAttribute("dias", rango);
        model.addAttribute("ventasTotal", ventasTotal);
        model.addAttribute("numPagos", pagos.size());
        model.addAttribute("ticket", pagos.isEmpty() ? 0.0 : ventasTotal / pagos.size());
        model.addAttribute("propinas", propinas);
        model.addAttribute("filasDia", aFilas(diasConEtiqueta));
        model.addAttribute("filasMetodo", aFilas(porMetodo));
        model.addAttribute("filasProductos", aFilas(top));
        model.addAttribute("tomados", tomados);
        model.addAttribute("pagados", pagados);
        model.addAttribute("cancelados", cancelados);
        model.addAttribute("domicilios", domicilios);
        model.addAttribute("entregados", entregados);
        model.addAttribute("minutosPreparacion", conTiempo == 0 ? null : (double) sumaMinutos / conTiempo);
        model.addAttribute("alertas", alertas);
        return "admin/reportes";
    }
    // ===================== AUXILIARES =====================
    // Convierte datos en filas con su porcentaje respecto al mayor (para dibujar las barras)
    private static List<Fila> aFilas(Map<String, Double> datos) {
        double maximo = 0;
        for (double v : datos.values()) {
            maximo = Math.max(maximo, v);
        }
        List<Fila> filas = new ArrayList<>();
        for (Map.Entry<String, Double> e : datos.entrySet()) {
            int porcentaje = maximo > 0 ? (int) Math.round(e.getValue() * 100 / maximo) : 0;
            filas.add(new Fila(e.getKey(), e.getValue(), porcentaje));
        }
        return filas;
    }
    // Una fila de un reporte: etiqueta, valor y porcentaje de la barra
    public static class Fila {
        private final String etiqueta;
        private final double valor;
        private final int porcentaje;
        public Fila(String etiqueta, double valor, int porcentaje) {
            this.etiqueta = etiqueta;
            this.valor = valor;
            this.porcentaje = porcentaje;
        }
        public String getEtiqueta() { return etiqueta; }
        public double getValor() { return valor; }
        public int getPorcentaje() { return porcentaje; }
    }
}