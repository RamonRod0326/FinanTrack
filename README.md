# FinanTrack

Aplicación web de finanzas personales hecha con **Java 21 + Spring Boot + Spring Data JPA + MySQL + Thymeleaf + Bootstrap**.
No usa JavaScript: todas las páginas envían formularios HTML a los Controllers de Spring.

## Cómo ejecutarla
1. Abrir **XAMPP** y presionar **Start** en **MySQL** (usuario `root` sin contraseña).
   - La base `finantrack` y sus tablas se crean solas la primera vez.
2. Abrir la carpeta en IntelliJ como proyecto Maven.
3. Ejecutar la clase `FinanTrackApplication` (botón ▶).
4. Abrir http://localhost:8080 en el navegador (entra directo al Inicio, no hay login).

La primera vez se cargan datos de ejemplo: 3 cuentas, 6 transacciones, 2 presupuestos y 1 meta.

Otra opción desde la terminal: `mvn spring-boot:run`.

Para regresar a los datos de ejemplo:
1. Borrar la base `finantrack` en phpMyAdmin.
2. Volver a ejecutar la aplicación.

## Carpetas
```
src/main/java/mx/edu/utez/finantrack/
├── FinanTrackApplication.java   Arranca Spring Boot (Tomcat interno)
├── DatosIniciales.java          Datos de ejemplo si la base está vacía
├── controller/   Reciben los formularios y eligen qué página mostrar
├── service/      Reglas del sistema (validaciones, guardar en MySQL y en el TAD)
├── repository/   Consultas a MySQL (Spring Data JPA)
├── model/        Entidades = tablas de MySQL (Cuenta, Categoria, Transaccion, Presupuesto, MetaAhorro)
├── estructuras/  Nodo, ListaEnlazada, Pila, NodoAlerta, Cola
├── algoritmos/   Ordenamiento (burbuja) y BusquedaBinaria
└── tad/          GestorFinanzas (el TAD)
src/main/resources/
├── application.properties       Conexión a MySQL
├── templates/   Páginas HTML (una por pantalla) + fragments/plantilla.html (menú)
└── static/css/  estilos.css (colores de FinanTrack)
```

## Páginas
dashboard · cuentas · transacciones · nueva-transaccion ·
transferencias · categorias · presupuestos · metas · estructuras

## Estructuras, algoritmos y TAD
| Qué | Clase | Dónde se usa |
|---|---|---|
| Lista enlazada | `estructuras/ListaEnlazada` | Historial de transacciones; saldos, totales y gasto del mes se calculan recorriéndola |
| Pila | `estructuras/Pila` | Transacciones eliminadas → botón **Deshacer eliminación** |
| Cola | `estructuras/Cola` | Alertas de presupuesto (80 % y 100 %) que se atienden en orden en el Inicio |
| Ordenamiento burbuja | `algoritmos/Ordenamiento` | Transacciones → **Ordenar por monto** |
| Búsqueda binaria | `algoritmos/BusquedaBinaria` | Transacciones → **Buscar por monto** |
| TAD | `tad/GestorFinanzas` | Une todo lo anterior; `TransaccionService` crea uno solo (con los datos de MySQL) la primera vez que se abre una página |
