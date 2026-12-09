package mx.edu.utez.finantrack.model;

import jakarta.persistence.*;
import java.time.LocalDate;

// La tabla principal del sistema: cada movimiento de dinero.
// Puede ser un ingreso, un gasto o una transferencia entre dos cuentas.
// Estos son los objetos que van dentro de los nodos de la lista y de la pila.
@Entity
@Table(name = "transacciones")
public class Transaccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String tipo;            // "ingreso", "gasto" o "transferencia"

    @Column(nullable = false)
    private String descripcion;     // ej. "Despensa en el súper"

    @Column(nullable = false)
    private double monto;

    @Column(nullable = false)
    private LocalDate fecha;        // sólo día, mes y año

    // @ManyToOne = muchas transacciones pueden tener la misma categoría.
    // En la tabla se guarda sólo el id (columna id_categoria), pero en Java
    // tenemos el objeto completo, así podemos hacer t.getCategoria().getNombre()
    @ManyToOne
    @JoinColumn(name = "id_categoria")
    private Categoria categoria;    // en las transferencias va vacía (null)

    // La cuenta afectada:
    //  - ingreso: la que recibe el dinero
    //  - gasto: la que paga
    //  - transferencia: de la que sale
    @ManyToOne
    @JoinColumn(name = "id_cuenta", nullable = false)
    private Cuenta cuenta;

    // Sólo se usa en transferencias: la cuenta a la que llega el dinero
    @ManyToOne
    @JoinColumn(name = "id_cuenta_destino")
    private Cuenta cuentaDestino;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }   // lo usa "deshacer" para que MySQL le dé un id nuevo
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public double getMonto() { return monto; }
    public void setMonto(double monto) { this.monto = monto; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
    public Cuenta getCuenta() { return cuenta; }
    public void setCuenta(Cuenta cuenta) { this.cuenta = cuenta; }
    public Cuenta getCuentaDestino() { return cuentaDestino; }
    public void setCuentaDestino(Cuenta cuentaDestino) { this.cuentaDestino = cuentaDestino; }

    // Para cuando la imprimimos en consola, sale algo como "Despensa $1,250.00"
    @Override
    public String toString() {
        return descripcion + " $" + String.format("%,.2f", monto);
    }
}
