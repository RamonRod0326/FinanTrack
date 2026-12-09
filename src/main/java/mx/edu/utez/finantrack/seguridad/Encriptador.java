package mx.edu.utez.finantrack.seguridad;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

// Encripta contraseñas con PBKDF2 (viene incluido en Java, no necesita librerías).
// Cómo se guarda:  "sal:hash"  (los dos en Base64)
//   - la sal es un valor aleatorio distinto para cada usuario, así dos personas con
//     la misma contraseña no tienen el mismo hash
//   - el hash se calcula 120,000 veces para que adivinarlo por fuerza bruta sea muy lento
// No se puede "desencriptar": para revisar un login se vuelve a calcular y se compara.
public class Encriptador {

    private static final int VUELTAS = 120_000;
    private static final int BITS = 256;

    private Encriptador() {
    }

    public static String encriptar(String contrasena) {
        byte[] sal = new byte[16];
        new SecureRandom().nextBytes(sal);
        byte[] hash = calcular(contrasena, sal);
        return Base64.getEncoder().encodeToString(sal) + ":" + Base64.getEncoder().encodeToString(hash);
    }

    public static boolean coincide(String contrasena, String guardado) {
        if (contrasena == null || guardado == null || !guardado.contains(":")) {
            return false;
        }
        String[] partes = guardado.split(":");
        byte[] sal = Base64.getDecoder().decode(partes[0]);
        byte[] esperado = Base64.getDecoder().decode(partes[1]);
        // isEqual compara en tiempo constante (no da pistas por lo que tarda)
        return MessageDigest.isEqual(esperado, calcular(contrasena, sal));
    }

    private static byte[] calcular(String contrasena, byte[] sal) {
        try {
            PBEKeySpec spec = new PBEKeySpec(contrasena.toCharArray(), sal, VUELTAS, BITS);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo encriptar la contraseña", e);
        }
    }
}
