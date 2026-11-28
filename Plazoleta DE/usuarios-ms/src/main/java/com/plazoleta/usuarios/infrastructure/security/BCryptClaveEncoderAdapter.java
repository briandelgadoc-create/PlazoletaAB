package com.plazoleta.usuarios.infrastructure.security;

import com.plazoleta.usuarios.domain.spi.ClaveEncoderPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class BCryptClaveEncoderAdapter implements ClaveEncoderPort {

    private final PasswordEncoder passwordEncoder;

    public BCryptClaveEncoderAdapter(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public String cifrar(String claveSinCifrar) {
        return passwordEncoder.encode(claveSinCifrar);
    }

    @Override
    public boolean coincide(String claveSinCifrar, String claveCifrada) {
        return passwordEncoder.matches(claveSinCifrar, claveCifrada);
    }
}
