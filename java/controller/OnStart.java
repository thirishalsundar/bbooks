package controller;

import models.Book;
import models.Profile;
import models.Transaction;
import services.BookServices;
import services.MailServices;
import services.ProfileServices;
import services.TransactionServices;
import utils.Mailer;

import javax.servlet.http.HttpServlet;
import java.util.*;

public class OnStart extends HttpServlet {


    public void init() {

        // System.out.println("$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$");
        // System.out.println("Server started on port abcd but not on express");
        // System.out.println("$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$");
        //
        // // MailServices.checkPendingAndSendMail();
        //
        // TimerTask task = new TimerTask() {
        //     @Override
        //     public void run() {
        //
        //         MailServices.checkPendingAndSendMail();
        //     }
        // };
        //
        // Timer timer = new Timer(true);
        // Date nowDate = new Date();
        // Calendar cal = Calendar.getInstance();
        // cal.setTime(nowDate);
        // cal.set(Calendar.HOUR_OF_DAY, 10);
        // cal.set(Calendar.MINUTE, 0);
        // cal.set(Calendar.SECOND, 0);
        // cal.set(Calendar.MILLISECOND, 0);
        // timer.schedule(task, cal.getTime(), 86400000);

    }
}
