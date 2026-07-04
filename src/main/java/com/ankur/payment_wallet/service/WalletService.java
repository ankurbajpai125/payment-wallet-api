package com.ankur.payment_wallet.service;

import com.ankur.payment_wallet.dto.TransferRequest;
import com.ankur.payment_wallet.dto.ApiResponse;
import com.ankur.payment_wallet.entity.Transaction;
import com.ankur.payment_wallet.entity.User;
import com.ankur.payment_wallet.entity.Wallet;
import com.ankur.payment_wallet.exception.InsufficientBalanceException;
import com.ankur.payment_wallet.exception.ResourceNotFoundException;
import com.ankur.payment_wallet.repository.TransactionRepository;
import com.ankur.payment_wallet.repository.UserRepository;
import com.ankur.payment_wallet.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class WalletService {

    private final WalletRepository walletRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    public ApiResponse<Map<String, Object>> getBalance(String email) {
        User user = getUserByEmail(email);
        Wallet wallet = getWalletByUser(user);

        Map<String, Object> data = new HashMap<>();
        data.put("email", user.getEmail());
        data.put("fullName", user.getFullName());
        data.put("balance", wallet.getBalance());

        return ApiResponse.success("Balance fetched successfully!", data);
    }

    @Transactional
    public ApiResponse<Map<String, Object>> topUp(String email, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Top-up amount must be greater than 0!");
        }

        User user = getUserByEmail(email);
        Wallet wallet = getWalletByUser(user);

        // Add amount to wallet
        wallet.setBalance(wallet.getBalance().add(amount));
        walletRepository.save(wallet);

        // Record transaction
        Transaction transaction = Transaction.builder()
                .receiver(user)
                .amount(amount)
                .type(Transaction.TransactionType.CREDIT)
                .status(Transaction.TransactionStatus.SUCCESS)
                .description("Wallet top-up")
                .build();
        transactionRepository.save(transaction);

        Map<String, Object> data = new HashMap<>();
        data.put("newBalance", wallet.getBalance());
        data.put("amountAdded", amount);

        return ApiResponse.success("Wallet topped up successfully!", data);
    }

    @Transactional
    public ApiResponse<Map<String, Object>> transfer(String senderEmail, TransferRequest request) {
        if (senderEmail.equals(request.getReceiverEmail())) {
            throw new IllegalArgumentException("Cannot transfer to yourself!");
        }

        User sender = getUserByEmail(senderEmail);
        User receiver = getUserByEmail(request.getReceiverEmail());

        Wallet senderWallet = getWalletByUser(sender);
        Wallet receiverWallet = getWalletByUser(receiver);

        // Check sufficient balance
        if (senderWallet.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientBalanceException("Insufficient balance!");
        }

        // Deduct from sender
        senderWallet.setBalance(senderWallet.getBalance().subtract(request.getAmount()));
        walletRepository.save(senderWallet);

        // Add to receiver
        receiverWallet.setBalance(receiverWallet.getBalance().add(request.getAmount()));
        walletRepository.save(receiverWallet);

        // Record transaction
        Transaction transaction = Transaction.builder()
                .sender(sender)
                .receiver(receiver)
                .amount(request.getAmount())
                .type(Transaction.TransactionType.TRANSFER)
                .status(Transaction.TransactionStatus.SUCCESS)
                .description(request.getDescription())
                .build();
        transactionRepository.save(transaction);

        Map<String, Object> data = new HashMap<>();
        data.put("amountTransferred", request.getAmount());
        data.put("newBalance", senderWallet.getBalance());
        data.put("receiver", receiver.getEmail());

        return ApiResponse.success("Transfer successful!", data);
    }

    public ApiResponse<List<Transaction>> getTransactionHistory(String email) {
        User user = getUserByEmail(email);
        List<Transaction> transactions = transactionRepository
                .findBySenderOrReceiverOrderByCreatedAtDesc(user, user);
        return ApiResponse.success("Transaction history fetched!", transactions);
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    private Wallet getWalletByUser(User user) {
        return walletRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found!"));
    }
}