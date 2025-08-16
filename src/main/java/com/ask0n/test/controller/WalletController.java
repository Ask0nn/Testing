package com.ask0n.test.controller;

import com.ask0n.test.dto.WalletOperationRequest;
import com.ask0n.test.model.Wallet;
import com.ask0n.test.service.WalletService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;

    @PostMapping(value = "/wallet", produces = MediaType.APPLICATION_JSON_VALUE)
    public void walletOperation(@Valid @RequestBody WalletOperationRequest request) {
        walletService.processOperation(request.walletId(), request);
    }

    @GetMapping("/wallets/{wallet_id}")
    public Wallet getWallet(@PathVariable("wallet_id") UUID walletId) {
        return walletService.getWalletBalance(walletId);
    }
}
