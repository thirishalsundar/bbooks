package controller;

import com.google.gson.Gson;
import models.Book;
import models.Profile;
import models.Transaction;
import models.User;
import services.*;
import utils.Crypto;
import utils.JsonParser;
import utils.PassHelper;
import utils.Response;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;

public class AdminController extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response ) throws ServletException, IOException {

        Gson gson = new Gson();
        String url = request.getRequestURI();
        System.out.println(url);
        String[] septd = url.split("/");
        String action;
        if ( septd.length == 3 ) {
            action = "home";
        } else {
            action = url.split("/")[3];
        }

        try {

            switch (action) {
                case "home": {

                    if ( septd.length == 4 ) {
                        response.sendRedirect("/bbooks/admin/home/books");
                        return;
                    }

                    if ( septd[4].equals("books") ) {
                        ArrayList<Book> books = BookServices.getBooks(null, null);

                        Collections.sort( books, ( a, b ) -> a.getId() - b.getId() );
                        request.setAttribute("books", books);
                        request.getRequestDispatcher("/pages/admin.jsp").forward(request,response);
                        return;

                    }

                    if ( septd[4].equals("transactions") ) {
                        ArrayList<Transaction> transactions = TransactionServices.getAllTransactions();

                        HashMap<Integer, String> books = new HashMap<>();
                        HashMap<Integer, String> users = new HashMap<>();
                        HashMap<String, String> statMap = new HashMap<>();

                        statMap.put("RNTB", "Borrowed");
                        statMap.put("RNTR", "Returned");
                        statMap.put("BUY", "Bought");

                        for ( Transaction t: transactions ) {

                            books.put(t.getBook_id(), BookServices.getBook(t.getBook_id()).getName());
                            users.put(t.getUser_id(), ProfileServices.getProfile( t.getUser_id() ).getUsername() );

                        }

                        Collections.sort( transactions, ( a, b ) -> b.getDone_on().compareTo(a.getDone_on())   );
                        request.setAttribute("transactions", transactions);
                        request.setAttribute("books", books);
                        request.setAttribute("users", users);
                        request.setAttribute("statMap", statMap);
                        request.getRequestDispatcher("/pages/admin-transactions.jsp").forward(request,response);
                        return;

                    }
                    if ( septd[4].equals("users") ) {

                        ArrayList<Profile> users = ProfileServices.getAllProfiles();
                        if ( users == null ) {
                            Response<String> resp = new Response<>(false, "Error fetching users from db", "something went wrong");
                            response.getWriter().print(gson.toJson(resp));
                            return;
                        }
                        HashMap<String, Integer> totalNoOfTransactions = new HashMap<>();
                        HashMap<String, Integer> totalMoneySpent = new HashMap<>();


                        for ( Profile user: users ) {

                            totalNoOfTransactions.put(user.getUsername(), TransactionServices.getTransactionsCount( user.getId() ));
                            totalMoneySpent.put(user.getUsername(), TransactionServices.getMoneySpent(user.getId()));
                        }

                        request.setAttribute("users", users);
                        request.setAttribute("no_of_transacts", totalNoOfTransactions);
                        request.setAttribute("money_spent", totalMoneySpent);

                        request.getRequestDispatcher("/pages/admin-users.jsp").forward(request,response);
                        return;

                    }


                }
                case "login": {
                    request.getRequestDispatcher("/pages/admin-login.jsp").forward(request,response);
                    return;
                }

                case "user": {

                    String userName = request.getParameter("userName");
                    Profile prf = ProfileServices.getProfile(userName);
                    if ( prf == null ) {
                        request.getRequestDispatcher("/pages/error.html").forward(request, response);
                        return;
                    }

                    request.setAttribute("profile", prf);
                    ArrayList<Transaction> transactions = TransactionServices.getTransactions(prf.getId());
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

                    request.getRequestDispatcher("/pages/admin-profile.jsp").forward(request, response);
                    return;
                }

                case "book": {

                    int bookId = Integer.parseInt(request.getParameter("bookId"));
                    Book book = BookServices.getBook(bookId);

                    if ( book == null ) {
                        Response<Book> resp = new Response<>(false, "Book not found", null);
                        response.getWriter().print(gson.toJson(resp));
                        return;
                    }
                    Response<Book> resp = new Response<>( true, "Book fetched", book);
                    response.getWriter().print(gson.toJson(resp));
                    return;
                }
                case "check": {

                    String user = request.getHeader("user");
                    String token = request.getHeader("token");

                    if ( !Crypto.decrypt(token).equals(user)) {
                        Response<String> resp = new Response<>(false, "Token verification error", "Token and user doesnt match");
                        response.getWriter().print(gson.toJson(resp));
                        return;
                    }

                    Profile prf = ProfileServices.getProfile(user);
                    if ( prf == null ||  !prf.getType().equals("admn")) {

                        Response<String> resp = new Response<>(false, "User not found", "User not found");
                        response.getWriter().print(gson.toJson(resp));
                        return;
                    }

                    Response<Profile> resp = new Response<>(true, "This user has admin preveliges", prf);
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
            Response<String> resp = new Response<>(false,"Something went wrong", e.getMessage());
            response.getWriter().print(gson.toJson(resp));
        }

    }
    protected void doPost(HttpServletRequest request, HttpServletResponse response ) throws ServletException, IOException {

        Gson gson = new Gson();
        String url = request.getRequestURI();
        System.out.println(url);
        String action = url.split("/")[3];

        try {

            switch (action) {

                case "login": {

                    String jsonStr = JsonParser.bufferToString(request.getReader());
                    HashMap<String, String> userMap = gson.fromJson( jsonStr, HashMap.class);

                    String userName = Crypto.decrypt(userMap.get("userName"));
                    String password = Crypto.decrypt(userMap.get("password"));

                    System.out.println(userName+" "+password);

                    if ( userName.isEmpty() || password.isEmpty() ) {
                        response.getWriter().print("{ \"msg\": \"No data in request\", \"ok\": false}");
                    }

                    User userFromDb = UserServices.getUser(userName);
                    Profile prf = ProfileServices.getProfile(userName);
                    if ( userFromDb == null || prf == null || !prf.getType().equals("admn")) {

                        Response<String> resp = new Response<>(false, "User doesnt exists", "User doesnt exists");
                        response.getWriter().print(gson.toJson(resp));
                        return;
                    }

                    boolean isAuthenticated = PassHelper.verifyPassword(userFromDb.getPwd(), password);
                    if ( !isAuthenticated ) {
                        Response<String> resp = new Response<>(false, "Wrong password", null);
                        response.getWriter().print(gson.toJson(resp));
                        return;
                    }

                    Response<String> resp = new Response<>(true, "Logged in successfully", Crypto.encrypt(userName));
                    response.getWriter().print(gson.toJson(resp));
                    return;
                }

                case "add": {

                    String jsonStr = JsonParser.bufferToString(request.getReader());
                    HashMap<String, String> reqBody = gson.fromJson(jsonStr, HashMap.class);
                    System.out.println(reqBody);

                    String name = reqBody.get("name");
                    String category = reqBody.get("category");
                    int rentCost = (int)Double.parseDouble(reqBody.get("rentCost"));
                    int buyCost = (int)Double.parseDouble(reqBody.get("buyCost"));
                    String description = reqBody.get("description");
                    String author = reqBody.get("author");
                    int instock = (int)Double.parseDouble(reqBody.get("instock"));
                    String imageUrl = reqBody.get("image");


                    Book newBook = BookServices.insertBook(name, category, rentCost, buyCost, description, author, instock, imageUrl );
                    if ( newBook == null ) {
                        Response<Book> resp = new Response<>(false, "Error while inserting book", null);
                        response.getWriter().print(gson.toJson(resp));
                        return;
                    }

                    boolean res = StripeServices.insertNewProduct( newBook );

                    if ( !res ) {
                        Response<Book> resp = new Response<>(true, "Book inserted successfully. But stripe addition failed.", newBook );
                        response.getWriter().print(gson.toJson(resp));
                        return;
                    }

                    Response<Book> resp = new Response<>(true, "Book inserted successfully", newBook );
                    response.getWriter().print(gson.toJson(resp));
                    return;
                }

                case "update": {
                    int bookId = Integer.parseInt(request.getParameter("bookId"));
                    String jsonStr = JsonParser.bufferToString(request.getReader());
                    HashMap<String, String> reqBody = gson.fromJson(jsonStr, HashMap.class);
                    System.out.println(reqBody);
                    int newCount = (int)Double.parseDouble(reqBody.get("noInstock"));
                    int buyCost = (int)Double.parseDouble(reqBody.get("buyCost"));
                    int rentCost = (int)Double.parseDouble(reqBody.get("rentCost"));

                    boolean updateRent = StripeServices.updatePrice(bookId, "RNTB", rentCost);
                    if ( !updateRent ) {
                        Response<String> resp = new Response<>(false, "Book update failed on stripe updation rent", null);
                        response.getWriter().print(gson.toJson(resp));
                        return;
                    }
                    boolean updateBuy = StripeServices.updatePrice(bookId, "BUY", buyCost);
                    if ( !updateBuy ) {
                        Response<String> resp = new Response<>(false, "Book update failed on stripe updation buy", null);
                        response.getWriter().print(gson.toJson(resp));
                        return;
                    }

                    Book updatedBook = BookServices.updateBook( bookId, newCount, buyCost, rentCost );

                    if ( updatedBook == null ) {

                        Response<String> resp = new Response<>(false, "Book update failed", null);
                        response.getWriter().print(gson.toJson(resp));
                        return;
                    }

                    Response<Book> resp = new Response<>(true, "Book updated successfully", updatedBook);
                    response.getWriter().print(gson.toJson(resp));
                    return;
                }

                default: {
                    Response<String> resp = new Response<>(false, "No route found", "No route found");
                    response.getWriter().print(gson.toJson(resp));
                    break;
                }
            }

        } catch (Exception e) {

            System.out.println(e);
            e.printStackTrace();
            Response<String> resp = new Response<>(false,"Something went wrong", e.getMessage());
            response.getWriter().print(gson.toJson(resp));
        }

    }

}
