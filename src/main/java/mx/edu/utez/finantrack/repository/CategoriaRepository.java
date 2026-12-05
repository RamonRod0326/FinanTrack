package mx.edu.utez.finantrack.repository;

import mx.edu.utez.finantrack.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Consultas de la tabla categorias
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    // SELECT * FROM categorias ORDER BY nombre  (para que salgan en orden alfabético)
    List<Categoria> findAllByOrderByNombre();
}
