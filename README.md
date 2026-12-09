# FinanTrack

Aplicación web de finanzas personales hecha con **Java 21 + Spring Boot + Spring Data JPA + MySQL + Thymeleaf + Bootstrap**.
Las páginas envían formularios HTML a los Controllers de Spring (sólo hay un poco de JavaScript para confirmar antes de eliminar y para cerrar los mensajes).

## Cómo ejecutarla
1. Abrir **XAMPP** y presionar **Start** en **MySQL** (usuario `root` sin contraseña).
   - La base `finantrack` y sus tablas se crean solas la primera vez.
2. Abrir la carpeta en IntelliJ como proyecto Maven.
3. Ejecutar la clase `FinanTrackApplication` (botón ▶).
4. Abrir http://localhost:8080 en el navegador e iniciar sesión.

## Usuarios y roles
Cada persona se registra con nombre completo, correo, contraseña y moneda (pantalla **Regístrate**).
La contraseña se guarda encriptada (PBKDF2 con sal, clase `seguridad/Encriptador`).

| Rol | Qué puede hacer |
|---|---|
| **USUARIO** | Sus propias cuentas, movimientos, transferencias, presupuestos, metas y categorías personalizadas. No ve los datos de nadie más. |
| **ADMIN** | Panel de administración: lista de usuarios, cambiar rol, activar/desactivar, y el catálogo de categorías base. |

Usuarios que se crean solos al arrancar (para probar):

| Rol | Correo | Contraseña |
|---|---|---|
| ADMIN | `admin@finantrack.com` | `Admin2026` |
| USUARIO | `demo@finantrack.com` | `Demo2026` |

Si la base ya tenía cuentas, movimientos, metas o presupuestos de antes de que existieran los usuarios,
al arrancar se le asignan al usuario de prueba para que no se pierdan.

## Validaciones
Todas las reglas están en `service/Validaciones.java` (para cambiar un límite sólo se cambia la constante).
El HTML también pone `maxlength`/`minlength`/`min`/`max` con los mismos valores.

| Campo | Regla |
|---|---|
| Descripción de movimiento | 3 a 40 caracteres, con letras |
| Nombre de cuenta | 3 a 25 caracteres, sin repetir |
| Nombre de categoría | 3 a 20 caracteres, sin repetir |
| Nombre de meta | 3 a 30 caracteres, sin repetir |
| Nombre completo | 3 a 60, sólo letras y espacios |
| Correo | formato válido, máximo 80, no repetido |
| Contraseña | 8 a 20, al menos una letra y un número, sin espacios |
| Montos | mayor a 0, 2 decimales; máximo según la moneda: MXN $1,000,000 · USD $55,000 · EUR €50,000 |
| Fecha de movimiento | no futura, no antes del año 2000 |
| Fecha límite de meta | posterior a hoy |
| Gastos y transferencias | no se permiten sin saldo suficiente (salvo cuentas de Crédito) |
| Abonos a metas | no pueden pasar del monto que falta |

Si un formulario manda texto donde va un número, se regresa a la misma página con un mensaje en rojo (`controller/ControllerGlobal`).

La primera vez (base vacía) se cargan datos de ejemplo para el usuario de prueba: 3 cuentas, 6 transacciones, 2 presupuestos y 1 meta.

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
├── model/        Entidades = tablas de MySQL (Usuario, Cuenta, Categoria, Transaccion, Presupuesto, MetaAhorro)
├── seguridad/    Encriptador (contraseñas), SesionInterceptor (login y roles), WebConfig
├── estructuras/  Nodo, ListaEnlazada, Pila, NodoAlerta, Cola
├── algoritmos/   Ordenamiento (burbuja) y BusquedaBinaria
└── tad/          GestorFinanzas (el TAD)
src/main/resources/
├── application.properties       Conexión a MySQL
├── templates/   Páginas HTML (una por pantalla) + fragments/plantilla.html (menú)
└── static/css/  estilos.css (colores de FinanTrack)
```

## Páginas
login · registro · perfil · admin ·
dashboard · cuentas · transacciones · nueva-transaccion ·
transferencias · categorias · presupuestos · metas

## Estructuras, algoritmos y TAD
| Qué | Clase | Dónde se usa |
|---|---|---|
| Lista enlazada | `estructuras/ListaEnlazada` | Historial de transacciones; saldos, totales y gasto del mes se calculan recorriéndola |
| Pila | `estructuras/Pila` | Transacciones eliminadas → botón **Deshacer eliminación** |
| Cola | `estructuras/Cola` | Alertas de presupuesto (80 % y 100 %) que se atienden en orden en el Inicio |
| Ordenamiento burbuja | `algoritmos/Ordenamiento` | Transacciones → **Ordenar por monto** |
| Búsqueda binaria | `algoritmos/BusquedaBinaria` | Transacciones → **Buscar por monto** |
| TAD | `tad/GestorFinanzas` | Une todo lo anterior; `TransaccionService` crea uno por usuario (con sus datos de MySQL) la primera vez que entra |
