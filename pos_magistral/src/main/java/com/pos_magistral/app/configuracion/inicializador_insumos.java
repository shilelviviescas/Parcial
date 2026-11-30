package com.pos_magistral.app.configuracion;
import com.pos_magistral.app.entidades.insumo;
import com.pos_magistral.app.repositorio.insumo_repositorio;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.List;
@Component
public class inicializador_insumos implements CommandLineRunner {
    private final insumo_repositorio insumoRepositorio;
    public inicializador_insumos(insumo_repositorio insumoRepositorio) {
        this.insumoRepositorio = insumoRepositorio;
    }
    @Override
    public void run(String... args) {
        if (insumoRepositorio.count() == 0) {
            insumoRepositorio.saveAll(List.of(
                new insumo("Pan de hamburguesa", "unidades", 60, 20),
                new insumo("Carne de res", "kg", 12, 4),
                new insumo("Pollo", "kg", 8, 3),
                new insumo("Papa", "kg", 25, 8),
                new insumo("Salchicha", "unidades", 80, 25),
                new insumo("Queso", "kg", 5, 2),
                new insumo("Tocineta", "kg", 1.5, 2),
                new insumo("Huevos de codorniz", "unidades", 100, 30),
                new insumo("Gaseosa 400 ml", "unidades", 48, 12),
                new insumo("Limones", "kg", 4, 1)
            ));
        }
    }
}