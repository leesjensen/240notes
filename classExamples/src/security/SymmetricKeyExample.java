package security;

import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

public class SymmetricKeyExample {
    private static final int GCM_IV_LENGTH = 12;       // bytes
    private static final int GCM_TAG_LENGTH = 128;     // bits

    public static void main(String[] args) throws Exception {
        SecretKey key = createKey();
        byte[] iv = createInitializationVector();

        String secretMessage = "toomanysecrets";

        var plainTextIn = new ByteArrayInputStream(secretMessage.getBytes(StandardCharsets.UTF_8));
        var cipherTextOut = new ByteArrayOutputStream();
        runEncryption(Cipher.ENCRYPT_MODE, plainTextIn, cipherTextOut, key, iv);

        var cipherTextIn = new ByteArrayInputStream(cipherTextOut.toByteArray());
        var plainTextOut = new ByteArrayOutputStream();
        runEncryption(Cipher.DECRYPT_MODE, cipherTextIn, plainTextOut, key, iv);

        String decryptedMessage = plainTextOut.toString(StandardCharsets.UTF_8);

        System.out.printf("%s == %s%n", secretMessage, decryptedMessage);
    }

    static SecretKey createKey() throws Exception {
        KeyGenerator keyGen = KeyGenerator.getInstance("AES");
        keyGen.init(256);
        return keyGen.generateKey();
    }

    static byte[] createInitializationVector() {
        byte[] iv = new byte[GCM_IV_LENGTH];
        new SecureRandom().nextBytes(iv);
        return iv;
    }

    static void runEncryption(int cipherMode, InputStream in, OutputStream out, SecretKey key, byte[] iv
    ) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        GCMParameterSpec parameters = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
        cipher.init(cipherMode, key, parameters);

        byte[] input = in.readAllBytes();
        byte[] output = cipher.doFinal(input);
        out.write(output);
    }
}