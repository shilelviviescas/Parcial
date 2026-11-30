package com.pos_magistral.app.controladores;
import com.pos_magistral.app.entidades.comida;
import com.pos_magistral.app.entidades.insumo;
import com.pos_magistral.app.repositorio.comida_repositorio;
import com.pos_magistral.app.repositorio.insumo_repositorio;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
@Controller
public class bodega_web {
    private final insumo_repositorio insumoRepositorio;
    private final comida_repositorio comidaRepositorio;
    public bodega_web(insumo_repositorio insumoRepositorio, comida_repositorio comidaRepositorio) {
        this.insumoRepositorio = insumoRepositorio;
        this.comidaRepositorio = comidaRepositorio;
    }
    // ===================== INVENTARIO =====================
    @GetMapping("/bodega/inventario")
    public String inventario(@RequestParam(value = "ver", required = false) String verId, Model model) {
        List<insumo> insumos = insumoRepositorio.findAllByOrderByNombreAsc();
        long agotados = 0;
        long bajos = 0;
        for (insumo i : insumos) {
            if (i.isAgotado()) {
                agotados++;
            } else if (i.isStockBajo()) {
                bajos++;
            }
        }
        model.addAttribute("titulo", "Inventario | MAGISTRAL");
        model.addAttribute("insumos", insumos);
        model.addAttribute("agotados", agotados);
        model.addAttribute("bajos", bajos);
        // Historial de un insumo (el más reciente primero)
        if (verId != null) {
            insumoRepositorio.findById(verId).ifPresent(i -> {
                List<insumo.Movimiento> historial = new ArrayList<>(i.getMovimientos());
                Collections.reverse(historial);
                model.addAttribute("ver", i);
                model.addAttribute("movimientos", historial);
            });
        }
        return "bodega/inventario";
    }
    @PostMapping("/bodega/insumos/crear")
    public String crear(@RequestParam("nombre") String nombre,
                        @RequestParam(name = "unidad", defaultValue = "unidades") String unidad,
                        @RequestParam(name = "stock", defaultValue = "0") double stock,
                        @RequestParam(name = "stockMinimo", defaultValue = "0") double stockMinimo,
                        HttpSession sesion,
                        RedirectAttributes ra) {
        String nombreLimpio = nombre == null ? "" : nombre.trim();
        String unidadLimpia = (unidad == null || unidad.isBlank()) ? "unidades" : unidad.trim();
        if (nombreLimpio.isEmpty()) {
            ra.addFlashAttribute("error", "Escribe el nombre del insumo.");
            return "redirect:/bodega/inventario";
        }
        if (stock < 0 || stockMinimo < 0) {
            ra.addFlashAttribute("error", "El stock no puede ser negativo.");
            return "redirect:/bodega/inventario";
        }
        if (insumoRepositorio.existsByNombreIgnoreCase(nombreLimpio)) {
            ra.addFlashAttribute("error", "Ya existe un insumo con ese nombre.");
            return "redirect:/bodega/inventario";
        }
        insumo nuevo = new insumo(nombreLimpio, unidadLimpia, 0, stockMinimo);
        if (stock > 0) {
            nuevo.aplicar(insumo.ENTRADA, stock, "Existencia inicial", (String) sesion.getAttribute("usuarioNombre"));
        }
        insumoRepositorio.save(nuevo);
        ra.addFlashAttribute("mensaje", "Insumo \"" + nombreLimpio + "\" registrado.");
        return "redirect:/bodega/inventario";
    }
    @PostMapping("/bodega/insumos/{id}/movimiento")
    public String movimiento(@PathVariable("id") String id,
                             @RequestParam("tipo") String tipo,
                             @RequestParam(name = "cantidad", defaultValue = "0") double cantidad,
                             @RequestParam(name = "motivo", defaultValue = "") String motivo,
                             HttpSession sesion,
                             RedirectAttributes ra) {
        Optional<insumo> oi = insumoRepositorio.findById(id);
        if (oi.isEmpty()) {
            ra.addFlashAttribute("error", "El insumo no existe.");
            return "redirect:/bodega/inventario";
        }
        insumo unInsumo = oi.get();
        String motivoLimpio = motivo == null ? "" : motivo.trim();
        String error = unInsumo.aplicar(tipo, cantidad, motivoLimpio, (String) sesion.getAttribute("usuarioNombre"));
        if (error != null) {
            ra.addFlashAttribute("error", error);
            return "redirect:/bodega/inventario";
        }
        insumoRepositorio.save(unInsumo);
        ra.addFlashAttribute("mensaje", "Movimiento registrado en " + unInsumo.getNombre() + ".");
        return "redirect:/bodega/inventario";
    }
    // ===================== DISPONIBILIDAD DE PRODUCTOS =====================
    @GetMapping("/bodega/productos")
    public String productos(Model model) {
        List<comida> comidas = new ArrayList<>(comidaRepositorio.findAll());
        comidas.sort(Comparator
                .comparing((comida c) -> c.getCategoria() == null ? "" : c.getCategoria())
                .thenComparing((comida c) -> c.getNombre() == null ? "" : c.getNombre()));
        model.addAttribute("titulo", "Disponibilidad | MAGISTRAL");
        model.addAttribute("comidas", comidas);
        return "bodega/productos";
    }
    // Marca un producto como agotado o vuelve a ponerlo disponible (mesero y cliente solo ven los disponibles)
    @PostMapping("/bodega/productos/{id}/disponibilidad")
    public String disponibilidad(@PathVariable("id") String id, RedirectAttributes ra) {
        Optional<comida> oc = comidaRepositorio.findById(id);
        if (oc.isEmpty()) {
            ra.addFlashAttribute("error", "El producto no existe.");
            return "redirect:/bodega/productos";
        }
        comida plato = oc.get();
        plato.setDisponible(!plato.isDisponible());
        comidaRepositorio.save(plato);
        ra.addFlashAttribute("mensaje", plato.getNombre()
                + (plato.isDisponible() ? " vuelve a estar disponible." : " quedó marcado como agotado."));
        return "redirect:/bodega/productos";
    }
}