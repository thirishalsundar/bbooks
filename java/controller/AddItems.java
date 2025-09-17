package controller;

import com.google.gson.Gson;
import models.Book;
import models.Profile;
import models.Transaction;
import services.BookServices;
import services.MailServices;
import services.ProfileServices;
import services.TransactionServices;
import utils.JsonParser;
import utils.Mailer;
import utils.Response;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.ResultSet;
import java.util.HashMap;

public class AddItems extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Gson gson = new Gson();
        String url = request.getRequestURI();
        String action = url.split("/")[3];

        try {

            switch (action) {
                case "transaction": {

                    String jsonStr = JsonParser.bufferToString(request.getReader());
                    HashMap<String, Object> reqBody = gson.fromJson(jsonStr, HashMap.class);


                    System.out.println(reqBody.get("bookId"));
                    int bookId = (int)(double)reqBody.get("bookId");
                    String userName = (String) reqBody.get("userName");
                    int amount = (int)(double)reqBody.get("amount");
                    String type = (String) reqBody.get("type");


                    Profile prf = ProfileServices.getProfile(userName);
                    if ( prf == null ) {
                        Response<String> resp = new Response<>(false, "User Not found", null );
                        response.getWriter().print( gson.toJson(resp) );
                        return;
                    }
                    Transaction transaction = TransactionServices.addTransaction(bookId, prf.getId(), amount, type);
                    if ( transaction == null ) {
                        Response<String> resp = new Response<>(false, "Unable to insert transaction", null );
                        response.getWriter().print( gson.toJson(resp) );
                        return;
                    }

                    Book bk = BookServices.updateBook(bookId, -1);
                    if ( bk == null ) {
                        Response<String> resp = new Response<>(false, "Unable to insert transaction", null );
                        response.getWriter().print( gson.toJson(resp) );
                        return;

                    }

                    HashMap<String, String> userDetails = new HashMap<>();

                    userDetails.put("userName", prf.getUsername());
                    userDetails.put("email", prf.getEmail());
                    userDetails.put("transactionId", Integer.toString(transaction.getId()));
                    userDetails.put("transactionDoneOn", transaction.getDone_on().toString().substring(0,10));
                    userDetails.put("bookName", bk.getName());
                    userDetails.put("cost", Integer.toString(amount));
                    userDetails.put("transType", transaction.getType());

                    Mailer.sendTransactionMail(userDetails);


                    Response<Transaction> resp = new Response<>(true, "Transaction inserted successfully", transaction);
                    response.getWriter().print(gson.toJson(resp));
                    return;
                }
                default: {

                    Response<String> resp = new Response<>(false,"Something went wrong", "No user exists");
                    response.getWriter().print(gson.toJson(resp));
                }

            }

        } catch ( Exception e ) {

            System.out.println(e);
            e.printStackTrace();
            Response<String> resp = new Response<>(false, "Internal server error", e.getMessage());
            response.getWriter().print(gson.toJson(resp));

        }
    }
}
