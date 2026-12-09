package mx.edu.utez.finantrack.tad;

import mx.edu.utez.finantrack.algoritmos.BusquedaBinaria;
import mx.edu.utez.finantrack.algoritmos.Ordenamiento;
import mx.edu.utez.finantrack.estructuras.Cola;
import mx.edu.utez.finantrack.estructuras.ListaEnlazada;
import mx.edu.utez.finantrack.estructuras.Nodo;
import mx.edu.utez.finantrack.estructuras.Pila;
import mx.edu.utez.finantrack.model.Cuenta;
import mx.edu.utez.finantrack.model.Transaccion;

import java.time.LocalDate;

// TAD GestorFinanzas
// Es la clase que junta todo lo de la materia:
//   - una lista enlazada con el historial de transacciones (la más nueva primero)
//   - una pila con las que se eliminaron, para poder deshacer
//   - una cola con las alertas de presupuesto, que se atienden en orden
//   - y usa la burbuja y la búsqueda binaria para ordenar y buscar
// Aquí NO se toca la base de datos, de eso se encargan los Services.
// El TAD sólo sabe trabajar con las estructuras en memoria.
public class GestorFinanzas {
    private ListaEnlazada transacciones = new ListaEnlazada();
    private Pila eliminadas = new Pila();
    private Cola alertas = new Cola();

    // ================= Lista enlazada =================

    // Agrega una transacción al historial (siempre al inicio)
    public void agregar(Transaccion transaccion) {
        transacciones.insertarAlInicio(transaccion);
    }

    // Busca una transacción del historial por su id (null si no está)
    public Transaccion buscarPorId(long id) {
        return transacciones.buscar(id);
    }

    // Saca la transacción de la lista y la avienta a la pila.
    // Regresa la que borró para que el Service la quite también de MySQL.
    public Transaccion eliminar(long id) {
        Transaccion borrada = transacciones.eliminar(id);
        if (borrada != null) {
            eliminadas.apilar(borrada);
        }
        return borrada;
    }

    // Suma los montos de un tipo ("ingreso" o "gasto").
    // Es el recorrido clásico: empezamos en la cabeza y avanzamos hasta null.
    public double sumar(String tipo) {
        double total = 0;
        Nodo actual = transacciones.getCabeza();
        while (actual != null) {
            if (actual.dato.getTipo().equals(tipo)) {
                total = total + actual.dato.getMonto();
            }
            actual = actual.siguiente;
        }
        return total;
    }

    // Calcula cuánto dinero tiene una cuenta ahorita.
    // No lo guardamos en la base: lo sacamos de recorrer la lista,
    // así si borras o deshaces algo el saldo siempre sale bien.
    //   saldo = saldo inicial + lo que entró - lo que salió
    public double saldoDeCuenta(Cuenta cuenta) {
        double saldo = cuenta.getSaldoInicial();
        Nodo actual = transacciones.getCabeza();
        while (actual != null) {
            Transaccion t = actual.dato;
            // ¿esta transacción es de la cuenta que nos pidieron?
            boolean esLaCuenta = t.getCuenta().getId().equals(cuenta.getId());
            // en transferencias también revisamos si la cuenta es la que recibe
            boolean esElDestino = t.getCuentaDestino() != null && t.getCuentaDestino().getId().equals(cuenta.getId());

            if (t.getTipo().equals("ingreso") && esLaCuenta) {
                saldo = saldo + t.getMonto();
            } else if (t.getTipo().equals("gasto") && esLaCuenta) {
                saldo = saldo - t.getMonto();
            } else if (t.getTipo().equals("transferencia")) {
                if (esLaCuenta) {
                    saldo = saldo - t.getMonto();   // de aquí salió el dinero
                }
                if (esElDestino) {
                    saldo = saldo + t.getMonto();   // y aquí llegó
                }
            }
            actual = actual.siguiente;
        }
        return saldo;
    }

