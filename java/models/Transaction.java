package models;
import java.sql.*;


public class Transaction {
	// type - RNTB RNTR BUY
	int id;
	int book_id;
 	int user_id;
 	Timestamp done_on;
 	int amount;
	String type;

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public int getBook_id() {
		return book_id;
	}

	public void setBook_id(int book_id) {
		this.book_id = book_id;
	}

	public int getUser_id() {
		return user_id;
	}

	public void setUser_id(int user_id) {
		this.user_id = user_id;
	}

	public Timestamp getDone_on() {
		return done_on;
	}

	public void setDone_on(Timestamp done_on) {
		this.done_on = done_on;
	}

	public int getAmount() {
		return amount;
	}

	public void setAmount(int amount) {
		this.amount = amount;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public Transaction(ResultSet cursor ) {
	
	
		try {
			if ( cursor.getString("id") != null ) {
				this.id = cursor.getInt("id");
			}
			if ( cursor.getString("book_id") != null ) {
				this.book_id = cursor.getInt("book_id");
			}
			if ( cursor.getString("user_id") != null ) {
				this.user_id = cursor.getInt("user_id");
			}
			if ( cursor.getString("done_on") != null ) {
				this.done_on = cursor.getTimestamp("done_on");
			}
			if ( cursor.getString("amount") != null ) {
				this.amount = cursor.getInt("amount");
			}
			if ( cursor.getString("type") != null ) {
				this.type = cursor.getString("type");
			}
			
		
		} catch ( Exception e ) {
			System.out.println(e);
		}

		
	}

}
