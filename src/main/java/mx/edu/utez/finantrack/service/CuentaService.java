package mx.edu.utez.finantrack.service;

import mx.edu.utez.finantrack.model.Cuenta;
import mx.edu.utez.finantrack.model.Usuario;
import mx.edu.utez.finantrack.repository.CuentaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

// Lógica de las cuentas: listar, buscar y crear.
// @Service hace que Spring cree un objeto de esta clase y lo pueda pasar a los controllers.
// Todo se hace para el usuario que inició sesión: nadie ve las cuentas de otro.
@Service
public class CuentaService {

    // Los únicos tipos de cuenta que acepta el sistema
    public static final String[] TIPOS = {"Efectivo", "Débito", "Crédito", "Ahorro"};
    public static final String TIPO_CREDITO = "Crédito";

    private final CuentaRepository cuentaRepository;

    // No hacemos "new CuentaRepository()": Spring nos lo pasa solito por el constructor
    // (a esto le dicen inyección de dependencias).
    public CuentaService(CuentaRepository cuentaRepository) {
        this.cuentaRepository = cuentaRepository;
    }

    // Las cuentas del usuario en orden alfabético
    public List<Cuenta> listar(Usuario usuario) {
        return cuentaRepository.findByUsuarioOrderByNombre(usuario);
    }

    // Busca una cuenta por su id, pero sólo si es del usuario.
    // Si no existe, no mandaron id o es de otra persona, regresa null.
    public Cuenta buscar(Long id, Usuario usuario) {
        if (id == null || usuario == null) {
            return null;
        }
        Cuenta cuenta = cuentaRepository.findById(id).orElse(null);
        if (cuenta == null || cuenta.getUsuario() == null || !cuenta.getUsuario().getId().equals(usuario.getId())) {
            return null;
        }
        return cuenta;
    }

    // Crea una cuenta nueva.
    // Regresa null si todo salió bien, o un texto con el error para mostrarlo en la página.
    public String crear(Usuario usuario, String nombre, String tipo, Double saldoInicial) {
        String error = Validaciones.texto(nombre, "el nombre de la cuenta", Validaciones.MAX_NOMBRE_CUENTA);
        if (error != null) {
            return error;
        }
        if (!tipoValido(tipo)) {
            return "Selecciona un tipo de cuenta válido.";
        }
        if (saldoInicial == null) {
            return "Escribe el saldo inicial (puede ser 0).";
        }
        if (saldoInicial < 0) {
            return "El saldo inicial no puede ser negativo.";
        }
        // el 0 es válido aquí, por eso sólo validamos el monto si es mayor a 0
        if (saldoInicial > 0) {
            error = Validaciones.monto(saldoInicial, "el saldo inicial", usuario.getMonedaPreferida());
            if (error != null) {
                return error;
            }
        }
        // revisamos que el usuario no tenga otra con el mismo nombre (sin importar mayúsculas)
        for (Cuenta c : listar(usuario)) {
            if (c.getNombre().equalsIgnoreCase(nombre.trim())) {
                return "Ya tienes una cuenta con ese nombre.";
            }
        }
        Cuenta cuenta = new Cuenta();
        cuenta.setNombre(nombre.trim());
        cuenta.setTipo(tipo);
        cuenta.setSaldoInicial(saldoInicial);
        cuenta.setUsuario(usuario);
        cuentaRepository.save(cuenta);   // INSERT INTO cuentas ...
        return null;
    }

    public static boolean tipoValido(String tipo) {
        for (String t : TIPOS) {
            if (t.equals(tipo)) {
                return true;
            }
        }
        return false;
    }
}
