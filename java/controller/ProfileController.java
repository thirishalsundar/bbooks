package controller;

import com.google.gson.Gson;
import models.Book;
import models.Profile;
import models.Transaction;
import services.BookServices;
import services.ProfileServices;
import services.TransactionServices;
import utils.JsonParser;
import utils.Response;

import javax.servlet.ServletException;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;

public class ProfileController extends HttpServlet {

    protected void doPost( HttpServletRequest request, HttpServletResponse response ) throws ServletException, IOException {

        Gson gson = new Gson();
        String url = request.getRequestURI();
        String action = url.split("/")[3];

        System.out.println(url+" POST");

        try {

            switch ( action ) {

                case "create-profile": {


                    String jsonStr = JsonParser.bufferToString(request.getReader());
                    System.out.println(jsonStr);
                    HashMap<String, String> reqBody = gson.fromJson(jsonStr, HashMap.class);

                    String fName = reqBody.get("fName");
                    String lName = reqBody.get("lName");
                    String phone = reqBody.get("phone");
                    String email = reqBody.get("email");
                    String authType = reqBody.get("authType");
                    String userName = reqBody.get("userName");

                    Profile oldProfile = ProfileServices.getProfile(userName);
                    if ( oldProfile != null ) {
                        Response<String> resp = new Response<>(false, "Profile already exists", null);
                        response.getWriter().print(gson.toJson(resp));
                        return;
                    }

                    Profile newProfile = ProfileServices.addProfile(fName, lName, phone, email, authType, userName);
                    if ( newProfile == null ) {
                        Response<String> resp = new Response<>(false, "Something went wrong", null);
                        response.getWriter().print(gson.toJson(resp));
                        return;
                    }

                    Response<Profile> resp = new Response<>(true, "Inserted successfully", newProfile);
                    response.getWriter().print(gson.toJson(resp));
                    return;

                }
                default: {
                    Response<String> resp = new Response<>(false, "No route found", "No route found");
                    response.getWriter().print(gson.toJson(resp));
                    break;
                }
            }

        } catch ( Exception e ) {
            System.out.println(e);
            e.printStackTrace();
            Response<String> resp = new Response<>(false,"Something went wrong", "Internal server error");
            response.getWriter().print(gson.toJson(resp));
        }

    }
    protected void doGet( HttpServletRequest request, HttpServletResponse response ) throws ServletException, IOException {

        Gson gson = new Gson();
        String url = request.getRequestURI();

        String action = url.split("/")[3];

        System.out.println(url+" GET");


        try {
            switch ( action ) {

                case "view": {
                    String userName = request.getParameter("userName");
                    Profile prUser = ProfileServices.getProfile(userName);

                    if ( prUser == null ) {
                        request.getRequestDispatcher("/pages/error.html").forward(request, response);
                        return;
                    }

                    request.setAttribute("profile", prUser);

                    ArrayList<Transaction> transactions = TransactionServices.getTransactions(prUser.getId());
                    if ( transactions != null ) {
                        HashMap<Integer, Book> books = new HashMap<>();
                        for ( Transaction t: transactions ) {
                            books.put(t.getId(), BookServices.getBook(t.getBook_id()));
                        }

                        request.setAttribute("books", books);
                    }

                    HashMap<String, String> transactionEnum = new HashMap<>();

                    transactionEnum.put("RNTB", "Rented");
                    transactionEnum.put("RNTR", "Returned");
                    transactionEnum.put("BUY", "Bought");

                    request.setAttribute("transactions", transactions);
                    request.setAttribute("transTypes", transactionEnum);

                    Collections.sort(transactions, ( a, b ) -> { return b.getDone_on().compareTo(a.getDone_on()); } );

                    request.getRequestDispatcher("/pages/profile-page.jsp").forward(request, response);
                    return;
                }
                case "hasProfile": {
                    String userName = request.getParameter("userName");
                    Profile prUser = ProfileServices.getProfile(userName);

                    if ( prUser == null ) {
                        Response<String> resp = new Response<>(false,"No user exists", "No user exists");
                        response.getWriter().print(gson.toJson(resp));
                        return;
                    }

                    Cookie userCookie = new Cookie("user", prUser.getUsername());
                    userCookie.setPath("/bbooks");
                    response.addCookie(userCookie);

                    Response<Profile> resp = new Response<>( true, "Profile found", prUser);
                    response.getWriter().print(gson.toJson(resp));

                    break;
                }

                case "create-profile": {
                    request.getRequestDispatcher("/pages/createProfile.jsp").forward(request, response);
                    break;
                }

                default: {
                    Response<String> resp = new Response<>(false, "No route found", "No route found");
                    response.getWriter().print(gson.toJson(resp));
                    break;
                }
            }
        } catch ( Exception e ) {
            Response<String> resp = new Response<>(false,"Something went wrong", e.getMessage());
            response.getWriter().print(gson.toJson(resp));
        }

    }
}
