package com.pos_magistral.app.repositorio;
import com.pos_magistral.app.entidades.receta;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
public interface receta_repositorio extends MongoRepository<receta,String> { List<receta> findByComidaId(String comidaId); List<receta> findAllByOrderByComidaIdAsc(); boolean existsByComidaIdAndIngredienteId(String comidaId,String ingredienteId); }
