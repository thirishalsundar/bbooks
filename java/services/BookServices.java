package services;

import java.util.*;
import java.sql.*;
import models.Book;

public class BookServices {

	static String driverName = "org.postgresql.Driver";
    static String dbAddress = "jdbc:postgresql://localhost:5432/dummydb";
    static String dbUserName = "postgres";
    static String dbPassword = "root";
    
    
    public static Book getBook( int bookId ) {
    
    	try {
			
			Class.forName(driverName);
            
            Connection postGres = DriverManager.getConnection(dbAddress, dbUserName, dbPassword);
            String qString = "select * from \"book\" where id="+bookId;
            
            
            PreparedStatement st = postGres.prepareStatement(qString);

            ResultSet results = st.executeQuery();
            
            ArrayList<Book> books = new ArrayList<>();
            
            while ( results.next() ) {
            	Book item = new Book(results);
            	books.add( item );
            }
            
            
            if ( books.size() != 1 ) {
            	return null;
            }
            
            return books.get(0);
            
            
		} catch ( Exception e ) {
			System.out.println(e);
			return null;
		}
    }

	public static ArrayList<Book> getBooks(String type, String author) {
		
		try {
			
			Class.forName(driverName);
            
            Connection postGres = DriverManager.getConnection(dbAddress, dbUserName, dbPassword);
            String qString = "select * from \"book\"";
            
            if ( type != null && author != null ) {
            	qString = "select * from \"book\" where category='"+type+"' and author='"+author+"';";
            } else if ( type == null && author != null ) {
            	qString = "select * from \"book\" where author='"+author+"';";
            } else if ( type != null && author == null ) {
            	qString = "select * from \"book\" where category='"+type+"';";
            }
            
            
            PreparedStatement st = postGres.prepareStatement(qString);

            ResultSet results = st.executeQuery();
            
            ArrayList<Book> books = new ArrayList<>();
            
            while ( results.next() ) {
            	Book item = new Book(results);
            	books.add( item );
            }
            
            return books;
            
            
		} catch ( Exception e ) {
			System.out.println(e);
			return null;
		}
		
	}

    public static Book updateBook( int bookId, int count, int buyCost, int rentCost ) {

        try {

            Class.forName(driverName);

            Connection postGres = DriverManager.getConnection(dbAddress, dbUserName, dbPassword );
            String qString = "update book set no_instock=?, buy_cost=?, rent_cost=? where id = ?;";

            PreparedStatement st = postGres.prepareStatement(qString, Statement.RETURN_GENERATED_KEYS);
            st.setInt(1, count);
            st.setInt(2, buyCost);
            st.setInt(3, rentCost);
            st.setInt(4, bookId);

            int rowsAffected = st.executeUpdate();
            if ( rowsAffected != 1 ) {
                return null;
            }

            ResultSet results = st.getGeneratedKeys();
            ArrayList<Book> books = new ArrayList<>();
            while ( results.next() ) {
                Book item = new Book(results);
                books.add(item);
            }

            return books.get(0);


        } catch ( Exception e ) {
            System.out.println(e);
            e.printStackTrace();
            return null;

        }
    }

    public static Book insertBook(String name, String category, int rentCost, int buyCost, String desciption, String author, int instock, String image ) {

        try {
            Class.forName(driverName);

            Connection postGres = DriverManager.getConnection(dbAddress, dbUserName, dbPassword );
            String qString = "insert into book(name, category, rent_cost, buy_cost, description, author, no_instock, image_url) values(?,?,?,?,?,?,?,?)";

            PreparedStatement st = postGres.prepareStatement(qString, Statement.RETURN_GENERATED_KEYS);
            st.setString(1, name);
            st.setString(2, category);
            st.setInt(3, rentCost);
            st.setInt(4, buyCost);
            st.setString(5, desciption);
            st.setString(6, author);
            st.setInt(7, instock);
            st.setString(8, image);

            int rowsAffected = st.executeUpdate();
            if ( rowsAffected != 1 ) {
                return null;
            }

            ArrayList<Book> books = new ArrayList<>();
            ResultSet results = st.getGeneratedKeys();


            while (results.next()) {
                Book item = new Book(results);
                System.out.println(item);
                books.add(item);
            }

            if ( books.size() != 1 ) {
                return null;
            }


            return books.get(0);

        } catch ( Exception e ) {

            System.out.println(e);
            e.printStackTrace();
            return null;
        }
    }

    public static Book updateBook( int bookId, int count ) {

        try {
            Class.forName(driverName);

            Connection postGres = DriverManager.getConnection(dbAddress, dbUserName, dbPassword );
            String qString = "update book set no_instock=no_instock+"+count+" where id="+bookId;

            PreparedStatement st = postGres.prepareStatement(qString, Statement.RETURN_GENERATED_KEYS);

            int rowsAffected = st.executeUpdate();
            if ( rowsAffected != 1 ) {
                return null;
            }

            ResultSet results = st.getGeneratedKeys();
            ArrayList<Book> books = new ArrayList<>();

            while (results.next()) {
                Book item = new Book(results);
                books.add(item);
            }

            if ( books.size() != 1 ) {
                return  null;
            }

            return books.get(0);


        } catch ( Exception e ) {
            System.out.println(e);
            e.printStackTrace();
            return null;

        }
    }
}
