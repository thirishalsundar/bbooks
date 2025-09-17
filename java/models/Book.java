package models;
import java.sql.*;


public class Book {

	int id;
	String name;
	String category;
	int rent_cost;
	int buy_cost;
	String description;
	String author;
	int no_instock;
	String book_stat;

	public String getImage_url() {
		return image_url;
	}

	public void setImage_url(String image_url) {
		this.image_url = image_url;
	}

	String image_url;

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public int getRent_cost() {
		return rent_cost;
	}

	public void setRent_cost(int rent_cost) {
		this.rent_cost = rent_cost;
	}

	public int getBuy_cost() {
		return buy_cost;
	}

	public void setBuy_cost(int buy_cost) {
		this.buy_cost = buy_cost;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getAuthor() {
		return author;
	}

	public int getNo_instock() {
		return no_instock;
	}

	public void setNo_instock(int no_instock) {
		this.no_instock = no_instock;
	}

	public void setAuthor(String author) {
		this.author = author;
	}



	public String getName() {
		return this.name;
	}

	@Override
	public String toString() {
		return "Book{" +
				"id=" + id +
				", name='" + name + '\'' +
				", category='" + category + '\'' +
				", rent_cost=" + rent_cost +
				", buy_cost=" + buy_cost +
				", description='" + description + '\'' +
				", author='" + author + '\'' +
				'}';
	}

	public String getBook_stat() {
		return book_stat;
	}

	public void setBook_stat(String book_stat) {
		this.book_stat = book_stat;
	}

	public Book(ResultSet cursor ) {
		try {
			if ( cursor.getString("id") != null ) {
				this.id = cursor.getInt("id");
			}
			if ( cursor.getString("name") != null ) {
				this.name = cursor.getString("name");
			}
			if ( cursor.getString("category") != null ) {
				this.category = cursor.getString("category");
			}
			if ( cursor.getString("rent_cost") != null ) {
				this.rent_cost = cursor.getInt("rent_cost");
			}
			if ( cursor.getString("buy_cost") != null ) {
				this.buy_cost = cursor.getInt("buy_cost");
			}
			if ( cursor.getString("description") != null ) {
				this.description = cursor.getString("description");
			}
			if ( cursor.getString("author") != null ) {
				this.author = cursor.getString("author");
			}
			if ( cursor.getString("no_instock") != null ) {
				this.no_instock = cursor.getInt("no_instock");
			}
			if ( cursor.getString("book_stat") != null ) {
				this.book_stat = cursor.getString("book_stat");
			}
			if ( cursor.getString("image_url") != null ) {
				this.image_url = cursor.getString("image_url");
			}

		} catch ( Exception e ) {
			System.out.println(e);
		}

		
	}

}
