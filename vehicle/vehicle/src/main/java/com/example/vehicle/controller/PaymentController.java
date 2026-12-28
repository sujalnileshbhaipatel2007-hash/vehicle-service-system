package com.example.vehicle.controller;

import com.example.vehicle.entity.Invoice;
import com.example.vehicle.execption.ServiceNotFoundExecption;
import com.example.vehicle.repository.InvoiceRepository;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/payment")
public class PaymentController {
    private final InvoiceRepository invoices;
    private final String keyId;
    private final String keySecret;

    public PaymentController(InvoiceRepository invoices,
                             @Value("${razorpay.key-id:}") String keyId,
                             @Value("${razorpay.key-secret:}") String keySecret) {
        this.invoices = invoices;
        this.keyId = keyId.trim();
        this.keySecret = keySecret.trim();
    }

    /** Creates the Razorpay order. The amount always comes from the invoice, never from the browser. */
    @PostMapping("/invoice/{id}/order")
    public Map<String, Object> order(@PathVariable Long id) {
        // Test keys only, so this build can never charge real money
        if (!keyId.startsWith("rzp_test_") || keySecret.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Set the Razorpay test keys on the server first");
        }
        Invoice invoice = unpaid(id);
        long paise = Math.round(invoice.getAmount() * 100);
        if (invoice.getRazorpayOrderId() == null) {
            try {
                Map<?, ?> created = RestClient.create().post()
                        .uri("https://api.razorpay.com/v1/orders")
                        .headers(h -> h.setBasicAuth(keyId, keySecret))
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of("amount", paise, "currency", "INR", "receipt", invoice.getInvoiceNumber()))
                        .retrieve()
                        .body(Map.class);
                invoice.setRazorpayOrderId((String) created.get("id"));
                invoices.save(invoice);
            } catch (RestClientException e) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                        "Razorpay rejected the request. Check the test keys and the amount.");
            }
        }
        return Map.of("key", keyId, "orderId", invoice.getRazorpayOrderId(), "amount", paise);
    }

    /** Marks the invoice paid only if Razorpay's signature matches the order stored for it. */
    @PostMapping("/invoice/{id}/verify")
    public String verify(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Invoice invoice = unpaid(id);
        String paymentId = body.get("razorpay_payment_id");
        String signature = body.get("razorpay_signature");
        if (invoice.getRazorpayOrderId() == null || paymentId == null || signature == null
                || !MessageDigest.isEqual(
                sign(invoice.getRazorpayOrderId() + "|" + paymentId).getBytes(StandardCharsets.UTF_8),
                signature.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Payment could not be verified");
        }
        invoice.setRazorpayPaymentId(paymentId);
        invoice.setPaymentStatus("PAID");
        invoices.save(invoice);
        return "Payment successful";
    }

    private Invoice unpaid(Long id) {
        Invoice invoice = invoices.findById(id)
                .orElseThrow(() -> new ServiceNotFoundExecption("Invoice not found with id " + id));
        if ("PAID".equalsIgnoreCase(invoice.getPaymentStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This invoice is already paid");
        }
        return invoice;
    }

    private String sign(String text) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(keySecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(text.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}