package mx.edu.utez.finantrack.model;

import jakarta.persistence.*;

// Una cuenta es de donde sale o a donde entra el dinero:
// efectivo, tarjeta de débito, de crédito o de ahorro.
// @Entity le dice a JPA que esta clase es una tabla, y @Table le pone el nombre.
@Entity
@Table(name = "cuentas")
public class Cuenta {

    // Llave primaria. IDENTITY = MySQL le pone el número solo (AUTO_INCREMENT)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)          // nullable = false -> NOT NULL en la tabla
    private String nombre;             // ej. "Tarjeta de débito"

    @Column(nullable = false)
    private String tipo;               // Efectivo, Débito, Crédito o Ahorro

    // Ojo: el saldo de "ahorita" no se guarda, sólo con cuánto empezó.
    // El saldo actual lo calcula el TAD recorriendo la lista (saldoDeCuenta).
    @Column(name = "saldo_inicial", nullable = false)
    private double saldoInicial;

    // Dueño del registro: cada usuario sólo ve lo suyo.
    // Se deja nullable en la tabla para que "update" pueda agregar la columna
    // a una base que ya tenía datos; DatosIniciales le asigna dueño a esos registros.
    @ManyToOne
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    // getters y setters: JPA y Thymeleaf los usan para leer y llenar los campos
    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public double getSaldoInicial() { return saldoInicial; }
    public void setSaldoInicial(double saldoInicial) { this.saldoInicial = saldoInicial; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
}
