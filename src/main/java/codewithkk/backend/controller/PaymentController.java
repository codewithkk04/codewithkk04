package codewithkk.backend.controller;

import codewithkk.backend.dto.PaymentOrderRequest;
import codewithkk.backend.dto.PaymentOrderResponse;
import codewithkk.backend.dto.VerifyPaymentRequest;
import codewithkk.backend.entity.BundlePurchase;
import codewithkk.backend.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    /**
     * Creates a Razorpay order. The price is resolved from the server-side
     * catalogue using {@code bundleId}; the client-supplied {@code amount} is
     * only honoured when it exactly matches a known bundle price, so a request
     * cannot buy access for an arbitrary (e.g. ₹1) amount.
     */
    @PostMapping("/create-order")
    public ResponseEntity<PaymentOrderResponse> createOrder(@RequestBody PaymentOrderRequest request) {
        return ResponseEntity.ok(paymentService.createOrder(
                request.getBundleId(),
                request.getAmount()
        ));
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verifyPayment(@RequestBody VerifyPaymentRequest request) {
        // The buyer comes from the verified JWT, never from the request body.
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        BundlePurchase purchase = paymentService.verifyPayment(
                request.getRazorpayOrderId(),
                request.getRazorpayPaymentId(),
                request.getRazorpaySignature(),
                auth.getName()
        );
        return ResponseEntity.ok(purchase);
    }
}
