package eei6369.mp.payment_service.controller;

import eei6369.mp.payment_service.entity.Payment;
import eei6369.mp.payment_service.repository.PaymentRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentRepository repository;
    private final RestTemplate restTemplate;

    public PaymentController(PaymentRepository repository, RestTemplate restTemplate) {
        this.repository = repository;
        this.restTemplate = restTemplate;
    }

    @PostMapping
    @CircuitBreaker(name = "bankingServiceCB", fallbackMethod = "paymentFallback")
    public ResponseEntity<Payment> transfer(@RequestBody Payment payment) {
        // 1. Debit sender account via Eureka service name
        restTemplate.postForEntity(
                "http://ACCOUNT-SERVICE/api/accounts/" + payment.getSenderAccountId() + "/debit?amount=" + payment.getAmount(),
                null, String.class);

        // 2. Credit receiver account
        restTemplate.postForEntity(
                "http://ACCOUNT-SERVICE/api/accounts/" + payment.getReceiverAccountId() + "/credit?amount=" + payment.getAmount(),
                null, String.class);

        // 3. Save completed payment
        payment.setStatus("COMPLETED");
        Payment saved = repository.save(payment);

        // 4. Send audit notification
        Map<String, Object> alert = Map.of(
                "customerId", payment.getSenderAccountId(),
                "eventType", "P2P_TRANSFER",
                "message", "Transferred LKR " + payment.getAmount() + " to Account #" + payment.getReceiverAccountId()
        );
        restTemplate.postForEntity("http://NOTIFICATION-SERVICE/api/notifications", alert, String.class);

        return ResponseEntity.ok(saved);
    }

    public ResponseEntity<Payment> paymentFallback(Payment payment, Throwable t) {
        payment.setStatus("FAILED_CIRCUIT_OPEN: " + t.getMessage());
        return ResponseEntity.ok(repository.save(payment));
    }

    @GetMapping
    public List<Payment> getAllPayments() {
        return repository.findAll();
    }
}