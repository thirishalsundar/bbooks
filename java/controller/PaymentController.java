package controller;

import com.google.gson.Gson;
import models.Book;
import models.Profile;
import models.Transaction;
import models.User;
import services.*;
import utils.JsonParser;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import utils.Mailer;
import utils.Response;
import com.stripe.Stripe;
//import com.stripe.model.checkout.Session;
//import com.stripe.param.checkout.SessionCreateParams;

import com.stripe.model.*;
import com.stripe.model.checkout.*;
import com.stripe.param.checkout.*;

@WebServlet("/payment/*")
public class PaymentController extends HttpServlet {


    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Gson gson = new Gson();
        String url = request.getRequestURI();
        String action = url.split("/")[3];

        System.out.println(action);

//        Gson gson = new Gson();


        try {

            switch ( action ) {
                case "initiate": {
                    //    const reqBody = {
                    //                bookId, userName, amount, type: "RNTB",
                    //    }
                    String jsonStr = JsonParser.bufferToString(request.getReader());
                    HashMap<String, Object> reqBody = gson.fromJson(jsonStr, HashMap.class);


                    int bookId = (int)(double)reqBody.get("bookId");
                    String type = (String) reqBody.get("type");


                    HashMap<String, String> sessionDetails = StripeServices.createNewSession( bookId, type );
                    if (sessionDetails == null) {
                        Response<String> resp = new Response<>(false, "Cant create new session", "Something went wrong");
                        response.getWriter().print(gson.toJson(resp));
                    }
                    System.out.println(sessionDetails);

                    Cookie stripeSessionCookie = new Cookie("stripe-session", sessionDetails.get("session_id"));


                    response.addCookie(stripeSessionCookie);
                    HashMap<String, String> respBody = new HashMap<>();
                    respBody.put("redirect_url", sessionDetails.get("redirect_url"));
                    Response<HashMap<String, String>> resp = new Response<>(true, "Initiated session successfully", respBody);
//                    response.sendRedirect(session.getUrl());
                    response.getWriter().print(gson.toJson(resp));
                    return;
                }
                default: {

                    Response<String> resp = new Response<>(false, "No route found", "No route found" );
                    response.getWriter().print( gson.toJson(resp) );
                }
            }



        } catch ( Exception e ) {

            System.out.println("In payment controller POST");
            System.out.println(e);
            e.printStackTrace();
        }

    }




    protected void doGet( HttpServletRequest request, HttpServletResponse response ) throws ServletException, IOException {

        Gson gson = new Gson();
        String url = request.getRequestURI();
        String action = url.split("/")[3];

        try {

            switch (action ) {
                case "success": {
                    Cookie[] cookies = request.getCookies();
                    if ( cookies == null ) {
                        Response<String> resp = new Response<>(false, "Something went wrong", "cookies is null");
                        response.getWriter().print(gson.toJson(resp));
                        return;
                    }

                    String sessionId = null;
                    String userName = null;
                    for ( Cookie ck: cookies ) {

                        if ( ck.getName().equals("stripe-session") ) {
                            System.out.println(ck.getName() + " " + ck.getValue());
                            sessionId = ck.getValue();
                            ck.setValue("");
                            response.addCookie(ck);
                        }

                        if ( ck.getName().equals("user") ) {
                            userName = ck.getValue();
                        }
                    }


                    if ( sessionId == null || userName == null || sessionId == "" || userName == "" ) {
                        request.setAttribute("userName", userName);
                        request.getRequestDispatcher("/pages/expired_payment.jsp").forward(request, response);
                        return;
                    }

                    Profile currUser = ProfileServices.getProfile(userName);
                    if ( currUser == null ) {
                        Response<String> resp = new Response<>(false, "Something went wrong", "User not found");
                        response.getWriter().print(gson.toJson(resp));
                    }


                    HashMap<String, String> results = StripeServices.getInvoicedBook(sessionId);
                    if ( results == null ) {
                        Response<String> resp = new Response<>(false, "Something went wrong", "Unable to get invoiced book");
                        response.getWriter().print(gson.toJson(resp));
                        return;

                    }

                    int bookId = Integer.parseInt( results.get("bookId") );
                    String transactionType = results.get("transactionType");

                    Book transactedBook = BookServices.getBook(bookId);

                    Transaction newTransaction = TransactionServices.addTransaction(bookId, currUser.getId(), transactionType.equals("BUY") ? transactedBook.getBuy_cost() : transactedBook.getRent_cost(), transactionType);

                    if ( newTransaction == null ) {
                        Response<String> resp = new Response<>(false, "Transaction done but not inserted in table", "Something went wrong");
                        response.getWriter().print(gson.toJson(resp));
                        return;
                    }


                    Book bk = BookServices.updateBook(bookId, -1);
                    if ( bk == null ) {
                        Response<String> resp = new Response<>(false, "Unable to insert transaction", null );
                        response.getWriter().print( gson.toJson(resp) );
                        return;
                    }

                    HashMap<String, String> userDetails = new HashMap<>();

                    userDetails.put("userName", currUser.getUsername());
                    userDetails.put("email", currUser.getEmail());
                    userDetails.put("transactionId", Integer.toString(newTransaction.getId()));
                    userDetails.put("transactionDoneOn", newTransaction.getDone_on().toString().substring(0,10));
                    userDetails.put("bookName", bk.getName());
                    userDetails.put("cost", Integer.toString(transactionType.equals("RNTB") ? bk.getRent_cost(): bk.getBuy_cost() ));
                    userDetails.put("transType", newTransaction.getType() );

                    Mailer.sendTransactionMail(userDetails);


                    request.setAttribute("trans_state", "success");
                    request.setAttribute("transaction", newTransaction);
                    request.setAttribute("book", transactedBook);
                    request.setAttribute("user", currUser);


                    request.getRequestDispatcher("/pages/success_order.jsp").forward(request, response);

//                    results.remove("bookId");
//                    results.put("book", transactedBook.getName());
//
//                    Response<HashMap<String, String>> resp = new Response<>(true, "Book inserted", results);
//                    response.getWriter().print( gson.toJson(resp) );
                    System.out.println("Successful transaction");
                    return;
                }
                case "failed": {
                    Cookie[] cookies = request.getCookies();

                    for ( Cookie ck: cookies ) {

                        if ( ck.getName().equals("stripe-session") ) {
                            System.out.println(ck.getName() + " " + ck.getValue());
                            ck.setValue("");
                            response.addCookie(ck);
                        }
                    }

                    System.out.println("Failed transaction");
                    request.setAttribute("trans_state", "failed");
                    request.getRequestDispatcher("/pages/success_order.jsp").forward(request, response);
                    return;
                }
                default: {

                    Response<String> resp = new Response<>(false, "No route found", "No route found" );
                    response.getWriter().print( gson.toJson(resp) );
                }

            }
        } catch ( Exception e ) {

            System.out.println("In payment controller GET");
            System.out.println(e);
            e.printStackTrace();
        }
    }

}
