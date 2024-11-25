package com.pinpype.batman.helpers.generator;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

import org.springframework.stereotype.Component;

@Component
public class TokenGenerator {

    public String generateToken(String extra) {
        try {
            byte[] salt = generateSalt();
            String input = extra + System.nanoTime() + Base64.getEncoder().encodeToString(salt);
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            // Generate the hash bytes
            byte[] hashBytes = digest.digest(input.getBytes());

            return "Pinpype_" + Base64.getUrlEncoder().withoutPadding().encodeToString(hashBytes);
            
        } catch (NoSuchAlgorithmException e) {
            return "";
        }
    }

    // Method to generate a random salt
    private static byte[] generateSalt() {
        byte[] salt = new byte[16];
        SecureRandom secureRandom = new SecureRandom();
        secureRandom.nextBytes(salt);
        return salt;
    }
}
