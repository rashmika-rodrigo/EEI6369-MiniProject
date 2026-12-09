package eei6369.mp.loan_service.controller;

import eei6369.mp.loan_service.entity.LoanApplication;
import eei6369.mp.loan_service.repository.LoanRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanRepository repository;
    private final RestTemplate restTemplate;

    public LoanController(LoanRepository repository, RestTemplate restTemplate) {
        this.repository = repository;
        this.restTemplate = restTemplate;
    }

    @PostMapping
    @CircuitBreaker(name = "loanServiceCB", fallbackMethod = "loanFallback")
    @SuppressWarnings("unchecked")
    public ResponseEntity<LoanApplication> applyLoan(@RequestBody LoanApplication loan) {
        // 1. Fetch customer KYC & credit score from CUSTOMER-SERVICE
        Map<String, Object> customer = restTemplate.getForObject(
                "http://CUSTOMER-SERVICE/api/customers/" + loan.getCustomerId(), Map.class);

        boolean kycVerified = customer != null && Boolean.TRUE.equals(customer.get("kycVerified"));
        int creditScore = customer != null ? ((Number) customer.get("creditScore")).intValue() : 0;

        if (kycVerified && creditScore >= 650 && loan.getAmount() <= 100000) {
            // 2. Disburse loan into customer's account via ACCOUNT-SERVICE
            restTemplate.postForEntity(
                    "http://ACCOUNT-SERVICE/api/accounts/" + loan.getAccountId() + "/credit?amount=" + loan.getAmount(),
                    null, String.class);
            loan.setStatus("APPROVED_AND_DISBURSED");
        } else {
            loan.setStatus("REJECTED_ELIGIBILITY");
        }

        LoanApplication saved = repository.save(loan);

        // 3. Log regulatory notification via NOTIFICATION-SERVICE
        Map<String, Object> alert = Map.of(
                "customerId", loan.getCustomerId(),
                "eventType", "MICRO_LOAN",
                "message", "Loan #" + saved.getId() + " status: " + saved.getStatus()
        );
        restTemplate.postForEntity("http://NOTIFICATION-SERVICE/api/notifications", alert, String.class);

        return ResponseEntity.ok(saved);
    }

    public ResponseEntity<LoanApplication> loanFallback(LoanApplication loan, Throwable t) {
        loan.setStatus("PENDING_SERVICE_UNAVAILABLE");
        return ResponseEntity.ok(repository.save(loan));
    }

    @GetMapping
    public List<LoanApplication> getAllLoans() {
        return repository.findAll();
    }
}