package controller;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;

import dev.samstevens.totp.secret.*;
import dev.samstevens.totp.time.*;
import dev.samstevens.totp.code.*;
import dev.samstevens.totp.qr.*;
import dev.samstevens.totp.util.*;
import models.Transaction;
import services.MailServices;
import services.TransactionServices;
import utils.Mailer;
import utils.Response;


public class TestController extends HttpServlet {

//    protected void doGet(HttpServletRequest request, HttpServletResponse response ) throws ServletException, IOException {
//
//        try {
//            TimeProvider timeProvider = new SystemTimeProvider();
//            CodeGenerator codeGenerator = new DefaultCodeGenerator();
//            CodeVerifier verifier = new DefaultCodeVerifier( codeGenerator, timeProvider );
//
//
//            SecretGenerator secretGenerator = new DefaultSecretGenerator();
//            String secret = "ZBM6B4HBU2TSJT4KDOM5ALHHXQYUG7M4";
//            String code = "135801";
//
//            boolean isDone = verifier.isValidCode( secret, code );
//
//
//            System.out.println(isDone);
//            QrData data = new QrData.Builder()
//                    .label("example@example.com")
//                    .secret(secret)
//                    .issuer("bbooks")
//                    .algorithm(HashingAlgorithm.SHA1)
//                    .digits(6)
//                    .period(30)
//                    .build();
//
//            QrGenerator generator = new ZxingPngQrGenerator();
//            byte[] imageData = generator.generate(data);
//            String mimeType = generator.getImageMimeType();
//            String imageUri = Utils.getDataUriForImage(imageData, mimeType);
//            request.setAttribute("imageUri", imageUri);
//            request.getRequestDispatcher("/pages/test-page.jsp").forward(request,response);
//
//        } catch ( Exception e ) {
//
//            response.getWriter().print(e.getMessage());
//        }
//
//    }


    protected void doGet(HttpServletRequest request, HttpServletResponse response ) throws ServletException, IOException {


        request.getRequestDispatcher("/pages/test-page.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response ) throws ServletException, IOException {

    }
}

