package controller;


import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;
import models.User;
import java.util.*;
import java.io.IOException;

import utils.PassHelper;
import utils.JsonParser;
import utils.Crypto;
import com.google.gson.*;


public class Login extends HttpServlet {


    String driverName = "org.postgresql.Driver";
    String dbAddress = "jdbc:postgresql://localhost:5432/dummydb";
    String dbUserName = "postgres";
    String dbPassword = "root";


    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        request.getRequestDispatcher("/pages/login.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response ) throws ServletException, IOException {

        String jsonString = JsonParser.bufferToString(request.getReader());
        Gson gson = new Gson();

        HashMap<String, String> reqBody = gson.fromJson( jsonString, HashMap.class );


        String userName = Crypto.decrypt(reqBody.get("userName"));
        String password = Crypto.decrypt(reqBody.get("password"));

        if ( userName.equals("") || password.equals("") ) {
            response.getWriter().print("{ \"msg\": \"No data in request\", \"ok\": false}");
        }

        try {
            Class.forName(driverName);

            Connection postGres = DriverManager.getConnection(dbAddress, dbUserName, dbPassword);
            PreparedStatement st = postGres.prepareStatement("select * from \"user\" where userName='"+userName+"' and type='cust'");

            ResultSet results = st.executeQuery();

            ArrayList<User> users = new ArrayList<>();

            while ( results.next() ) {
                User item = new User(results);
                users.add( item );
            }

            if ( users.size() != 1 ) {
                response.getWriter().print("{ \"msg\": \"No user found\", \"ok\": false}");
                return;
            }

            byte[] passFromDb = users.get(0).getPwd();

            if ( PassHelper.verifyPassword( passFromDb, password ) ) {
                response.getWriter().print("{ \"msg\": \"Logged in successfully\", \"ok\": true }");

            } else {
                response.getWriter().print("{ \"msg\": \"Wrong password\", \"ok\": false}");
            }


        } catch ( Exception e ) {
            System.out.println(e);
            response.getWriter().print("{ \"msg\": \"Internal server error\", \"ok\": false}");
        }

    }

}
