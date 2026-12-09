package mx.edu.utez.finantrack.repository;

import mx.edu.utez.finantrack.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Consultas de la tabla usuarios (el id es String porque es UUID)
public interface UsuarioRepository extends JpaRepository<Usuario, String> {

    // SELECT * FROM usuarios WHERE correo_electronico = ?  (null si no existe)
    Usuario findByCorreoIgnoreCase(String correo);

    List<Usuario> findAllByOrderByFechaRegistroDesc();

    long countByRol(String rol);

    long countByRolAndActivoTrue(String rol);
}
