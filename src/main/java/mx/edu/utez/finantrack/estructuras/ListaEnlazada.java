package mx.edu.utez.finantrack.estructuras;

import mx.edu.utez.finantrack.model.Transaccion;

import java.util.Objects;

// Lista simplemente enlazada para el historial de transacciones.
// Se ve así:   cabeza -> [nodo] -> [nodo] -> [nodo] -> null
// Sólo guardamos la cabeza; para llegar a los demás hay que ir
// brincando de nodo en nodo con "siguiente".
public class ListaEnlazada {
    private Nodo cabeza;   // primer nodo de la lista
    private int tamano;    // cuántos nodos hay, para no tener que contarlos cada vez

    // Al crearla está vacía: no hay cabeza y el tamaño es 0
    public ListaEnlazada() {
        cabeza = null;
        tamano = 0;
    }

    // El TAD la usa para empezar a recorrer la lista
    public Nodo getCabeza() {
        return cabeza;
    }

    public int getTamano() {
        return tamano;
    }

    // Mete una transacción al principio.
    // Es lo más rápido porque no hay que recorrer nada, sólo mover la cabeza.
    public void insertarAlInicio(Transaccion dato) {
        Nodo nuevo = new Nodo(dato);
        nuevo.siguiente = cabeza;   // el nuevo apunta al que antes era el primero
        cabeza = nuevo;             // y ahora el nuevo pasa a ser la cabeza
        tamano++;
    }

    // Recorre la lista y regresa la transacción con ese id, o null si no está
    public Transaccion buscar(long id) {
        Nodo actual = cabeza;
        while (actual != null) {
            if (Objects.equals(actual.dato.getId(), id)) {
                return actual.dato;
            }
            actual = actual.siguiente;
        }
        return null;
    }

    // Quita la transacción que tenga ese id y la regresa
    // (la regresamos porque el TAD la manda a la pila para poder deshacer).
    // Si no la encuentra regresa null.
    public Transaccion eliminar(long id) {
        // lista vacía, no hay nada que borrar
        if (cabeza == null) {
            return null;
        }

        // Caso 1: la que buscamos es justo la cabeza.
        // Basta con mover la cabeza al segundo nodo.
        // Objects.equals no truena si el id viniera null
        if (Objects.equals(cabeza.dato.getId(), id)) {
            Transaccion borrada = cabeza.dato;
            cabeza = cabeza.siguiente;
            tamano--;
            return borrada;
        }

        // Caso 2: está más adelante. Vamos recorriendo con "anterior"
        // porque para sacar un nodo necesitamos al que está antes de él.
        Nodo anterior = cabeza;
        while (anterior.siguiente != null) {
            if (Objects.equals(anterior.siguiente.dato.getId(), id)) {
                Transaccion borrada = anterior.siguiente.dato;
                // nos "saltamos" el nodo: el anterior ahora apunta al que sigue del borrado
                anterior.siguiente = anterior.siguiente.siguiente;
                tamano--;
                return borrada;
            }
            anterior = anterior.siguiente;   // avanzamos uno
        }
        return null;   // recorrimos todo y no estaba
    }
}
