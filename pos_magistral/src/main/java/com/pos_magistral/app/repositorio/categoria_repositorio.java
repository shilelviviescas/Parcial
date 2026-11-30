package com.pos_magistral.app.repositorio;

import com.pos_magistral.app.entidades.categoria;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface categoria_repositorio extends MongoRepository<categoria, String> {

    boolean existsByNombre(String nombre);
}