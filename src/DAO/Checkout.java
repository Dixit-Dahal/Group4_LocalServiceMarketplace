package DAO;

import com.google.gson.*;
import java.io.IOException;
import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.time.Duration;
import java.util.*;
import static DAO.Jdbc.*;

/** Desktop classroom demo. Only Stripe test mode is allowed. */
public final class Checkout {
    public record Result(String message,URI url) {}
    private static final String API="https://api.stripe.com/v1/checkout/sessions";
    private static final HttpClient CLIENT=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(6)).build();
    private static String encode(String text){return URLEncoder.encode(text,StandardCharsets.UTF_8);}
    private static JsonObject call(String path,String body,String token)throws IOException,InterruptedException {
        String key=System.getenv("STRIPE_TEST_SECRET");
        check(key!=null && key.startsWith("sk_test_"),"Stripe test mode is not configured. No payment recorded.");
        var request=HttpRequest.newBuilder(URI.create(API+path)).timeout(Duration.ofSeconds(15))
            .header("Authorization","Bearer "+key);
        if(body!=null) request.header("Idempotency-Key",token).header("Content-Type","application/x-www-form-urlencoded")
            .POST(HttpRequest.BodyPublishers.ofString(body));
        var response=CLIENT.send(request.build(),HttpResponse.BodyHandlers.ofString());
        if(response.statusCode()!=200)throw new IOException("Checkout unavailable");
        return JsonParser.parseString(response.body()).getAsJsonObject();
    }
    static boolean verified(JsonObject data,int id,long cents,String session){
        check(!data.get("livemode").getAsBoolean() && data.get("id").getAsString().equals(session)
            && session.matches("cs_test_[a-zA-Z0-9]+") && data.get("client_reference_id").getAsString().equals(""+id)
            && data.get("amount_total").getAsLong()==cents && data.get("currency").getAsString().equals("usd"),
            "Stripe details did not match this booking. No payment recorded.");
        return "complete".equals(data.get("status").getAsString()) && "paid".equals(data.get("payment_status").getAsString());
    }
    public static Result process(int customer,int id,boolean expire)throws Exception {
        try(var db=open()){
            db.setAutoCommit(false);
            try {
                try(var p=bind(db,"SELECT status FROM service_requests WHERE id=? AND user_id=? FOR UPDATE",id,customer);
                    var r=p.executeQuery()){
                    check(r.next() && Set.of("Confirmed","Completed").contains(r.getString(1)),"Select your own confirmed or completed booking.");
                }
                String session;
                long cents;
                try(var p=bind(db,"SELECT amount,checkout_id,paid_at FROM booking_terms WHERE request_id=? FOR UPDATE",id);
                    var r=p.executeQuery()){
                    check(r.next() && r.getTimestamp(3)==null,"No outstanding priced booking.");
                    cents=r.getBigDecimal(1).movePointRight(2).longValueExact();
                    session=r.getString(2);
                }
                if(session==null){
                    check(!expire,"No open checkout.");
                    String body="mode=payment&payment_method_types[0]=card&client_reference_id="+id+
                        "&line_items[0][quantity]=1&line_items[0][price_data][currency]=usd&line_items[0][price_data][unit_amount]="+cents+
                        "&line_items[0][price_data][product_data][name]="+encode("Marketplace booking #"+id)+
                        "&success_url="+encode("https://stripe.com/")+"&cancel_url="+encode("https://stripe.com/");
                    session=call("",body,UUID.randomUUID().toString()).get("id").getAsString();
                    check(session.matches("cs_test_[a-zA-Z0-9]+"),"Test session required.");
                    update(db,"UPDATE booking_terms SET checkout_id=? WHERE request_id=?",session,id);
                    // Save before opening a browser. A retry retrieves this same session.
                    db.commit();
                    return process(customer,id,false);
                }
                check(session.matches("cs_test_[a-zA-Z0-9]+"),"Invalid checkout reference.");
                var data=call("/"+session,null,null);
                if(expire && "open".equals(data.get("status").getAsString()))
                    data=call("/"+session+"/expire","",UUID.randomUUID().toString());
                Result result;
                if(verified(data,id,cents,session)){
                    update(db,"UPDATE booking_terms SET paid_at=CURRENT_TIMESTAMP WHERE request_id=?",id);
                    result=new Result("Stripe confirmed test payment. Booking marked Paid.",null);
                } else if("expired".equals(data.get("status").getAsString())){
                    update(db,"UPDATE booking_terms SET checkout_id=NULL,attempt=attempt+1 WHERE request_id=?",id);
                    result=new Result("Checkout ended without payment. Booking remains unpaid.",null);
                } else if("open".equals(data.get("status").getAsString())){
                    URI link=URI.create(data.get("url").getAsString());
                    check("https".equals(link.getScheme()) && "checkout.stripe.com".equals(link.getHost()),"Invalid Stripe link.");
                    result=new Result("After checkout, return to My Requests and choose Pay / check Stripe again to verify. Use End checkout to abandon an unpaid session.",link);
                } else result=new Result("Payment not confirmed. Check again later.",null);
                db.commit();
                return result;
            } catch(Exception ex){db.rollback();throw ex;}
        }
    }
}