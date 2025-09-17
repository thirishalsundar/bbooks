package controller;


import javax.servlet.http.*;
import models.Book;
import models.Profile;
import models.Transaction;
import services.*;
import java.util.*;
import utils.Response;
import com.google.gson.*; 


public class GetItems extends HttpServlet {


	protected void doGet(HttpServletRequest request, HttpServletResponse response) {
		
		
		Gson gson = new Gson();
		String url = request.getRequestURI();
		String action = url.split("/")[2];
	
		int userId;
		
	
		try {
		
			switch( action ) {
				case "book": {

					int bookId = Integer.parseInt(request.getParameter("id"));

					// System.out.println(bookCategory+" "+bookAuthor);
					Book book = BookServices.getBook(bookId);
					request.setAttribute("book", book);
					ArrayList<Book> cat_books = BookServices.getBooks(book.getCategory(), null);
					request.setAttribute("category_books", cat_books);
					System.out.println(cat_books.size());
					request.getRequestDispatcher("pages/book-page.jsp").forward(request, response);
					break;

				}
				case "transaction": {
					String userName = request.getParameter("userName");

					Profile profile = ProfileServices.getProfile(userName);

					if (profile == null) {
						Response<Profile> resp = new Response<>(false, "Unable to create profile", null);
						response.getWriter().print(gson.toJson(resp));
						return;
					}

					ArrayList<Transaction> transactions = TransactionServices.getTransactions(profile.getId());

					Response<ArrayList<Transaction>> resp2 = new Response<>(true, "Successfully fetched activities", transactions);

					response.getWriter().print(gson.toJson(resp2));
					return;
				}
				default: {
					request.getRequestDispatcher("/pages/error.html").forward(request,response);
				}
			}
			
			
		} catch ( Exception e ) {
			System.out.println(e);
		}
		
	}
	

}
