
package controller;

import DAO.PaymentDAO;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import java.awt.Desktop;
import java.math.BigDecimal;
import java.net.URI;
import model.ServiceRequest;

public class PaymentController {

    private final PaymentDAO paymentDAO = new PaymentDAO();

    public boolean startCheckout(ServiceRequest request, int customerId) {

        if (request == null
                || request.getCustomerId() != customerId
                || !"ACCEPTED".equalsIgnoreCase(request.getStatus())
                || request.getAgreedPrice() == null
                || request.getAgreedPrice().compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        String secretKey = System.getenv("STRIPE_SECRET_KEY");

        if (secretKey == null || secretKey.isBlank()) {
            System.out.println("Stripe secret key is missing.");
            return false;
        }

        try {
            Stripe.apiKey = secretKey;

            long amount = request.getAgreedPrice()
                    .movePointRight(2)
                    .longValueExact();

            SessionCreateParams.LineItem.PriceData.ProductData productData =
                    SessionCreateParams.LineItem.PriceData.ProductData.builder()
                            .setName(request.getServiceName())
                            .setDescription("Booking #" + request.getRequestId())
                            .build();

            SessionCreateParams.LineItem.PriceData priceData =
                    SessionCreateParams.LineItem.PriceData.builder()
                            .setCurrency("npr")
                            .setUnitAmount(amount)
                            .setProductData(productData)
                            .build();

            SessionCreateParams.LineItem lineItem =
                    SessionCreateParams.LineItem.builder()
                            .setPriceData(priceData)
                            .setQuantity(1L)
                            .build();

            SessionCreateParams params =
                    SessionCreateParams.builder()
                            .setMode(SessionCreateParams.Mode.PAYMENT)
                            .setSuccessUrl("https://example.com/payment-success")
                            .setCancelUrl("https://example.com/payment-cancel")
                            .setClientReferenceId(
                                    String.valueOf(request.getRequestId()))
                            .putMetadata("booking_id",
                                    String.valueOf(request.getRequestId()))
                            .putMetadata("customer_id",
                                    String.valueOf(customerId))
                            .addLineItem(lineItem)
                            .build();

            Session session = Session.create(params);

            boolean saved = paymentDAO.createPendingPayment(
                    request.getRequestId(),
                    customerId,
                    session.getId(),
                    request.getAgreedPrice(),
                    "NPR"
            );

            if (!saved) {
                System.out.println("Could not save the pending payment.");
                return false;
            }

            if (!Desktop.isDesktopSupported()) {
                System.out.println("Desktop browser opening is not supported.");
                return false;
            }

            Desktop.getDesktop().browse(URI.create(session.getUrl()));
            return true;

        } catch (StripeException e) {
            System.out.println("Stripe error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Payment error: " + e.getMessage());
        }

        return false;
    }
    
    public boolean verifyPayment(ServiceRequest request, int customerId) {

        if (request == null
                || request.getCustomerId() != customerId) {
            return false;
        }

        String secretKey = System.getenv("STRIPE_SECRET_KEY");

        if (secretKey == null || secretKey.isBlank()) {
            System.out.println("Stripe secret key is missing.");
            return false;
        }

        try {
            Stripe.apiKey = secretKey;

            String sessionId = paymentDAO.getPendingSessionId(
                    request.getRequestId(), customerId);

            if (sessionId == null) {
                System.out.println("No pending payment found for this booking.");
                return false;
            }

            Session session = Session.retrieve(sessionId);

            if (!"paid".equalsIgnoreCase(session.getPaymentStatus())) {
                System.out.println("Payment has not been completed.");
                return false;
            }

            boolean updated = paymentDAO.updatePaymentStatus(
                    session.getId(),
                    session.getPaymentIntent(),
                    "PAID"
            );

            if (updated) {
                System.out.println("Payment verified successfully.");
            }

            return updated;

        } catch (StripeException e) {
            System.out.println("Stripe verification error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Payment verification error: " + e.getMessage());
        }

        return false;
    }
    
    public String getPaymentStatus(int bookingId, int customerId) {
        return paymentDAO.getLatestPaymentStatus(bookingId, customerId);
    }
}

