package com.plazoleta.plazoleta.infrastructure.configuration;

import com.plazoleta.plazoleta.domain.spi.PinGeneratorPort;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class PinGeneratorAdapter implements PinGeneratorPort {

    private final SecureRandom random = new SecureRandom();

    @Override
    public String generar() {
        return String.format("%06d", random.nextInt(1_000_000));
    }
}
