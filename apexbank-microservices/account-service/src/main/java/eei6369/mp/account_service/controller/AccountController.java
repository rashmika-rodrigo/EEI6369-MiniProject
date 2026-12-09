package eei6369.mp.account_service.controller;

import eei6369.mp.account_service.entity.Account;
import eei6369.mp.account_service.repository.AccountRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountRepository repository;

    public AccountController(AccountRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public Account createAccount(@RequestBody Account account) {
        return repository.save(account);
    }

    @GetMapping
    public List<Account> getAllAccounts() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Account> getAccount(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/credit")
    @Transactional
    public ResponseEntity<Account> credit(@PathVariable Long id, @RequestParam double amount) {
        return repository.findById(id).map(acc -> {
            acc.setBalance(acc.getBalance() + amount);
            return ResponseEntity.ok(repository.save(acc));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/debit")
    @Transactional
    public ResponseEntity<?> debit(@PathVariable Long id, @RequestParam double amount) {
        return repository.findById(id).map(acc -> {
            if (acc.getBalance() < amount) {
                return ResponseEntity.badRequest().body("Insufficient balance");
            }
            acc.setBalance(acc.getBalance() - amount);
            return ResponseEntity.ok(repository.save(acc));
        }).orElse(ResponseEntity.notFound().build());
    }
}