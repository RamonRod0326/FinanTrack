package mx.edu.utez.finantrack.repository;

import mx.edu.utez.finantrack.model.Cuenta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Los repository son interfaces sin código: Spring las programa por nosotros.
// Por heredar de JpaRepository<Cuenta, Long> ya tenemos save, findAll,
// findById, delete y count para la tabla cuentas (Long es el tipo del id).
public interface CuentaRepository extends JpaRepository<Cuenta, Long> {

    // Spring lee el nombre del método y arma el SQL:
    // SELECT * FROM cuentas ORDER BY nombre
    List<Cuenta> findAllByOrderByNombre();
}
