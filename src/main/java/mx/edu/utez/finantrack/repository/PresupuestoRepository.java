package mx.edu.utez.finantrack.repository;

import mx.edu.utez.finantrack.model.Categoria;
import mx.edu.utez.finantrack.model.Presupuesto;
import mx.edu.utez.finantrack.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Consultas de la tabla presupuestos
public interface PresupuestoRepository extends JpaRepository<Presupuesto, Long> {

    List<Presupuesto> findByUsuario(Usuario usuario);

    // El presupuesto de ese usuario para esa categoría (null si no tiene)
    Presupuesto findByUsuarioAndCategoria(Usuario usuario, Categoria categoria);

    boolean existsByCategoria(Categoria categoria);

    List<Presupuesto> findByUsuarioIsNull();
}
