package com.pos_magistral.app.repositorio;
import com.pos_magistral.app.entidades.insumo;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
public interface insumo_repositorio extends MongoRepository<insumo, String> {
    List<insumo> findAllByOrderByNombreAsc();
    boolean existsByNombreIgnoreCase(String nombre);
}