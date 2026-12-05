package mx.edu.utez.finantrack.estructuras;

import mx.edu.utez.finantrack.model.Transaccion;

// Un nodo es como una "cajita": adentro trae una transacción
// y una flecha (siguiente) que apunta a la cajita que sigue.
// La lista enlazada y la pila están hechas con estos nodos.
public class Nodo {
    public Transaccion dato;   // lo que guarda el nodo
    public Nodo siguiente;     // el nodo que va después (null si es el último)

    public Nodo(Transaccion dato) {
        this.dato = dato;
        this.siguiente = null; // recién creado todavía no apunta a nada
    }
}
