package mx.edu.utez.finantrack.repository;

import mx.edu.utez.finantrack.model.Categoria;
import mx.edu.utez.finantrack.model.Presupuesto;
import org.springframework.data.jpa.repository.JpaRepository;

// Consultas de la tabla presupuestos
public interface PresupuestoRepository extends JpaRepository<Presupuesto, Long> {

    // SELECT * FROM presupuestos WHERE id_categoria = ?
    // Regresa null si esa categoría no tiene presupuesto
    Presupuesto findByCategoria(Categoria categoria);
}
