package utils;

import java.io.BufferedReader;
import java.io.IOException;

public class JsonParser {
	
	public static String bufferToString( BufferedReader bfr ) {
		
		try {
			String line;
			StringBuilder json = new StringBuilder();

			while ( (line = bfr.readLine()) != null ) {
				json.append(line);
			}
			
			return json.toString();
			
		} catch ( IOException e ) {
			System.out.println("Error while parsing json");
			e.printStackTrace();
			return null;
		}
	}


}
