package mx.edu.utez.finantrack.repository;

import mx.edu.utez.finantrack.model.MetaAhorro;
import mx.edu.utez.finantrack.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Consultas de la tabla metas_ahorro
public interface MetaAhorroRepository extends JpaRepository<MetaAhorro, Long> {

    List<MetaAhorro> findByUsuarioOrderByNombre(Usuario usuario);

    List<MetaAhorro> findByUsuarioIsNull();
}
