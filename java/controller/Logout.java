package controller;

import com.google.gson.Gson;
import utils.Response;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class Logout extends HttpServlet {


    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {

        Gson gson = new Gson();
        try {

            Cookie emptyUser = new Cookie("user", "");
            response.addCookie(emptyUser);

            Response<String> resp = new Response<>(true, "Logged out successfully", null);
            response.getWriter().print(gson.toJson(resp));

        } catch ( Exception e ) {
            System.out.println("Logout controller");
            System.out.println(e);
            e.printStackTrace();
            Response<String> resp = new Response<>(false, "Something went wrong", null);
            response.getWriter().print(gson.toJson(resp));
        }
    }

}
