package mx.edu.utez.finantrack.service;

import mx.edu.utez.finantrack.model.Cuenta;
import mx.edu.utez.finantrack.repository.CuentaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

// Lógica de las cuentas: listar, buscar y crear.
// @Service hace que Spring cree un objeto de esta clase y lo pueda pasar a los controllers.
@Service
public class CuentaService {

    private final CuentaRepository cuentaRepository;

    // No hacemos "new CuentaRepository()": Spring nos lo pasa solito por el constructor
    // (a esto le dicen inyección de dependencias).
    public CuentaService(CuentaRepository cuentaRepository) {
        this.cuentaRepository = cuentaRepository;
    }

    // Todas las cuentas en orden alfabético
    public List<Cuenta> listar() {
        return cuentaRepository.findAllByOrderByNombre();
    }

    // Busca una cuenta por su id. Si no existe (o no mandaron id) regresa null.
    // orElse(null) es porque findById regresa un Optional, y así lo convertimos a null.
    public Cuenta buscar(Long id) {
        if (id == null) {
            return null;
        }
        return cuentaRepository.findById(id).orElse(null);
    }

    // Crea una cuenta nueva.
    // Regresa null si todo salió bien, o un texto con el error para mostrarlo en la página.
    public String crear(String nombre, String tipo, double saldoInicial) {
        if (nombre.isBlank()) {
            return "Escribe el nombre de la cuenta.";
        }
        if (saldoInicial < 0) {
            return "El saldo inicial no puede ser negativo.";
        }
        // revisamos que no haya otra con el mismo nombre (sin importar mayúsculas)
        for (Cuenta c : listar()) {
            if (c.getNombre().equalsIgnoreCase(nombre.trim())) {
                return "Ya existe una cuenta con ese nombre.";
            }
        }
        Cuenta cuenta = new Cuenta();
        cuenta.setNombre(nombre.trim());
        cuenta.setTipo(tipo);
        cuenta.setSaldoInicial(saldoInicial);
        cuentaRepository.save(cuenta);   // INSERT INTO cuentas ...
        return null;
    }
}
