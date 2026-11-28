package com.plazoleta.usuarios.domain.spi;

public interface ClaveEncoderPort {
    String cifrar(String claveSinCifrar);
    boolean coincide(String claveSinCifrar, String claveCifrada);
}
