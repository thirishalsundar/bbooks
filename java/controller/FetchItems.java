package controller;


import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;
import models.Book;
import models.Profile;
import models.Transaction;
import services.*;
import java.util.*;
import java.io.IOException;

import utils.PassHelper;
import utils.JsonParser;
import utils.Crypto;
import utils.Response;
import com.google.gson.*; 


public class FetchItems extends HttpServlet {


	protected void doGet(HttpServletRequest request, HttpServletResponse response) {
		
		
		Gson gson = new Gson();
		String url = request.getRequestURI();
		String action = url.split("/")[3];
	
		int userId;
		
	
		try {
		
			switch( action ) {
				case "books": {

					String bookCategory = request.getParameter("type");
					String bookAuthor = request.getParameter("author");
					
					System.out.println(bookCategory+" "+bookAuthor);
					ArrayList<Book> books = BookServices.getBooks(bookCategory, bookAuthor);
					
					Response<ArrayList<Book>> resp1;
					if ( books != null ) {
						resp1 = new Response<>(true, "Successfully fetched books", books);
					} else {
						resp1 = new Response<>(false, "Something went wrong", books);
					}
					
					
					response.getWriter().print(gson.toJson(resp1));
					return;
				}
				case "transactions": {
					userId = Integer.parseInt(request.getParameter("user_id"));

					ArrayList<Transaction> transactions = TransactionServices.getTransactions(userId);

					Response<ArrayList<Transaction>> resp3 = new Response<>(true, "Successfully fetched transactions", transactions);

					response.getWriter().print(gson.toJson(resp3));
					return;
				}
			}
			
			
		} catch ( Exception e ) {
			System.out.println(e);
		}
		
	}
	

}
