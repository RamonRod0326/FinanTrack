package mx.edu.utez.finantrack.repository;

import mx.edu.utez.finantrack.model.Transaccion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Consultas de la tabla transacciones
public interface TransaccionRepository extends JpaRepository<Transaccion, Long> {

    // SELECT * FROM transacciones ORDER BY fecha ASC, id ASC
    // Las pedimos de la más vieja a la más nueva a propósito: como la lista
    // inserta al inicio, la última que metemos (la más nueva) queda en la cabeza.
    List<Transaccion> findAllByOrderByFechaAscIdAsc();
}
