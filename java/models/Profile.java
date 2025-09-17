package models;

import java.sql.ResultSet;
import java.sql.SQLException;

public class Profile {

     int id;
    String first_name;
    String last_name;
    String phone;
    String email;
    String username;
    String type;
    String auth_type;


    @Override
    public String toString() {
        return "Profile{" +
                "id=" + id +
                ", first_name='" + first_name + '\'' +
                ", last_name='" + last_name + '\'' +
                ", phone='" + phone + '\'' +
                ", email='" + email + '\'' +
                ", username='" + username + '\'' +
                ", type='" + type + '\'' +
                ", auth_type='" + auth_type + '\'' +
                '}';
    }


    public Profile(ResultSet cursor) {

        try {
            if ( cursor.getString("id") != null ) {
                this.id = cursor.getInt("id");
            }
            if ( cursor.getString("first_name") != null ) {
                this.first_name = cursor.getString("first_name");
            }
            if ( cursor.getString("last_name") != null ) {
                this.last_name = cursor.getString("last_name");
            }
            if ( cursor.getString("phone") != null ) {
                this.phone = cursor.getString("phone");
            }
            if ( cursor.getString("email") != null ) {
                this.email = cursor.getString("email");
            }
            if ( cursor.getString("username") != null ) {
                this.username = cursor.getString("username");
            }
            if ( cursor.getString("type") != null ) {
                this.type = cursor.getString("type");
            }
            if ( cursor.getString("auth_type") != null ) {
                this.auth_type = cursor.getString("auth_type");
            }

        } catch (SQLException e ) {
            System.out.println(e);
        }

    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFirst_name() {
        return first_name;
    }

    public void setFirst_name(String first_name) {
        this.first_name = first_name;
    }

    public String getLast_name() {
        return last_name;
    }

    public void setLast_name(String last_name) {
        this.last_name = last_name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getAuth_type() {
        return auth_type;
    }

    public void setAuth_type(String auth_type) {
        this.auth_type = auth_type;
    }
}
