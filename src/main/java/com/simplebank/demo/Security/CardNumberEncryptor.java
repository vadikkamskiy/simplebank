package com.simplebank.demo.Security;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class CardNumberEncryptor {

    private static final String ALGORITHM = "AES";

    private final String secret;

    public CardNumberEncryptor(@Value("${app.card.encryption-secret}") String secret) {
        if (secret.getBytes(StandardCharsets.UTF_8).length != 16) {
            throw new IllegalArgumentException("Card encryption secret must be 16 bytes for AES-128");
        }
        this.secret = secret;
    }

    public String encrypt(String value) {
        try {
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, key());
            return Base64.getEncoder().encodeToString(
                    cipher.doFinal(value.getBytes(StandardCharsets.UTF_8))
            );
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to encrypt card number", ex);
        }
    }

    private SecretKeySpec key() {
        return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), ALGORITHM);
    }
}
