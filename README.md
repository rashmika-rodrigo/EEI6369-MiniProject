# EEI6369 – Cloud Computing | Mini Project
## Case Study 1: Banking & FinTech — Modernizing Core Micro-Lending & Instant Payment Engine (ApexBank)

**Department of Electrical and Computer Engineering**  
**The Open University of Sri Lanka (OUSL)**

---

### Group Members
* `722512459` - H.K. Thamuditha Lakshan
* `322511203` - W.D.R.R. Rodrigo
* `521436539` - D.M.S.N. Bandara
* `721436620` - S.D.K.S. David 
* `322511511` - H.M.N.S. Theekshani

---

### Project Overview
This repository contains the cloud-native Java Spring Boot microservices modernization for **ApexBank**, refactoring a legacy monolithic banking application into five independently scalable microservices orchestrated via **Netflix Eureka**, fronted by a **Spring Cloud API Gateway**, secured with **JWT & AWS Secrets Manager**, automated through a **DevSecOps CI/CD pipeline (GitHub Actions, SonarQube, Trivy)**, and deployed on **AWS**.

---

### Architecture & Services
| Service | Port | Responsibility |
| :--- | :--- | :--- |
| **`discovery-server`** | `8761` | Netflix Eureka Server for dynamic service registration and discovery |
| **`api-gateway`** | `8080` | Spring Cloud Reactive Gateway handling routing and JWT authentication |
| **`customer-service`** | `8081` | Customer profiles, KYC verification, and credit score management |
| **`account-service`** | `8082` | Bank wallets/accounts and atomic debit/credit ledger operations |
| **`payment-service`** | `8083` | Instant P2P transfers protected by Resilience4j circuit breakers |
| **`loan-service`** | `8084` | Automated micro-loan eligibility evaluation and instant disbursement |
| **`notification-service`** | `8085` | Regulatory audit logging and transaction alert notifications |

---

### Repository Structure
```text
EEI6369-MP/
├── .github/workflows/devsecops.yml   # CI/CD pipeline (Maven, SonarQube, Docker, Trivy, AWS ECR)
├── apexbank-microservices/           # Spring Boot microservices source code
└── README.md

T.T
