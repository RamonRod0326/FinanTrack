package mx.edu.utez.finantrack.algoritmos;

import mx.edu.utez.finantrack.model.Transaccion;

// Búsqueda binaria por monto.
// OJO: sólo funciona si el arreglo ya viene ordenado de menor a mayor
// (primero se ordena con burbuja).
// La idea es como buscar una palabra en el diccionario: abres a la mitad
// y según lo que veas te vas para la izquierda o para la derecha,
// descartando la mitad cada vez.
public class BusquedaBinaria {

    // Regresa la posición donde encontró el monto, o -1 si no está
    public static int buscarPorMonto(Transaccion[] ordenado, double monto) {
        if (ordenado == null) {
            return -1;
        }
        int inicio = 0;
        int fin = ordenado.length - 1;

        // mientras quede un pedazo del arreglo por revisar
        while (inicio <= fin) {
            int medio = (inicio + fin) / 2;
            double montoMedio = ordenado[medio].getMonto();

            if (montoMedio == monto) {
                return medio;              // ¡aquí está!
            } else if (montoMedio < monto) {
                inicio = medio + 1;        // el de en medio es más chico, buscamos a la derecha
            } else {
                fin = medio - 1;           // el de en medio es más grande, buscamos a la izquierda
            }
        }
        return -1;   // se cruzaron inicio y fin, o sea que no existe
    }
}
