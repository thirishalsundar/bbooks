package utils;


import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import javax.servlet.http.Cookie;
import java.util.Base64;


public class Crypto {
	
	
    static String key = "d8v+fpej3MXoB6M3znTmQQ==";
	public static String encrypt( String plainString ) {

        try {

            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key.getBytes(), "AES"));

            return Base64.getEncoder().encodeToString(cipher.doFinal(plainString.getBytes()));

        } catch ( Exception e ) {

            System.out.println("Error while encrypting cookie");
            System.out.println(e);
            e.printStackTrace();
            return "";
        }
    }


    public static String decrypt( String encryptedStr ) {

        try {

            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key.getBytes(), "AES"));

            byte[] decryptedBytes = cipher.doFinal(Base64.getDecoder().decode(encryptedStr));
            return new String(decryptedBytes);

        } catch ( Exception e ) {

            System.out.println("Error while encrypting cookie");
            System.out.println(e);
            e.printStackTrace();
            return "";
        }

    }

}
