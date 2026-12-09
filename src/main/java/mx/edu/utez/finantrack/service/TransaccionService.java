package mx.edu.utez.finantrack.service;

import mx.edu.utez.finantrack.model.Categoria;
import mx.edu.utez.finantrack.model.Cuenta;
import mx.edu.utez.finantrack.model.Transaccion;
import mx.edu.utez.finantrack.model.Usuario;
import mx.edu.utez.finantrack.repository.TransaccionRepository;
import mx.edu.utez.finantrack.tad.GestorFinanzas;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

// El service más importante: ingresos, gastos, transferencias, eliminar y deshacer.
// Cada cosa que se hace aquí se hace dos veces:
//   1) en MySQL (con el repository) para que no se pierda
//   2) en el TAD (lista, pila, cola) que es donde trabajan las estructuras
// Cada usuario tiene SU PROPIO TAD (su lista, su pila y su cola), guardados
// en un mapa con el id del usuario como llave.
@Service
public class TransaccionService {

    private final TransaccionRepository transaccionRepository;
    private final PresupuestoService presupuestoService;
    private final Map<String, GestorFinanzas> gestores = new HashMap<>();

    public TransaccionService(TransaccionRepository transaccionRepository, PresupuestoService presupuestoService) {
        this.transaccionRepository = transaccionRepository;
        this.presupuestoService = presupuestoService;
    }

    // Regresa el TAD del usuario. La primera vez lo arma: lee sus transacciones
    // de MySQL y las va metiendo a la lista enlazada. Las siguientes veces
    // ya nomás regresa el mismo.
    public synchronized GestorFinanzas getGestor(Usuario usuario) {
        GestorFinanzas gestor = gestores.get(usuario.getId());
        if (gestor == null) {
            gestor = new GestorFinanzas();
            for (Transaccion t : transaccionRepository.findByCuentaUsuarioOrderByFechaAscIdAsc(usuario)) {
                gestor.agregar(t);
            }
            // para que las alertas de los presupuestos salgan desde el inicio
            presupuestoService.revisarTodos(gestor, usuario);
            gestores.put(usuario.getId(), gestor);
        }
        return gestor;
    }

    // Registra un ingreso o un gasto.
    // Regresa null si se guardó, o el mensaje de error para la página.
    public String registrar(Usuario usuario, String tipo, String descripcion, Double monto, LocalDate fecha,
                            Categoria categoria, Cuenta cuenta) {
        if (!"ingreso".equals(tipo) && !"gasto".equals(tipo)) {
            return "Selecciona ingreso o gasto.";
        }
        String error = validar(usuario, descripcion, monto, fecha, cuenta);
        if (error != null) {
            return error;
        }
        if (categoria == null) {
            return "Selecciona una categoría.";
        }
        if (!tipo.equals(categoria.getTipo())) {
            return "La categoría \"" + categoria.getNombre() + "\" no es de " + tipo + ".";
        }
        // un gasto no puede dejar la cuenta en negativo (salvo tarjetas de crédito)
        if (tipo.equals("gasto")) {
            error = revisarSaldo(usuario, cuenta, monto);
            if (error != null) {
                return error;
            }
        }

        // armamos la transacción con lo que mandó el formulario
        Transaccion t = new Transaccion();
        t.setTipo(tipo);
        t.setDescripcion(descripcion.trim());
        t.setMonto(monto);
        t.setFecha(fecha);
        t.setCategoria(categoria);
        t.setCuenta(cuenta);
        guardarEnAmbos(usuario, t);

        // si fue gasto puede que ya nos hayamos pasado del presupuesto
        if (tipo.equals("gasto")) {
            presupuestoService.revisarCategoria(getGestor(usuario), usuario, categoria);
        }
        return null;
    }

    // Transferencia: el dinero sale de "origen" y entra a "destino".
    // Se guarda como una sola transacción de tipo "transferencia".
    public String transferir(Usuario usuario, String descripcion, Double monto, LocalDate fecha,
                             Cuenta origen, Cuenta destino) {
        if (origen == null) {
            return "Selecciona la cuenta origen.";
        }
        String error = validar(usuario, descripcion, monto, fecha, origen);
        if (error != null) {
            return error;
        }
        if (destino == null) {
            return "Selecciona la cuenta destino.";
        }
        // no tiene sentido pasarte dinero a la misma cuenta
        if (origen.getId().equals(destino.getId())) {
            return "La cuenta origen y la destino deben ser diferentes.";
        }
        error = revisarSaldo(usuario, origen, monto);
        if (error != null) {
            return error;
        }

        Transaccion t = new Transaccion();
        t.setTipo("transferencia");
        t.setDescripcion(descripcion.trim());
        t.setMonto(monto);
        t.setFecha(fecha);
        t.setCuenta(origen);
        t.setCuentaDestino(destino);
        guardarEnAmbos(usuario, t);
        return null;
    }

