package com.ankur.payment_wallet.service;

import com.ankur.payment_wallet.dto.ApiResponse;
import com.ankur.payment_wallet.dto.LoginRequest;
import com.ankur.payment_wallet.dto.RegisterRequest;
import com.ankur.payment_wallet.entity.User;
import com.ankur.payment_wallet.entity.Wallet;
import com.ankur.payment_wallet.exception.ResourceNotFoundException;
import com.ankur.payment_wallet.repository.UserRepository;
import com.ankur.payment_wallet.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsServiceImpl userDetailsService;

    @Transactional
    public ApiResponse<Map<String, String>> register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already registered!");
        }

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(User.Role.USER)
                .build();
        userRepository.save(user);

        Wallet wallet = Wallet.builder()
                .user(user)
                .balance(BigDecimal.ZERO)
                .build();
        walletRepository.save(wallet);

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtService.generateToken(userDetails);

        Map<String, String> data = new HashMap<>();
        data.put("token", token);
        data.put("email", user.getEmail());
        data.put("fullName", user.getFullName());

        return ApiResponse.success("User registered successfully!", data);
    }

    public ApiResponse<Map<String, String>> login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found!"));

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtService.generateToken(userDetails);

        Map<String, String> data = new HashMap<>();
        data.put("token", token);
        data.put("email", user.getEmail());
        data.put("fullName", user.getFullName());

        return ApiResponse.success("Login successful!", data);
    }
}