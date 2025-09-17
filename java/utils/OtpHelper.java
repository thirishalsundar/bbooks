package utils;

import dev.samstevens.totp.secret.*;
import dev.samstevens.totp.time.*;
import dev.samstevens.totp.code.*;
import dev.samstevens.totp.qr.*;
import dev.samstevens.totp.util.*;


public class OtpHelper {

    public static String generateNewSecret() {

        SecretGenerator secretGenerator = new DefaultSecretGenerator();
        return secretGenerator.generate();

    }

    public static boolean verifyCode( String secret, String code ) {


        TimeProvider timeProvider = new SystemTimeProvider();
        CodeGenerator codeGenerator = new DefaultCodeGenerator();
        CodeVerifier verifier = new DefaultCodeVerifier( codeGenerator, timeProvider );

        return verifier.isValidCode(secret, code);

    }

    public static String generateImgUri( String userName, String secret ) {

        try {

            QrData data = new QrData.Builder()
                    .label(userName)
                    .secret(secret)
                    .issuer("bbooks")
                    .algorithm(HashingAlgorithm.SHA1)
                    .digits(6)
                    .period(30)
                    .build();

            QrGenerator generator = new ZxingPngQrGenerator();
            byte[] imageData = generator.generate(data);
            String mimeType = generator.getImageMimeType();
            return Utils.getDataUriForImage(imageData, mimeType);

        } catch ( Exception e ) {

            System.out.println(e);
            e.printStackTrace();
            return null;
        }

    }
}
