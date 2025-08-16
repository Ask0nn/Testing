package com.ask0n.test;

import com.ask0n.test.dto.OperationType;
import com.ask0n.test.dto.WalletOperationRequest;
import com.ask0n.test.model.Wallet;
import com.ask0n.test.repository.WalletRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TestApplicationTests {
    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private WalletRepository walletRepository;

    private final UUID testWalletId = UUID.fromString("a1b2c3d4-e5f6-7890-1234-567890abcdef");

    @BeforeEach
    void setUp() {
        walletRepository.deleteAll();
        Wallet wallet = new Wallet();
        wallet.setId(testWalletId);
        wallet.setBalance(BigDecimal.valueOf(1000));
        walletRepository.save(wallet);
    }

    @Test
    void contextLoads() {
        assertNotNull(restTemplate);
    }

    @Test
    void deposit200() {
        WalletOperationRequest request = new WalletOperationRequest(
          testWalletId,
          OperationType.DEPOSIT,
          BigDecimal.valueOf(2000)
        );

        ResponseEntity<Void> response = restTemplate.postForEntity("/wallet", request, Void.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

        Wallet wallet = walletRepository.findById(testWalletId).orElseThrow();
        assertThat(wallet.getBalance()).isEqualTo(BigDecimal.valueOf(3000));
    }

    @Test
    void deposit404() {
        WalletOperationRequest request = new WalletOperationRequest(
                UUID.randomUUID(),
                OperationType.DEPOSIT,
                BigDecimal.valueOf(2000)
        );

        ResponseEntity<Void> response = restTemplate.postForEntity("/wallet", request, Void.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void withdraw200() {
        WalletOperationRequest request = new WalletOperationRequest(
                testWalletId,
                OperationType.WITHDRAW,
                BigDecimal.valueOf(500)
        );

        ResponseEntity<Void> response = restTemplate.postForEntity("/wallet", request, Void.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

        Wallet wallet = walletRepository.findById(testWalletId).orElseThrow();
        assertThat(wallet.getBalance()).isEqualTo(BigDecimal.valueOf(500));
    }

    @Test
    void withdraw404() {
        WalletOperationRequest request = new WalletOperationRequest(
                UUID.randomUUID(),
                OperationType.WITHDRAW,
                BigDecimal.valueOf(500)
        );

        ResponseEntity<Void> response = restTemplate.postForEntity("/wallet", request, Void.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void withdraw409() {
        WalletOperationRequest request = new WalletOperationRequest(
                testWalletId,
                OperationType.WITHDRAW,
                BigDecimal.valueOf(10000000)
        );

        ResponseEntity<Void> response = restTemplate.postForEntity("/wallet", request, Void.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void getBalance200() {
        ResponseEntity<Wallet> response = restTemplate.getForEntity("/wallets/" + testWalletId, Wallet.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertNotNull(response.getBody());
        assertThat(response.getBody().getBalance()).isEqualTo(BigDecimal.valueOf(1000));
    }

    @Test
    void getBalance404() {
        ResponseEntity<Wallet> response = restTemplate.getForEntity("/wallets/" + UUID.randomUUID(), Wallet.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
