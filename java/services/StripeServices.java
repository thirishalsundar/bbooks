package services;

import com.stripe.Stripe;
//import com.stripe.model.checkout.Session;
//import com.stripe.param.checkout.SessionCreateParams;

import com.stripe.param.*;
import com.stripe.model.*;
import com.stripe.model.checkout.*;
import com.stripe.param.checkout.*;
import models.Book;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StripeServices {

    static String stripeApiKey = "sk_test_51NglgYSJe3qvtYQnYLGR108oJBSMAO9wMXZNLjuuzxyPfrA7seQ63TsVSIQB2YPGoEAJMkSPGQW2PRfCdCeb8MKa00ZtHVVQLx";

    static Price getPriceObject( int bookId, String transactionType ) {

        try {

            if ( transactionType.equals("RNTB") ) {
                transactionType = "rent";
            } else if ( transactionType.equals("BUY")) {
                transactionType = "buy";
            } else {
                return null;
            }


            Stripe.apiKey = stripeApiKey;

//            PriceSearchParams params = PriceSearchParams.builder()
//                    .setQuery("metadata['price_type']:'"+transactionType+"' AND metadata['book_id']:'"+bookId+"'")
//                    .build();
//
//            PriceSearchResult prices = Price.search(params);
//            List<Price> pricesList = prices.getData();
//
//            for ( Price p: pricesList ) {
//                Map<String, String> priceDets = p.getMetadata();
//                System.out.println(priceDets);
//                String bkId = priceDets.get("book_id");
//                String tsType = priceDets.get("price_type");
//                if ( bkId != null && tsType != null && bookId == Integer.parseInt(bkId) && tsType.equals(transactionType) ) {
//                    System.out.println(bookId+" "+ transactionType);
//                    return p;
//                }
//            }
//
//            return null;

            PriceListParams params = PriceListParams.builder().setLimit(100L).build();
//                            .setQuery("metadata['price_type']:'"+transactionType+"' AND metadata['book_id']:'"+bookId+"'")
//                            .build();
//            PriceSearchResult prices = Price.search(params);



            PriceCollection prices = Price.list(params);


            List<Price> pricesList = prices.getData();
            System.out.println("totalPrices-");
            System.out.println(pricesList.size());

            for ( Price p: pricesList ) {
                Map<String, String> priceDets = p.getMetadata();
                System.out.println(priceDets);
                String bkId = priceDets.get("book_id");
                String tsType = priceDets.get("price_type");
                if ( bkId != null && tsType != null && bookId == Integer.parseInt(bkId) && tsType.equals(transactionType) ) {
                    System.out.println(bookId+" "+ transactionType);
                    return p;
                }
            }

            return null;


        } catch ( Exception e ) {

            System.out.println("Stripe Services Exception - get price object");
            System.out.println(e);
            e.printStackTrace();
            return null;
        }

    }

    public static boolean updatePrice( int bookId, String transType, int newPrice ) {

        try {

            Price oldPrice = getPriceObject( bookId, transType );
            if ( oldPrice == null ) {
                return false;
            }

            Stripe.apiKey = stripeApiKey;

            PriceUpdateParams params = PriceUpdateParams.builder().setActive(false).build();

            oldPrice = oldPrice.update(params);

            if ( oldPrice == null ) {
                return false;
            }



            PriceCreateParams newPriceParams = PriceCreateParams.builder()
                    .setCurrency( "inr" )
                    .setUnitAmount( ( (long) newPrice )*100 )
                    .putMetadata("book_id", Integer.toString(bookId) )
                    .putMetadata("price_type", transType.equals("BUY") ? "buy": "rent" )
                    .setProduct( oldPrice.getProduct() )
                    .build();

            Price rentPrice = Price.create(newPriceParams);

            return rentPrice != null;


        } catch ( Exception e ) {

            System.out.println("Stripe Services Exception - update price");
            System.out.println(e);
            e.printStackTrace();
            return false;
        }
    }

    public static HashMap<String, String> createNewSession( int bookId, String transactionType ) {

        try {


            Price priceInstance = getPriceObject(bookId, transactionType);
            if ( priceInstance == null ) {
                return null;
            }

            Stripe.apiKey = stripeApiKey;

            SessionCreateParams params = SessionCreateParams.builder()
                    .setMode(SessionCreateParams.Mode.PAYMENT)
                    .setSuccessUrl("http://localhost:6789/bbooks/payment/success")
                    .setCancelUrl("http://localhost:6789/bbooks/payment/failed")
                    .addLineItem(
                            SessionCreateParams.LineItem.builder()
                                    .setQuantity(1L)
                                    .setPrice(priceInstance.getId())
                                    .build()
                    ).build();

            Session session = Session.create(params);
            System.out.print("Session object: ");
            System.out.println(session);

            if ( session == null ) {
                return null;
            }

            HashMap<String, String> results = new HashMap<>();
            results.put("redirect_url", session.getUrl() );
            results.put("session_id", session.getId() );

            return results;

        } catch ( Exception e ) {

            System.out.println("Stripe Services Exception - create session");
            System.out.println(e);
            e.printStackTrace();
            return null;
        }
    }

    public static HashMap<String, String> getInvoicedBook( String sessionId ) {

        try {

            Stripe.apiKey = stripeApiKey;
            Session session = Session.retrieve(sessionId);


            SessionListLineItemsParams params = SessionListLineItemsParams.builder().build();

            LineItemCollection lineItemsResp = session.listLineItems(params);
            List<LineItem> lineItems = lineItemsResp.getData();

            if ( lineItems.size() != 1 ) {
                return null;
            }

            LineItem li = lineItems.get(0);
            Map<String, String> priceItem =  li.getPrice().getMetadata();

            String bookId = priceItem.get("book_id");
            String transactionType = priceItem.get("price_type");

            if ( bookId == null || transactionType == null ) {
                return null;
            }

            HashMap<String, String> bookDetails = new HashMap<>();

            bookDetails.put("bookId", bookId );
            bookDetails.put("transactionType", transactionType.equals("buy") ? "BUY": "RNTB" );

            return bookDetails;

        } catch ( Exception e ) {

            System.out.println("Stripe Services Exception - get invoiced book");
            System.out.println(e);
            e.printStackTrace();
            return null;
        }

    }

    public static boolean insertNewProduct( Book newBook ) {

        try {

            Stripe.apiKey = stripeApiKey;
            ProductCreateParams newProductParams = ProductCreateParams.builder()
                    .setName( newBook.getName() )
                    .putMetadata("book_id", Integer.toString( newBook.getId() ) )
                    .build();

            Product bookProduct = Product.create( newProductParams );

            if ( bookProduct == null ) {
                return false;
            }

            PriceCreateParams rentPriceParams = PriceCreateParams.builder()
                    .setCurrency( "inr" )
                    .setUnitAmount( ((long)newBook.getRent_cost())*100 )
                    .putMetadata("book_id", Integer.toString( newBook.getId() ) )
                    .putMetadata("price_type", "rent"  )
                    .setProduct( bookProduct.getId() )
                    .build();

            Price rentPrice = Price.create(rentPriceParams);
            if ( rentPrice == null ) {
                return false;
            }


            PriceCreateParams buyPriceParams = PriceCreateParams.builder()
                    .setCurrency( "inr" )
                    .setUnitAmount( ( (long) newBook.getBuy_cost() )*100 )
                    .putMetadata("book_id", Integer.toString( newBook.getId() ) )
                    .putMetadata("price_type", "buy" )
                    .setProduct( bookProduct.getId() )
                    .build();

            Price buyPrice = Price.create(buyPriceParams);
            if ( buyPrice == null ) {
                return false;
            }

            return true;

        } catch ( Exception e ) {

            System.out.println("Stripe Services Exception - insert new book");
            System.out.println(e);
            e.printStackTrace();
            return false;
        }

    }


//    public static HashMap<String, String> getNewSession( Book book, ) {
//
//    }
//
//    public static HashMap<String, String> getTransactionWithType( String priceId ) {
//
//
//    }
//
//    public static ArrayList<String> getProductFromLineColl() {
//
//    }
//


}
