package controller;


import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;
import java.io.IOException;

import models.Profile;
import models.User;
import java.util.*;

import services.ProfileServices;
import utils.JsonParser;
import utils.OtpHelper;
import utils.PassHelper;
import utils.Crypto;
import com.google.gson.*;


public class Signup extends HttpServlet {


    String driverName = "org.postgresql.Driver";
    String dbAddress = "jdbc:postgresql://localhost:5432/dummydb";
    String dbUserName = "postgres";
    String dbPassword = "root";


    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        request.getRequestDispatcher("/pages/signup.jsp").forward(request, response);
    }



    protected void doPost(HttpServletRequest request, HttpServletResponse response ) throws ServletException, IOException {

        // String userName = request.getParameter("user_name");
        // String pass = request.getParameter("user_pass");

        System.out.println("got in signup post req");

        String jsonString = JsonParser.bufferToString(request.getReader());
        Gson gson = new Gson();

        HashMap<String, String> reqBody = gson.fromJson( jsonString, HashMap.class );


        String userName = Crypto.decrypt(reqBody.get("userName"));
        String password = Crypto.decrypt(reqBody.get("password"));
        String fname = Crypto.decrypt(reqBody.get("fname"));
        String lname = Crypto.decrypt(reqBody.get("lname"));
        String phone = Crypto.decrypt(reqBody.get("phone"));
        String email = Crypto.decrypt(reqBody.get("email"));

        System.out.println(reqBody);
        System.out.println(userName+" "+ password+" "+ fname +" "+ lname+" "+ phone+" "+ email);

        try {
            Class.forName(driverName);

            Connection postGres = DriverManager.getConnection(dbAddress, dbUserName, dbPassword);
            PreparedStatement st = postGres.prepareStatement("select * from \"user\" where userName='"+userName+"';");

            ResultSet results = st.executeQuery();

            ArrayList<User> users = new ArrayList<>();

            while ( results.next() ) {
                User item = new User(results);
                users.add( item );
            }

            if ( users.size() != 0 ) {
                response.getWriter().print("{ \"msg\": \"User already found\", \"ok\": false}");
                return;
            }


            byte[] npassword = PassHelper.hashPassword(password);
            String secret = OtpHelper.generateNewSecret();
            String qrCode = OtpHelper.generateImgUri(userName,secret);
            String insertString = "insert into \"user\"(userName, pwd, secret) values(?,?,?)";
            System.out.println(insertString);



            PreparedStatement ist = postGres.prepareStatement(insertString, Statement.RETURN_GENERATED_KEYS);


            ist.setString(1, userName);
            ist.setBytes(2, npassword);
            ist.setString(3, secret);
            // System.out.println( npassword );
            int rowsAffected = ist.executeUpdate();

            if ( rowsAffected != 1 ) {
                response.getWriter().print("{ \"msg\": \"Internal server error\", \"ok\": false}");
                return;
            }

            Profile newProfile = ProfileServices.addProfile(fname, lname, phone, email, "Mail", userName);
            if ( newProfile == null ) {
                PreparedStatement deleteUser = postGres.prepareStatement("delete from \"user\" where userName = '"+userName+"'");
                deleteUser.executeUpdate();
                response.getWriter().print("{ \"msg\": \"Internal server error\", \"ok\": false}");
                return;
            }

            response.getWriter().print("{ \"msg\": \"Signed up successfully\", \"ok\": true, \"qr_code\": \""+qrCode+"\", \"secret\": \""+secret+"\" }");

        } catch ( Exception e ) {
            System.out.println(e);
            response.getWriter().print("{ \"msg\": \"Internal server error\", \"ok\": false}");
        }

    }

}

