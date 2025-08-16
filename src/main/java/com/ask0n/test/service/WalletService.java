package com.ask0n.test.service;

import com.ask0n.test.dto.WalletOperationRequest;
import com.ask0n.test.exception.InsufficientFundsException;
import com.ask0n.test.exception.WalletNotFoundException;
import com.ask0n.test.model.Wallet;
import com.ask0n.test.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WalletService {

    private final WalletRepository walletRepository;

    @Transactional
    public void processOperation(UUID walletId, WalletOperationRequest request) {
        Wallet wallet = walletRepository.findByIdWithLock(walletId)
                .orElseThrow(() -> new WalletNotFoundException("Wallet with id " + walletId + " not found"));

        BigDecimal amount = request.amount();
        switch (request.operationType()) {
            case DEPOSIT:
                wallet.setBalance(wallet.getBalance().add(amount));
                break;
            case WITHDRAW:
                if (wallet.getBalance().compareTo(amount) < 0)
                    throw new InsufficientFundsException("Insufficient funds for withdrawal.");
                wallet.setBalance(wallet.getBalance().subtract(amount));
                break;
        }

        walletRepository.save(wallet);
    }

    @Transactional(readOnly = true)
    public Wallet getWalletBalance(UUID walletId) {
        return walletRepository.findById(walletId)
                .orElseThrow(() -> new WalletNotFoundException("Wallet with id " + walletId + " not found"));
    }
}
