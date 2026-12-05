package mx.edu.utez.finantrack.service;

import mx.edu.utez.finantrack.model.Categoria;
import mx.edu.utez.finantrack.model.Cuenta;
import mx.edu.utez.finantrack.model.Transaccion;
import mx.edu.utez.finantrack.repository.TransaccionRepository;
import mx.edu.utez.finantrack.tad.GestorFinanzas;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

// El service más importante: ingresos, gastos, transferencias, eliminar y deshacer.
// Cada cosa que se hace aquí se hace dos veces:
//   1) en MySQL (con el repository) para que no se pierda
//   2) en el TAD (lista, pila, cola) que es donde trabajan las estructuras
// También es el que crea y guarda el TAD que usan todas las páginas.
@Service
public class TransaccionService {

    private final TransaccionRepository transaccionRepository;
    private final PresupuestoService presupuestoService;
    private GestorFinanzas gestor;   // empieza en null, se llena la primera vez que lo piden

    public TransaccionService(TransaccionRepository transaccionRepository, PresupuestoService presupuestoService) {
        this.transaccionRepository = transaccionRepository;
        this.presupuestoService = presupuestoService;
    }

    // Regresa el TAD. La primera vez lo arma: lee todas las transacciones
    // de MySQL y las va metiendo a la lista enlazada. Las siguientes veces
    // ya nomás regresa el mismo.
    public GestorFinanzas getGestor() {
        if (gestor == null) {
            gestor = new GestorFinanzas();
            for (Transaccion t : transaccionRepository.findAllByOrderByFechaAscIdAsc()) {
                gestor.agregar(t);
            }
            // para que las alertas de los presupuestos salgan desde el inicio
            presupuestoService.revisarTodos(gestor);
        }
        return gestor;
    }

    // Registra un ingreso o un gasto.
    // Regresa null si se guardó, o el mensaje de error para la página.
    public String registrar(String tipo, String descripcion, double monto, LocalDate fecha,
                            Categoria categoria, Cuenta cuenta) {
        if (!tipo.equals("ingreso") && !tipo.equals("gasto")) {
            return "Selecciona ingreso o gasto.";
        }
        String error = validar(descripcion, monto, fecha, cuenta);
        if (error != null) {
            return error;
        }
        if (categoria == null) {
            return "Selecciona una categoría.";
        }

        // armamos la transacción con lo que mandó el formulario
        Transaccion t = new Transaccion();
        t.setTipo(tipo);
        t.setDescripcion(descripcion);
        t.setMonto(monto);
        t.setFecha(fecha);
        t.setCategoria(categoria);
        t.setCuenta(cuenta);
        guardarEnAmbos(t);

        // si fue gasto puede que ya nos hayamos pasado del presupuesto
        if (tipo.equals("gasto")) {
            presupuestoService.revisarCategoria(getGestor(), categoria);
        }
        return null;
    }

    // Transferencia: el dinero sale de "origen" y entra a "destino".
    // Se guarda como una sola transacción de tipo "transferencia".
    public String transferir(String descripcion, double monto, LocalDate fecha, Cuenta origen, Cuenta destino) {
        String error = validar(descripcion, monto, fecha, origen);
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

        Transaccion t = new Transaccion();
        t.setTipo("transferencia");
        t.setDescripcion(descripcion);
        t.setMonto(monto);
        t.setFecha(fecha);
        t.setCuenta(origen);
        t.setCuentaDestino(destino);
        guardarEnAmbos(t);
        return null;
    }

    // Eliminar: el TAD la saca de la lista y la manda a la pila,
    // y luego la borramos de MySQL.
    public void eliminar(long id) {
        Transaccion borrada = getGestor().eliminar(id);
        if (borrada != null) {
            transaccionRepository.delete(borrada);   // DELETE FROM transacciones WHERE id = ?
        }
    }

    // Deshacer: sacamos de la pila la última que se borró y la volvemos a guardar
    public void deshacer() {
        Transaccion recuperada = getGestor().deshacer();
        if (recuperada != null) {
            // le quitamos el id viejo porque esa fila ya no existe en MySQL;
            // con id null el save hace un INSERT nuevo
            recuperada.setId(null);
            guardarEnAmbos(recuperada);
        }
    }

    // ---------- métodos de apoyo (private, sólo se usan aquí) ----------

    // Validaciones que comparten registrar y transferir
    private String validar(String descripcion, double monto, LocalDate fecha, Cuenta cuenta) {
        if (descripcion.isBlank()) {
            return "Escribe una descripción.";
        }
        if (monto <= 0) {
            return "El monto debe ser mayor a 0.";
        }
        if (fecha == null) {
            return "Selecciona una fecha.";
        }
        if (cuenta == null) {
            return "Selecciona una cuenta.";
        }
        return null;
    }

    // Guarda en MySQL y luego en la lista enlazada.
    // Usamos lo que regresa save() porque ya trae el id que le puso MySQL.
    private void guardarEnAmbos(Transaccion t) {
        Transaccion guardada = transaccionRepository.save(t);
        getGestor().agregar(guardada);
    }
}
