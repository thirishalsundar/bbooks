package services;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import models.Profile;
import utils.Response;

public class ProfileServices {

    static String driverName = "org.postgresql.Driver";
    static String dbAddress = "jdbc:postgresql://localhost:5432/dummydb";
    static String dbUserName = "postgres";
    static String dbPassword = "root";


    public static ArrayList<Profile> getAllProfiles() {

        try {

            Class.forName(driverName);

            Connection postGres = DriverManager.getConnection(dbAddress, dbUserName, dbPassword);
            String qString = "select * from \"profile\" where type='cust';";


            PreparedStatement st = postGres.prepareStatement(qString);

            ResultSet results = st.executeQuery();

            ArrayList<Profile> profiles = new ArrayList<>();

            while ( results.next() ) {
                Profile item = new Profile(results);
                profiles.add( item );
            }

            return profiles;


        } catch ( Exception e ) {
            System.out.println(e);
            return null;
        }

    }

    public static Profile getProfile( String username ) {
        try {

            Class.forName(driverName);

            Connection postGres = DriverManager.getConnection(dbAddress, dbUserName, dbPassword);
            String qString = "select * from \"profile\" where username='"+username+"'";


            PreparedStatement st = postGres.prepareStatement(qString);

            ResultSet results = st.executeQuery();

            ArrayList<Profile> profiles = new ArrayList<>();

            while ( results.next() ) {
                Profile item = new Profile(results);
                profiles.add( item );
            }


            if ( profiles.size() != 1 ) {
                return null;
            }

            return profiles.get(0);


        } catch ( Exception e ) {
            System.out.println(e);
            return null;
        }

    }


    public static Profile addProfile( String fName, String lName, String phone, String email, String authType, String userName ) {

        try {
            Class.forName(driverName);

            Connection postGres = DriverManager.getConnection(dbAddress, dbUserName, dbPassword);
            String qString = "insert into \"profile\"(first_name, last_name, phone, email, userName, type, auth_type) values(?,?,?,?,?,?,?)";

            PreparedStatement st = postGres.prepareStatement(qString);
            st.setString(1, fName );
            st.setString(2, lName );
            st.setString(3, phone );
            st.setString(4, email );
            st.setString(5, userName );
            st.setString(6, "cust" );
            st.setString(7, authType );

            int rowsAffected = st.executeUpdate();
            if ( rowsAffected == 0 ) {
                return null;
            }

            return getProfile(userName);

        } catch ( Exception e ) {
            System.out.println(e);
            return null;
        }
    }
    public static Profile getProfile(int profileId ) {

        try {

            Class.forName(driverName);

            Connection postGres = DriverManager.getConnection(dbAddress, dbUserName, dbPassword);
            String qString = "select * from \"profile\" where id="+profileId;


            PreparedStatement st = postGres.prepareStatement(qString);

            ResultSet results = st.executeQuery();

            ArrayList<Profile> profiles = new ArrayList<>();

            while ( results.next() ) {
                Profile item = new Profile(results);
                profiles.add( item );
            }


            if ( profiles.size() != 1 ) {
                return null;
            }

            return profiles.get(0);


        } catch ( Exception e ) {
            System.out.println(e);
            return null;
        }
    }
}
