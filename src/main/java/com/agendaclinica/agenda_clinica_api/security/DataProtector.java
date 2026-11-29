package com.agendaclinica.agenda_clinica_api.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

@Slf4j
@Component
public class DataProtector {

    public static final String PREFIX = "v1:";
    private static final String DEFAULT_SECRET = "dev-only-change-me";
    private static final int IV_BYTES = 12;
    private static final int TAG_BITS = 128;

    private static volatile DataProtector instance;

    private final SecretKeySpec encryptionKey;
    private final SecretKeySpec hashKey;
    private final SecureRandom random = new SecureRandom();

    public DataProtector(@Value("${app.security.data-secret:dev-only-change-me}") String secret) {
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException("APP_DATA_SECRET não pode ser vazio.");
        }
        if (DEFAULT_SECRET.equals(secret)) {
            log.warn("APP_DATA_SECRET não definido: usando a chave padrão de desenvolvimento. Defina uma chave própria em produção.");
        }
        byte[] key = secret.getBytes(StandardCharsets.UTF_8);
        this.encryptionKey = new SecretKeySpec(hmac(key, "agenda:enc:v1"), "AES");
        this.hashKey = new SecretKeySpec(hmac(key, "agenda:hash:v1"), "HmacSHA256");
        instance = this;
    }

    public static DataProtector current() {
        DataProtector p = instance;
        if (p == null) throw new IllegalStateException("Proteção de dados ainda não inicializada.");
        return p;
    }

    public String encrypt(String plain) {
        try {
            byte[] iv = new byte[IV_BYTES];
            random.nextBytes(iv);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, encryptionKey, new GCMParameterSpec(TAG_BITS, iv));
            byte[] data = cipher.doFinal(plain.getBytes(StandardCharsets.UTF_8));
            byte[] out = new byte[iv.length + data.length];
            System.arraycopy(iv, 0, out, 0, iv.length);
            System.arraycopy(data, 0, out, iv.length, data.length);
            return PREFIX + Base64.getEncoder().encodeToString(out);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Falha ao proteger o dado.", e);
        }
    }

    public String decrypt(String stored) {
        if (!stored.startsWith(PREFIX)) return stored;
        try {
            byte[] in = Base64.getDecoder().decode(stored.substring(PREFIX.length()));
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, encryptionKey, new GCMParameterSpec(TAG_BITS, in, 0, IV_BYTES));
            return new String(cipher.doFinal(in, IV_BYTES, in.length - IV_BYTES), StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            throw new IllegalStateException("Não foi possível ler o dado protegido. Confira o APP_DATA_SECRET.", e);
        }
    }

    public String hash(String value) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(hashKey);
            return HexFormat.of().formatHex(mac.doFinal(value.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Falha ao calcular o hash.", e);
        }
    }

    public static String sha256(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Falha ao calcular o hash.", e);
        }
    }

    private static byte[] hmac(byte[] key, String message) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key, "HmacSHA256"));
            return mac.doFinal(message.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Falha ao derivar a chave.", e);
        }
    }
}
