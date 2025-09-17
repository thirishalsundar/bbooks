package controller;

import com.google.gson.Gson;
import models.User;
import services.UserServices;
import utils.Crypto;
import utils.OtpHelper;
import utils.Response;

import javax.servlet.ServletException;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;

public class OtpController extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response ) throws ServletException, IOException {

        Gson gson = new Gson();
        try {

            String userName = request.getParameter("userName");
            String otp = request.getParameter("otp");

            if (otp.isEmpty() || userName.isEmpty() || otp.length() != 6) {

                Response<String> resp = new Response<>(false, "No valid data in request", null );
                response.getWriter().print(gson.toJson(resp));
                return;
            }

            User user = UserServices.getUser(userName);

            if ( user == null ) {
                Response<String> resp = new Response<>(false, "User not found", null );
                response.getWriter().print(gson.toJson(resp));
                return;
            }

            Cookie userCookie = new Cookie("user", userName);
            response.addCookie(userCookie);

            boolean isValid = OtpHelper.verifyCode( user.getSecret(), otp );

            if ( !isValid ) {

                Response<String> resp = new Response<>(false, "The code you have entered is invalid", null );
                response.getWriter().print(gson.toJson(resp));
                return;
            }

            String token = Crypto.encrypt(userName);
            response.getWriter().print("{ \"msg\": \"Logged in successfully\", \"ok\": true, \"token\": \""+token+"\"}");

        } catch ( Exception e ) {

            System.out.println(e);
            e.printStackTrace();
            Response<String> resp = new Response<>(false,"Something went wrong", "Internal server error");
            response.getWriter().print(gson.toJson(resp));

        }


    }

}
