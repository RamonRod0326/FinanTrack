package mx.edu.utez.finantrack.estructuras;

// Igual que Nodo, pero en vez de una transacción guarda un texto.
// Lo usa la cola de alertas ("Atención en Alimentación: llevas 83 %...").
public class NodoAlerta {
    public String mensaje;
    public NodoAlerta siguiente;

    public NodoAlerta(String mensaje) {
        this.mensaje = mensaje;
        this.siguiente = null;
    }
}
