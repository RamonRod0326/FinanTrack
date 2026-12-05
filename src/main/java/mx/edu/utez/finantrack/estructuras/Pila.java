package mx.edu.utez.finantrack.estructuras;

import mx.edu.utez.finantrack.model.Transaccion;

// Pila (LIFO = el último que entra es el primero que sale).
// Aquí guardamos las transacciones que se eliminan, así el botón
// "Deshacer" siempre recupera la última que se borró.
//      tope -> [la más reciente] -> [otra] -> ... -> null
public class Pila {
    private Nodo tope;    // el de hasta arriba
    private int tamano;

    public Pila() {
        tope = null;
        tamano = 0;
    }

    public Nodo getTope() {
        return tope;
    }

    public int getTamano() {
        return tamano;
    }

    // si el tope es null es que no hay nada
    public boolean estaVacia() {
        return tope == null;
    }

    // push: pone la transacción hasta arriba de la pila
    public void apilar(Transaccion dato) {
        Nodo nuevo = new Nodo(dato);
        nuevo.siguiente = tope;   // el nuevo queda encima del que estaba arriba
        tope = nuevo;
        tamano++;
    }

    // pop: saca la de hasta arriba y la regresa.
    // Si la pila está vacía regresa null para no tronar.
    public Transaccion desapilar() {
        if (estaVacia()) {
            return null;
        }
        Transaccion dato = tope.dato;
        tope = tope.siguiente;    // el de abajo pasa a ser el nuevo tope
        tamano--;
        return dato;
    }
}
