package com.example.datalinks;

import java.security.SecureRandom;

public class RandomIDGenerator {
    public static String generateRandomString(int length){
        String chars="ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        SecureRandom secureRandom=new SecureRandom();
        StringBuilder stringBuilder=new StringBuilder(length);
        for(int i=0;i<length;i++){
            int index = secureRandom.nextInt(chars.length());
            stringBuilder.append(chars.charAt(index));
        }
        return stringBuilder.toString();
    }
}
