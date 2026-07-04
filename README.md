# 💳 Payment Wallet API

A production-ready REST API for a digital payment wallet built with Spring Boot.

## 🛠️ Tech Stack
- Java 21
- Spring Boot 4.0.7
- Spring Security + JWT Authentication
- Hibernate/JPA
- MySQL / H2 (dev)
- Docker

## 🚀 Features
- User Registration & Login with JWT
- Wallet Top-Up
- Peer-to-Peer Fund Transfer
- Transaction History
- Role-Based Access Control (RBAC)
- Global Exception Handling

## 📡 API Endpoints

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| POST | /api/auth/register | Register new user | No |
| POST | /api/auth/login | Login & get JWT | No |
| GET | /api/wallet/balance | Get wallet balance | Yes |
| POST | /api/wallet/topup | Top up wallet | Yes |
| POST | /api/wallet/transfer | Transfer funds | Yes |
| GET | /api/wallet/transactions | Transaction history | Yes |

## 🏃 Running Locally

```bash
# Clone the repo
git clone https://github.com/ankurbajpai125/payment-wallet-api.git

# Build
mvn clean install -DskipTests

# Run
mvn spring-boot:run
```

## 🐳 Run with Docker
```bash
docker build -t payment-wallet-api .
docker run -p 8080:8080 payment-wallet-api
```

## 📝 Sample Requests

### Register
```json
POST /api/auth/register
{
  "fullName": "Ankur Bajpai",
  "email": "ankur@test.com",
  "password": "123456"
}
```

### Transfer
```json
POST /api/wallet/transfer
Authorization: Bearer <token>
{
  "receiverEmail": "user2@test.com",
  "amount": 200,
  "description": "Payment"
}
```