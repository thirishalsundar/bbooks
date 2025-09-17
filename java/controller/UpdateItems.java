package controller;

import com.google.gson.Gson;
import models.Book;
import models.Transaction;
import services.BookServices;
import services.TransactionServices;
import utils.Response;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class UpdateItems extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Gson gson = new Gson();
        String url = request.getRequestURI();
        String action = url.split("/")[3];


        try {

            switch (action) {
                case "transaction": {

                    int transactionId = Integer.parseInt(request.getParameter("transactionId"));
                    Transaction transaction = TransactionServices.getTransaction(transactionId);
                    if ( transaction == null || !transaction.getType().equals("RNTB") ) {
                        Response<String> resp = new Response<>(false, "Book is not rented for it to be returned", null);
                        response.getWriter().print(gson.toJson(resp));
                        return;
                    }

                    Transaction updatedTransaction = TransactionServices.updateTransaction(transactionId);
                    if ( updatedTransaction == null ) {
                        Response<String> resp = new Response<>(false, "Something went wrong", null);
                        response.getWriter().print(gson.toJson(resp));
                        return;
                    }
                    Book bk = BookServices.updateBook(transaction.getBook_id(), 1);
                    if ( bk == null ) {
                        Response<String> resp = new Response<>(false, "Unable to update transaction", null );
                        response.getWriter().print( gson.toJson(resp) );
                        return;

                    }

                    Response<Transaction> resp = new Response<>(true, "Transaction updated successfully", null);
                    response.getWriter().print(gson.toJson(resp));
                    return;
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
