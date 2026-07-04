package com.ankur.payment_wallet.repository;

import com.ankur.payment_wallet.entity.Wallet;
import com.ankur.payment_wallet.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface WalletRepository extends JpaRepository<Wallet, Long> {
    Optional<Wallet> findByUser(User user);
}