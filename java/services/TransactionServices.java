package services;

import java.text.SimpleDateFormat;
import java.util.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.Date;

import models.*;

import javax.xml.transform.Result;

public class TransactionServices {

	static String driverName = "org.postgresql.Driver";
	static String dbAddress = "jdbc:postgresql://localhost:5432/dummydb";
	static String dbUserName = "postgres";
	static String dbPassword = "root";


	public static Transaction getTransaction(int transactionId) {

		try {

			Class.forName(driverName);
			Connection postGres = DriverManager.getConnection(dbAddress, dbUserName, dbPassword);

			String qString = "select * from transactions where id = "+transactionId;

			PreparedStatement st = postGres.prepareStatement(qString);

			ResultSet results = st.executeQuery();

			ArrayList<Transaction> transactions = new ArrayList<>();

			while (results.next()){
				Transaction item = new Transaction(results);
				transactions.add(item);
			}

			if ( transactions.size() != 1 ) {
				return null;
			}

			return transactions.get(0);


		} catch ( Exception e ){

			System.out.println(e);
			e.printStackTrace();
			return null;
		}

	}

	public static ArrayList<Transaction> getTransactions(int userId) {

		try {

			Class.forName(driverName);
			Connection postGres = DriverManager.getConnection(dbAddress, dbUserName, dbPassword);
			String qString = "select * from transactions where user_id="+userId;

			PreparedStatement st = postGres.prepareStatement(qString);

			ResultSet results = st.executeQuery();

			ArrayList<Transaction> transactions = new ArrayList<>();

			while ( results.next() ) {
				Transaction item = new Transaction(results);
				transactions.add(item);
			}

			return transactions;

		} catch ( Exception e ) {

			System.out.println(e);
			e.printStackTrace();
			return null;
		}
	}


	public static ArrayList<Transaction> getPendingTransactions() {

		Date nowDate = new Date();
		Calendar cal = Calendar.getInstance();
		cal.setTime(nowDate);
		cal.set(Calendar.HOUR_OF_DAY, 0);
		cal.set(Calendar.MINUTE, 0);
		cal.set(Calendar.SECOND, 0);
		cal.set(Calendar.MILLISECOND, 0);
		cal.add(Calendar.DAY_OF_WEEK, -6);

		SimpleDateFormat fm = new SimpleDateFormat("yyyy-MM-dd");
		String thresDate = fm.format(cal.getTime());

		try {

			Class.forName(driverName);
			Connection postGres = DriverManager.getConnection(dbAddress, dbUserName, dbPassword);
			String qString = "select * from transactions where type='RNTB' and done_on::date <= date '"+thresDate+"';";

			PreparedStatement st = postGres.prepareStatement(qString);

			ResultSet results = st.executeQuery();
			ArrayList<Transaction> transactions = new ArrayList<>();
			while (results.next()) {
				Transaction item = new Transaction(results);
				transactions.add(item);
			}

			return transactions;
		} catch ( Exception e ) {
			System.out.println(e);
			e.printStackTrace();
			return null;
		}

	}

	public static int getMoneySpent( int user_id ) {

		try {

			Class.forName(driverName);
			Connection postGres = DriverManager.getConnection(dbAddress, dbUserName, dbPassword);

			String qString = "select SUM(amount) as sumVal from transactions where user_id=?;";

			PreparedStatement st = postGres.prepareStatement(qString);
			st.setInt(1, user_id);

			ResultSet results = st.executeQuery();

			int summation = -1;
			if ( results.next() ) {
				summation = results.getInt("sumVal");
			}

			if ( summation == -1 ) {

				return 0;
			}

			return summation;



		} catch ( Exception e ) {

			System.out.println(e);
			e.printStackTrace();
			return 0;
		}
	}

	public static int getTransactionsCount( int user_id ) {

		try {

			Class.forName(driverName);
			Connection postGres = DriverManager.getConnection(dbAddress, dbUserName, dbPassword);

			String qString = "select COUNT(*) as count from transactions where user_id=?;";

			PreparedStatement st = postGres.prepareStatement(qString);
			st.setInt(1, user_id);

			ResultSet results = st.executeQuery();

			int rowsCount = -1;
			if ( results.next() ) {
				rowsCount = results.getInt("count");
			}

			if ( rowsCount == -1 ) {

				return 0;
			}

			return rowsCount;



		} catch ( Exception e ) {

			System.out.println(e);
			e.printStackTrace();
			return 0;
		}
	}

	public static ArrayList<Transaction> getAllTransactions() {
		try {

			Class.forName(driverName);
			Connection postGres = DriverManager.getConnection(dbAddress, dbUserName, dbPassword);
			String qString = "select * from transactions;";

			PreparedStatement st = postGres.prepareStatement(qString);

			ResultSet results = st.executeQuery();

			ArrayList<Transaction> transactions = new ArrayList<>();

			while ( results.next() ) {
				Transaction item = new Transaction(results);
				transactions.add(item);
			}

			return transactions;

		} catch ( Exception e ) {

			System.out.println(e);
			e.printStackTrace();
			return null;
		}

	}

	public static Transaction addTransaction( int bookId, int userId, int amount, String type ) {

		try {

			Class.forName(driverName);
			Connection postGres = DriverManager.getConnection(dbAddress, dbUserName, dbPassword);
			String qString = "insert into transactions(book_id, user_id, done_on, amount, type) values(?,?,now(),?,?)";

			PreparedStatement st = postGres.prepareStatement(qString, Statement.RETURN_GENERATED_KEYS);

			st.setInt(1, bookId);
			st.setInt(2, userId);
			st.setInt(3, amount);
			st.setString(4, type);

			int rowsAffected = st.executeUpdate();

			if ( rowsAffected != 1 ) {
				return null;
			}

			ResultSet results = st.getGeneratedKeys();

			ArrayList<Transaction> transactions = new ArrayList<>();
			while (results.next()) {
				Transaction item = new Transaction(results);
				transactions.add(item);
			}

			return transactions.get(0);


		} catch ( Exception e ) {

			System.out.println(e);
			e.printStackTrace();
			return null;
		}

	}

	public static Transaction updateTransaction( int transactionId ) {

		try {

			Class.forName(driverName);
			Connection postGres = DriverManager.getConnection(dbAddress, dbUserName, dbPassword);
			String qString = "update transactions set type='RNTR' where id="+transactionId;

			PreparedStatement st = postGres.prepareStatement(qString, Statement.RETURN_GENERATED_KEYS);

			int rowsAffected = st.executeUpdate();

			if ( rowsAffected != 1 ) {
				return null;
			}

			ResultSet results = st.getGeneratedKeys();

			ArrayList<Transaction> transactions = new ArrayList<>();
			while (results.next()) {
				Transaction item = new Transaction(results);
				transactions.add(item);
			}

			return transactions.get(0);


		} catch ( Exception e ) {

			System.out.println(e);
			e.printStackTrace();
			return null;
		}


	}



}
