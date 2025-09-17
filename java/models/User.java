package models;

import java.sql.ResultSet;
import java.sql.SQLException;

public class User {

    int id;
    String username;
    byte[] pwd;
    String secret;

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public byte[] getPwd() {
        return pwd;
    }

    public void setPwd(byte[] pwd) {
        this.pwd = pwd;
    }

    public User(ResultSet cursor) {

        try {

            if ( cursor.getString("id") != null ) {
                this.id = cursor.getInt("id");
            }
            if ( cursor.getString("username") != null ) {
                this.username = cursor.getString("username");
            }
            if ( cursor.getString("pwd") != null ) {
                this.pwd = cursor.getBytes("pwd");
            }
            if ( cursor.getString("secret") != null ) {
                this.secret = cursor.getString("secret");
            }

        } catch ( SQLException e ) {

            System.out.println(e);
            e.printStackTrace();

        }
    }
}
