package services;

import models.Book;
import models.Profile;
import models.Transaction;
import utils.Mailer;

import java.util.ArrayList;
import java.util.HashMap;

public class MailServices {
    public static boolean checkPendingAndSendMail() {

        try {

            ArrayList<String> mails = new ArrayList<>();
            ArrayList<Transaction> pendingTransactions = TransactionServices.getPendingTransactions();

            for ( Transaction pt : pendingTransactions ) {

                HashMap<String, String> userDetails = new HashMap<>();

                Profile userProfile = ProfileServices.getProfile(pt.getUser_id());
                Book currBook = BookServices.getBook(pt.getBook_id());

                if ( userProfile == null || currBook == null ) {
                    System.out.println("User profile: "+userProfile+" or Book "+currBook+" is not found");
                    return false;
                }

                userDetails.put("userName", userProfile.getUsername());
                userDetails.put("email", userProfile.getEmail());
                userDetails.put("transactionId", Integer.toString(pt.getId()));
                userDetails.put("transactionDate", pt.getDone_on().toString().substring(0, 10));
                userDetails.put("bookName", currBook.getName());

                boolean res = Mailer.sendPendingMail(userDetails);
                if ( !res ) {
                    mails.add(userProfile.getEmail());
                    System.out.println("Unable to send mail to "+userProfile.getEmail());
                }
            }

            if ( mails.isEmpty() ) {
                System.out.println("All mails sent successfully");
            } else {
                System.out.println(mails.size()+" mails are not sent");
            }
            return true;

        } catch ( Exception e ) {
            System.out.println("On startup");
            System.out.println(e);
            e.printStackTrace();
            return false;
        }

    }
}
