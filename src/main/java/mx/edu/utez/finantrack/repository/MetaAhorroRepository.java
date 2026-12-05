package mx.edu.utez.finantrack.repository;

import mx.edu.utez.finantrack.model.MetaAhorro;
import org.springframework.data.jpa.repository.JpaRepository;

// Consultas de la tabla metas_ahorro.
// No le agregamos nada porque con findAll, findById y save nos alcanza.
public interface MetaAhorroRepository extends JpaRepository<MetaAhorro, Long> {
}
