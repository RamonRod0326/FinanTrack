package mx.edu.utez.finantrack.algoritmos;

import mx.edu.utez.finantrack.model.Transaccion;

// Ordenamiento burbuja.
// Va comparando cada transacción con la de al lado y si están al revés las voltea.
// Después de cada vuelta la más cara ya quedó al final (sube como burbuja),
// por eso en la siguiente vuelta ya no la revisamos.
public class Ordenamiento {

    // Deja el arreglo ordenado de menor a mayor monto.
    // Es static porque no necesita guardar nada, sólo ordena lo que le pasan.
    public static void burbujaPorMonto(Transaccion[] arreglo) {
        if (arreglo == null) {
            return;
        }
        int n = arreglo.length;

        // cada vuelta acomoda una transacción en su lugar final
        for (int vuelta = 0; vuelta < n - 1; vuelta++) {

            // "- vuelta" porque las últimas ya están acomodadas
            for (int i = 0; i < n - 1 - vuelta; i++) {
                if (arreglo[i].getMonto() > arreglo[i + 1].getMonto()) {
                    // están al revés: las intercambiamos usando una variable temporal
                    Transaccion temporal = arreglo[i];
                    arreglo[i] = arreglo[i + 1];
                    arreglo[i + 1] = temporal;
                }
            }
        }
    }
}
