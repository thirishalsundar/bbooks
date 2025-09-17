package utils;

import models.Book;
import models.Profile;
import models.Transaction;

import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.io.*;
import java.util.*;




public class Mailer {

    public static boolean sendTransactionMail( HashMap<String, String> userDetails ) {



        String userName = userDetails.get("userName");
        String email = userDetails.get("email");
        String transactionId = userDetails.get("transactionId");
        String transactionDoneOn = userDetails.get("transactionDoneOn");
        String bookName = userDetails.get("bookName");
        String amount = userDetails.get("cost");
        String transType = userDetails.get("transType");

        try {

            Properties properties = new Properties();
            properties.put("mail.smtp.host", "smtp.gmail.com");
            properties.put("mail.smtp.port", "587");
            properties.put("mail.smtp.auth", "true");
            properties.put("mail.smtp.starttls.enable", "true");


            Session session = Session.getInstance(properties, new Authenticator() {
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication("thir19426.cs@rmkec.ac.in", "RMKEC1234");
                }
            });

            Message message = new MimeMessage(session);

            message.setFrom(new InternetAddress("thir19426.cs@rmkec.ac.in"));
            System.out.println("sending mail");


            InternetAddress[] to = new InternetAddress[]{ new InternetAddress(email) };

            message.setRecipients(Message.RecipientType.TO, to);


            String subject;
            String body;

            switch (transType) {
                case "RNTB": {
                    subject = "Thanks for renting " + bookName;
                    body = "Hi " + userName + ".\nYou have rented " + bookName + " on " + transactionDoneOn + " for Rs. " + amount + ". Your transaction ID is " + transactionId + ". You may not receive the actual book but we do recommend you to find the book by googling it along with .pdf. No thanks. \nThank you";

                    message.setSubject(subject);
                    break;
                }
                case "BUY": {

                    subject = "Thanks for buying " + bookName;
                    body = "Hi " + userName + ".\nYou have bought " + bookName + " on " + transactionDoneOn + " for Rs. " + amount + ". Your transaction ID is " + transactionId + ". You may not receive the actual book but we do recommend you to find the book by googling it along with .pdf. No thanks. \nThank you";

                    message.setSubject(subject);
                    break;
                }
                case "RNTR": {

                    subject = "Thanks for returning " + bookName;
                    body = "Hi " + userName + ".\nYou have returned the " + bookName + " on " + transactionDoneOn +  ". Your transaction ID is " + transactionId + " We will keep helping you to find books by googling. No thanks. \nThank you";
                    message.setSubject(subject);
                    break;
                }
                default: {
                    System.out.println("No mail configured for this type of transactions");
                    return false;
                }
            }

            System.out.println("done ig");

            message.setText(body);

            Transport.send(message);

            System.out.println("Email sent successfully!");
            return true;
        } catch ( Exception e ) {
            System.out.println(e);
            e.printStackTrace();

            System.out.println(e.getMessage());
            return false;
        }

    }

    public static boolean sendPendingMail(HashMap<String, String> userDetails) {

        String userName = userDetails.get("userName");
        String email = userDetails.get("email");
        String transactionId = userDetails.get("transactionId");
        String transactionDoneOn = userDetails.get("transactionDate");
        String bookName = userDetails.get("bookName");




        try {

            Properties properties = new Properties();
            properties.put("mail.smtp.host", "smtp.gmail.com");
            properties.put("mail.smtp.port", "587");
            properties.put("mail.smtp.auth", "true");
            properties.put("mail.smtp.starttls.enable", "true");


            Session session = Session.getInstance(properties, new Authenticator() {
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication("thir19426.cs@rmkec.ac.in", "RMKEC1234");
                }
            });

            Message message = new MimeMessage(session);

            message.setFrom(new InternetAddress("thir19426.cs@rmkec.ac.in"));
            System.out.println("sending mail");


            InternetAddress[] to = new InternetAddress[]{ new InternetAddress(email) };

            message.setRecipients(Message.RecipientType.TO, to);


            String subject = "Submission of borrowed book - "+bookName;
            String body = "Hi "+userName+".\nThis mail is to remind you to return the book "+bookName+" that you have borrowed on "+transactionDoneOn+"(Transaction ID:"+transactionId+"). Please consider returning your book to not see me under your bed tomorrow.\n Thank you.";
            message.setSubject(subject);
            message.setText(body);

            Transport.send(message);

            System.out.println("Email sent successfully!");
            return true;
        } catch ( Exception e ) {
            System.out.println(e);
            e.printStackTrace();

            System.out.println(e.getMessage());
            return false;
        }

    }
}
