package utils;

import java.security.SecureRandom;
import java.util.Arrays;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public class PassHelper {
	
	public static byte[] hashPassword( String passFromFe ) {
	
		try {
		
			String rand = "somesaltsomesaltsomesaltsomesalt";
			byte[] salt = rand.getBytes();
			
			
			MessageDigest md = MessageDigest.getInstance("SHA-512");
			md.update(salt);
			
			
			byte[] hashedPass = md.digest(passFromFe.getBytes(StandardCharsets.UTF_8));
			return hashedPass;
			// return new String(hashedPass, StandardCharsets.UTF_8);
		
		} catch ( Exception e ) {
			System.out.println(e);
			return null;
		}
		
		
	}
	
	public static boolean verifyPassword( byte[] hashedPass, String passFromFe ) {
	
		byte[] hashedFromFe = hashPassword(passFromFe);
		
		System.out.println(hashedFromFe+" "+hashedPass);
		return Arrays.equals(hashedPass, hashedFromFe);
		
	}
}
