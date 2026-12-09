package mx.edu.utez.finantrack.repository;

import mx.edu.utez.finantrack.model.Categoria;
import mx.edu.utez.finantrack.model.Transaccion;
import mx.edu.utez.finantrack.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Consultas de la tabla transacciones
public interface TransaccionRepository extends JpaRepository<Transaccion, Long> {

    // Las transacciones de las cuentas de un usuario, de la más vieja a la más nueva.
    // Las pedimos así a propósito: como la lista inserta al inicio,
    // la última que metemos (la más nueva) queda en la cabeza.
    // "CuentaUsuario" = WHERE cuenta.id_usuario = ?
    List<Transaccion> findByCuentaUsuarioOrderByFechaAscIdAsc(Usuario usuario);

    boolean existsByCategoria(Categoria categoria);
}
