package com.curso.pv.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collection;
import java.util.List;

/**
 * Codificador endurecido con BCrypt (mitigacion V-03 / CWE-256).
 * Reemplaza el almacenamiento y comparacion en texto plano por hashes con salt aleatorio.
 */
public class CodificadorEnClaro implements PasswordEncoder {

    private static final BCryptPasswordEncoder BCRYPT = new BCryptPasswordEncoder(12);

    @Override
    public String encode(CharSequence passwordBruto) {
        if (passwordBruto == null) {
            return null;
        }
        return BCRYPT.encode(passwordBruto);
    }

    @Override
    public boolean matches(CharSequence passwordBruto, String passwordAlmacenado) {
        if (passwordBruto == null || passwordAlmacenado == null || !passwordAlmacenado.startsWith("$2")) {
            return false;
        }
        return BCRYPT.matches(passwordBruto, passwordAlmacenado);
    }

    public static String hash(String passwordBruto) {
        if (passwordBruto == null || passwordBruto.isBlank()) {
            return passwordBruto;
        }
        if (passwordBruto.startsWith("$2a$") || passwordBruto.startsWith("$2b$") || passwordBruto.startsWith("$2y$")) {
            return passwordBruto;
        }
        return BCRYPT.encode(passwordBruto);
    }

    public static Collection<GrantedAuthority> autoridadesDe(String rol) {
        return List.of(new SimpleGrantedAuthority("ROL_" + rol));
    }
}
