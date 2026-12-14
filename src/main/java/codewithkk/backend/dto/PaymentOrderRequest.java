package codewithkk.backend.dto;

import lombok.Data;

/**
 * Input for POST /api/payment/create-order.
 *
 * <p>{@code amount} is accepted only for backwards compatibility with older
 * frontends and is validated against the server-side catalogue. New clients
 * send {@code bundleId} and the price is taken from the server, so a tampered
 * request cannot change what is charged.
 */
@Data
public class PaymentOrderRequest {
    private String bundleId;
    private double amount;
    private String currency;
}