    // Eliminar: el TAD la saca de la lista y la manda a la pila,
    // y luego la borramos de MySQL.
    // Regresa null si se eliminó, o el mensaje de por qué no.
    public String eliminar(Usuario usuario, Long id) {
        if (id == null) {
            return "No se encontró el movimiento.";
        }
        GestorFinanzas gestor = getGestor(usuario);
        Transaccion t = gestor.buscarPorId(id);   // sólo busca en la lista de ESTE usuario
        if (t == null) {
            return "No se encontró el movimiento.";
        }
        // si quitamos un ingreso (o lo que llegó por transferencia) el saldo baja:
        // revisamos que la cuenta no quede en negativo
        String error = null;
        if (t.getTipo().equals("ingreso")) {
            error = quedariaNegativa(gestor, t.getCuenta(), t.getMonto(), "eliminar este ingreso");
        } else if (t.getTipo().equals("transferencia")) {
            error = quedariaNegativa(gestor, t.getCuentaDestino(), t.getMonto(), "eliminar esta transferencia");
        }
        if (error != null) {
            return error;
        }
        gestor.eliminar(id);
        transaccionRepository.delete(t);   // DELETE FROM transacciones WHERE id = ?
        return null;
    }

    // Deshacer: sacamos de la pila la última que se borró y la volvemos a guardar.
    // Regresa null si se recuperó, o el mensaje de por qué no.
    public String deshacer(Usuario usuario) {
        GestorFinanzas gestor = getGestor(usuario);
        Transaccion tope = gestor.verTopePila();
        if (tope == null) {
            return "No hay movimientos eliminados para recuperar.";
        }
        // si lo que se va a recuperar es un gasto o transferencia, el saldo vuelve a bajar
        if (!tope.getTipo().equals("ingreso")) {
            String error = quedariaNegativa(gestor, tope.getCuenta(), tope.getMonto(), "recuperar este movimiento");
            if (error != null) {
                return error;
            }
        }
        Transaccion recuperada = gestor.deshacer();
        // le quitamos el id viejo porque esa fila ya no existe en MySQL;
        // con id null el save hace un INSERT nuevo
        recuperada.setId(null);
        guardarEnAmbos(usuario, recuperada);
        if (recuperada.getTipo().equals("gasto")) {
            presupuestoService.revisarCategoria(gestor, usuario, recuperada.getCategoria());
        }
        return null;
    }

    // ---------- métodos de apoyo (private, sólo se usan aquí) ----------

    // Validaciones que comparten registrar y transferir
    private String validar(Usuario usuario, String descripcion, Double monto, LocalDate fecha, Cuenta cuenta) {
        String error = Validaciones.texto(descripcion, "la descripción", Validaciones.MAX_DESCRIPCION);
        if (error == null) {
            error = Validaciones.monto(monto, "el monto", usuario.getMonedaPreferida());
        }
        if (error == null) {
            error = Validaciones.fechaMovimiento(fecha);
        }
        if (error != null) {
            return error;
        }
        if (cuenta == null) {
            return "Selecciona una cuenta.";
        }
        return null;
    }

    // ¿Le alcanza a la cuenta para sacar ese monto? Las de crédito sí pueden quedar en negativo.
    private String revisarSaldo(Usuario usuario, Cuenta cuenta, double monto) {
        if (CuentaService.TIPO_CREDITO.equals(cuenta.getTipo())) {
            return null;
        }
        double saldo = getGestor(usuario).saldoDeCuenta(cuenta);
        if (saldo < monto) {
            return "Saldo insuficiente en " + cuenta.getNombre() + ": tienes $" + String.format("%,.2f", saldo) + ".";
        }
        return null;
    }

    private String quedariaNegativa(GestorFinanzas gestor, Cuenta cuenta, double monto, String accion) {
        if (cuenta == null || CuentaService.TIPO_CREDITO.equals(cuenta.getTipo())) {
            return null;
        }
        if (gestor.saldoDeCuenta(cuenta) - monto < 0) {
            return "No se puede " + accion + ": la cuenta " + cuenta.getNombre() + " quedaría con saldo negativo.";
        }
        return null;
    }

    // Guarda en MySQL y luego en la lista enlazada.
    // Usamos lo que regresa save() porque ya trae el id que le puso MySQL.
    private void guardarEnAmbos(Usuario usuario, Transaccion t) {
        Transaccion guardada = transaccionRepository.save(t);
        getGestor(usuario).agregar(guardada);
    }
}
