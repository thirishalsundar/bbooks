package services;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import models.User;

public class UserServices {


    static String driverName = "org.postgresql.Driver";
    static String dbAddress = "jdbc:postgresql://localhost:5432/dummydb";
    static String dbUserName = "postgres";
    static String dbPassword = "root";


    public static User getUser( String userName ) {

        try {

            Class.forName(driverName);

            Connection postGres = DriverManager.getConnection(dbAddress, dbUserName, dbPassword);
            String qString = "select * from \"user\" where userName='"+userName+"'";


            PreparedStatement st = postGres.prepareStatement(qString);

            ResultSet results = st.executeQuery();

            ArrayList<User> users = new ArrayList<>();

            while ( results.next() ) {
                User item = new User(results);
                users.add( item );
            }


            if ( users.size() != 1 ) {
                return null;
            }

            return users.get(0);


        } catch ( Exception e ) {
            System.out.println(e);
            return null;
        }
    }
    public static User getUser( int userId ) {

        try {

            Class.forName(driverName);

            Connection postGres = DriverManager.getConnection(dbAddress, dbUserName, dbPassword);
            String qString = "select * from \"user\" where id="+userId;


            PreparedStatement st = postGres.prepareStatement(qString);

            ResultSet results = st.executeQuery();

            ArrayList<User> users = new ArrayList<>();

            while ( results.next() ) {
                User item = new User(results);
                users.add( item );
            }


            if ( users.size() != 1 ) {
                return null;
            }

            return users.get(0);


        } catch ( Exception e ) {
            System.out.println(e);
            return null;
        }
    }
}
