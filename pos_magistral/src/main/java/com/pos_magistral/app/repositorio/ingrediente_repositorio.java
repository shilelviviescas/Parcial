package com.pos_magistral.app.repositorio;
import com.pos_magistral.app.entidades.ingrediente;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
public interface ingrediente_repositorio extends MongoRepository<ingrediente,String> { List<ingrediente> findAllByOrderByNombreAsc(); }
