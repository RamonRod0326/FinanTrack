package mx.edu.utez.finantrack.repository;

import mx.edu.utez.finantrack.model.Categoria;
import mx.edu.utez.finantrack.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Consultas de la tabla categorias
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    // Las categorías base (sin dueño), en orden alfabético. Las administra el ADMIN.
    List<Categoria> findByUsuarioIsNullOrderByNombre();

    // Lo que ve un usuario: las base + las suyas
    // SELECT * FROM categorias WHERE id_usuario IS NULL OR id_usuario = ? ORDER BY nombre
    List<Categoria> findByUsuarioIsNullOrUsuarioOrderByNombre(Usuario usuario);
}
