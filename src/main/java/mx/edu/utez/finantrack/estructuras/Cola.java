package mx.edu.utez.finantrack.estructuras;

// Cola (FIFO = el primero que llega es el primero que se atiende),
// como la fila de las tortillas.
// La usamos para las alertas de presupuesto: se muestran en el orden
// en que se fueron generando.
//      frente -> [primera] -> [segunda] -> ... -> [última] <- fin
public class Cola {
    private NodoAlerta frente;   // la que se atiende primero
    private NodoAlerta fin;      // la última que llegó (aquí se forman las nuevas)
    private int tamano;

    public Cola() {
        frente = null;
        fin = null;
        tamano = 0;
    }

    public NodoAlerta getFrente() {
        return frente;
    }

    public int getTamano() {
        return tamano;
    }

    public boolean estaVacia() {
        return frente == null;
    }

    // enqueue: mete la alerta hasta el final de la fila.
    // Por eso guardamos "fin": así no hay que recorrer toda la cola para llegar al último.
    public void encolar(String mensaje) {
        NodoAlerta nuevo = new NodoAlerta(mensaje);
        if (estaVacia()) {
            frente = nuevo;          // si no había nadie, la nueva también es el frente
        } else {
            fin.siguiente = nuevo;   // la que era última ahora apunta a la nueva
        }
        fin = nuevo;
        tamano++;
    }

    // dequeue: saca la alerta del frente (la más vieja) y la regresa
    public String desencolar() {
        if (estaVacia()) {
            return null;
        }
        String mensaje = frente.mensaje;
        frente = frente.siguiente;
        // si ya no quedó nada, el fin también se queda en null
        if (frente == null) {
            fin = null;
        }
        tamano--;
        return mensaje;
    }

    // La última que llegó (la del fin), para avisar en el momento en que se genera
    public String verFin() {
        if (estaVacia()) {
            return null;
        }
        return fin.mensaje;
    }

    // ¿Ya hay en la fila una alerta que empiece con este texto?
    // Sirve para no encolar el mismo aviso varias veces.
    public boolean contiene(String inicio) {
        NodoAlerta actual = frente;
        while (actual != null) {
            if (actual.mensaje.startsWith(inicio)) {
                return true;
            }
            actual = actual.siguiente;
        }
        return false;
    }

    // Para ver cuál sigue sin sacarla (lo usa el Inicio para mostrarla)
    public String verFrente() {
        if (estaVacia()) {
            return null;
        }
        return frente.mensaje;
    }
}
