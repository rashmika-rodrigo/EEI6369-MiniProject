package eei6369.mp.loan_service.repository;

import eei6369.mp.loan_service.entity.LoanApplication;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanRepository extends JpaRepository<LoanApplication, Long> {
}