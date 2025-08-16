package com.ask0n.test.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record WalletOperationRequest(

        @NotNull(message = "walletId cannot be null")
        UUID walletId,

        @NotNull(message = "operationType cannot be null")
        OperationType operationType,

        @NotNull(message = "amount cannot be null")
        @DecimalMin(value = "0.01", message = "amount must be greater than or equal to 0.01")
        BigDecimal amount
) {}
