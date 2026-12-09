package mx.edu.utez.finantrack.service;

import java.time.LocalDate;
import java.util.regex.Pattern;

// Todas las reglas de validación en un solo lugar.
// Si la maestra pide cambiar un límite (ej. "máximo 10 caracteres"),
// sólo se cambia la constante de aquí y el maxlength del HTML.
// Cada método regresa null si el dato está bien, o el mensaje de error.
public class Validaciones {

    // ---- Límites de caracteres ----
    public static final int MAX_DESCRIPCION = 40;
    public static final int MAX_NOMBRE_CUENTA = 25;
    public static final int MAX_NOMBRE_CATEGORIA = 20;
    public static final int MAX_NOMBRE_META = 30;
    public static final int MAX_NOMBRE_COMPLETO = 60;
    public static final int MAX_CORREO = 80;
    public static final int MIN_TEXTO = 3;
    public static final int MIN_CONTRASENA = 8;
    public static final int MAX_CONTRASENA = 20;

    // ---- Límites de dinero (según la moneda del usuario) ----
    // Son más o menos lo mismo en las tres monedas (~1 millón de pesos),
    // un tope realista para las finanzas de una persona.
    public static final double MAXIMO_MXN = 1_000_000;
    public static final double MAXIMO_USD = 55_000;
    public static final double MAXIMO_EUR = 50_000;

    // Letras (con acentos y ñ), números, espacios y signos comunes. Sin < > { } etc.
    private static final Pattern TEXTO_PERMITIDO = Pattern.compile("^[\\p{L}0-9 .,()\\-/#&'\"]+$");
    // Sólo letras y espacios (para el nombre de una persona)
    private static final Pattern SOLO_LETRAS = Pattern.compile("^[\\p{L} ]+$");
    private static final Pattern TIENE_LETRA = Pattern.compile(".*\\p{L}.*");
    private static final Pattern CORREO = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)*\\.[a-zA-Z]{2,}$");

    private Validaciones() {
    }

    // Los mismos límites, pero con getters para que el HTML los lea como ${lim.descripcion}
    // y ponga el maxlength del input igual que aquí.
    public static class Limites {
        public int getDescripcion() { return MAX_DESCRIPCION; }
        public int getNombreCuenta() { return MAX_NOMBRE_CUENTA; }
        public int getNombreCategoria() { return MAX_NOMBRE_CATEGORIA; }
        public int getNombreMeta() { return MAX_NOMBRE_META; }
        public int getNombreCompleto() { return MAX_NOMBRE_COMPLETO; }
        public int getCorreo() { return MAX_CORREO; }
        public int getMinTexto() { return MIN_TEXTO; }
        public int getMinContrasena() { return MIN_CONTRASENA; }
        public int getMaxContrasena() { return MAX_CONTRASENA; }
    }

    // Texto obligatorio entre MIN_TEXTO y max caracteres, que tenga al menos una letra
    public static String texto(String valor, String campo, int max) {
        if (valor == null || valor.isBlank()) {
            return "Escribe " + campo + ".";
        }
        String limpio = valor.trim();
        if (limpio.length() < MIN_TEXTO) {
            return capitalizar(campo) + " debe tener al menos " + MIN_TEXTO + " caracteres.";
        }
        if (limpio.length() > max) {
            return capitalizar(campo) + " no puede tener más de " + max + " caracteres.";
        }
        if (!TIENE_LETRA.matcher(limpio).matches()) {
            return capitalizar(campo) + " debe contener letras, no sólo números.";
        }
        if (!TEXTO_PERMITIDO.matcher(limpio).matches()) {
            return capitalizar(campo) + " tiene caracteres no permitidos.";
        }
        return null;
    }

    public static String nombrePersona(String valor) {
        String error = texto(valor, "tu nombre completo", MAX_NOMBRE_COMPLETO);
        if (error != null) {
            return error;
        }
        if (!SOLO_LETRAS.matcher(valor.trim()).matches()) {
            return "El nombre sólo puede tener letras y espacios.";
        }
        return null;
    }

    public static String correo(String valor) {
        if (valor == null || valor.isBlank()) {
            return "Escribe tu correo electrónico.";
        }
        if (valor.trim().length() > MAX_CORREO) {
            return "El correo no puede tener más de " + MAX_CORREO + " caracteres.";
        }
        if (!CORREO.matcher(valor.trim()).matches()) {
            return "El correo no tiene un formato válido (ej. nombre@correo.com).";
        }
        return null;
    }

    // Entre 8 y 20 caracteres, con al menos una letra y un número
    public static String contrasena(String valor) {
        if (valor == null || valor.isEmpty()) {
            return "Escribe una contraseña.";
        }
        if (valor.length() < MIN_CONTRASENA || valor.length() > MAX_CONTRASENA) {
            return "La contraseña debe tener entre " + MIN_CONTRASENA + " y " + MAX_CONTRASENA + " caracteres.";
        }
        if (!TIENE_LETRA.matcher(valor).matches() || !valor.matches(".*\\d.*")) {
            return "La contraseña debe tener al menos una letra y un número.";
        }
        if (valor.contains(" ")) {
            return "La contraseña no puede tener espacios.";
        }
        return null;
    }

    // El máximo que se permite según la moneda (MXN si no se sabe)
    public static double montoMaximo(String moneda) {
        if ("USD".equals(moneda)) {
            return MAXIMO_USD;
        }
        if ("EUR".equals(moneda)) {
            return MAXIMO_EUR;
        }
        return MAXIMO_MXN;
    }

    // Monto mayor a 0, menor al máximo de su moneda y con máximo 2 decimales
    public static String monto(Double monto, String campo, String moneda) {
        double maximo = montoMaximo(moneda);
        if (monto == null || monto.isNaN()) {
            return "Escribe " + campo + ".";
        }
        if (monto <= 0) {
            return capitalizar(campo) + " debe ser mayor a 0.";
        }
        if (monto > maximo) {
            return capitalizar(campo) + " no puede ser mayor a $" + String.format("%,.2f", maximo)
                    + " " + (moneda == null ? "MXN" : moneda) + ".";
        }
        if (Math.abs(monto * 100 - Math.round(monto * 100)) > 0.000001) {
            return capitalizar(campo) + " sólo puede tener 2 decimales.";
        }
        return null;
    }

    // Para movimientos: no puede ser del futuro ni muy vieja
    public static String fechaMovimiento(LocalDate fecha) {
        if (fecha == null) {
            return "Selecciona una fecha.";
        }
        if (fecha.isAfter(LocalDate.now())) {
            return "La fecha no puede ser posterior a hoy.";
        }
        if (fecha.isBefore(LocalDate.of(2000, 1, 1))) {
            return "La fecha no puede ser anterior al año 2000.";
        }
        return null;
    }

    private static String capitalizar(String campo) {
        // "el monto" -> "El monto"
        return campo.substring(0, 1).toUpperCase() + campo.substring(1);
    }
}