    // Cuánto llevamos gastado este mes en una categoría.
    // Lo usan los presupuestos para saber si ya vamos en 80 % o 100 %.
    public double gastoDelMes(Long idCategoria) {
        LocalDate hoy = LocalDate.now();
        double total = 0;
        Nodo actual = transacciones.getCabeza();
        while (actual != null) {
            Transaccion t = actual.dato;
            boolean mismoMes = t.getFecha().getMonth() == hoy.getMonth() && t.getFecha().getYear() == hoy.getYear();
            boolean esLaCategoria = t.getCategoria() != null && t.getCategoria().getId().equals(idCategoria);
            if (t.getTipo().equals("gasto") && mismoMes && esLaCategoria) {
                total = total + t.getMonto();
            }
            actual = actual.siguiente;
        }
        return total;
    }

    // Pasa la lista a un arreglo normal (mismo orden, la más nueva primero).
    // Lo necesitamos porque Thymeleaf recorre arreglos fácil, y porque
    // la burbuja y la búsqueda binaria trabajan con posiciones [i].
    public Transaccion[] listaEnArreglo() {
        Transaccion[] arreglo = new Transaccion[transacciones.getTamano()];
        Nodo actual = transacciones.getCabeza();
        int i = 0;
        while (actual != null) {
            arreglo[i] = actual.dato;
            i++;
            actual = actual.siguiente;
        }
        return arreglo;
    }

    // ================= Ordenamiento y búsqueda =================

    // Copia la lista a un arreglo y lo ordena con burbuja.
    // La lista original no se mueve, sigue con la más nueva primero.
    public Transaccion[] ordenadasPorMonto() {
        Transaccion[] arreglo = listaEnArreglo();
        Ordenamiento.burbujaPorMonto(arreglo);
        return arreglo;
    }

    // Busca las transacciones con ese monto exacto.
    // Primero ordena (la binaria lo necesita) y luego busca. La binaria encuentra UNA;
    // como el arreglo está ordenado, las demás con el mismo monto quedan juntas,
    // así que nos movemos a la izquierda y a la derecha para juntarlas todas.
    // Si no hay ninguna regresa un arreglo vacío.
    public Transaccion[] buscarPorMonto(double monto) {
        Transaccion[] ordenado = ordenadasPorMonto();
        int posicion = BusquedaBinaria.buscarPorMonto(ordenado, monto);
        if (posicion == -1) {
            return new Transaccion[0];
        }
        int desde = posicion;
        while (desde > 0 && ordenado[desde - 1].getMonto() == monto) {
            desde--;
        }
        int hasta = posicion;
        while (hasta < ordenado.length - 1 && ordenado[hasta + 1].getMonto() == monto) {
            hasta++;
        }
        Transaccion[] encontradas = new Transaccion[hasta - desde + 1];
        for (int i = desde; i <= hasta; i++) {
            encontradas[i - desde] = ordenado[i];
        }
        return encontradas;
    }

    // ================= Pila (deshacer) =================

    // Saca de la pila la última que se borró.
    // El Service se encarga de volver a guardarla en MySQL y en la lista.
    public Transaccion deshacer() {
        return eliminadas.desapilar();
    }

    // Para saber si el botón "Deshacer" se habilita o no
    public boolean puedeDeshacer() {
        return !eliminadas.estaVacia();
    }

    // La que regresaría si le pican a "Deshacer" (sólo la vemos, no la sacamos)
    public Transaccion verTopePila() {
        if (eliminadas.estaVacia()) {
            return null;
        }
        return eliminadas.getTope().dato;
    }

    // ================= Cola (alertas) =================

    // Encola la alerta sólo si no hay otra pendiente que empiece igual
    // (así no se repite el mismo aviso cada vez que se registra un gasto).
    // Regresa true si sí la encoló.
    public boolean agregarAlerta(String inicio, String mensaje) {
        if (alertas.contiene(inicio)) {
            return false;
        }
        alertas.encolar(mensaje);
        return true;
    }

    // La alerta que se muestra en el Inicio (la que va al frente)
    public String verAlerta() {
        return alertas.verFrente();
    }

    // La alerta que se acaba de generar (la del fin de la cola)
    public String verUltimaAlerta() {
        return alertas.verFin();
    }

    // Cuando le dan "Marcar como vista" se saca de la cola
    public String atenderAlerta() {
        return alertas.desencolar();
    }

    public int totalAlertas() {
        return alertas.getTamano();
    }
}
