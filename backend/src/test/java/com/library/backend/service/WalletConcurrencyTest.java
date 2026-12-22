package com.library.backend.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.library.backend.entity.User;
import com.library.backend.repository.UserRepository;
import com.library.backend.repository.WalletRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Needs a database, like BackendApplicationTests. */
@SpringBootTest
class WalletConcurrencyTest {

    private static final int REQUESTS = 8;

    @Autowired
    private WalletService walletService;
    @Autowired
    private UserRepository users;
    @Autowired
    private WalletRepository wallets;

    @Test
    void simultaneousPaymentsAreAllCharged() throws Exception {
        User user = newUser("pay@example.test");
        walletService.depositFunds(user.getEmail(), new BigDecimal("100.00"));

        inParallel(() -> {
            walletService.withdrawFunds(user, new BigDecimal("10.00"));
            return null;
        });

        assertThat(wallets.findByUser(user).orElseThrow().getBalance()).isEqualByComparingTo("20.00");
    }

    @Test
    void simultaneousDepositsAreAllKept() throws Exception {
        User user = newUser("save@example.test");
        walletService.depositFunds(user.getEmail(), new BigDecimal("1.00"));

        inParallel(() -> walletService.depositFunds(user.getEmail(), new BigDecimal("10.00")));

        assertThat(wallets.findByUser(user).orElseThrow().getBalance()).isEqualByComparingTo("81.00");
    }

    private User newUser(String email) {
        User user = new User();
        user.setEmail(email);
        user.setName("Test");
        user.setPassword("{noop}x");
        return users.save(user);
    }

    private static void inParallel(Callable<?> request) throws Exception {
        try (ExecutorService pool = Executors.newFixedThreadPool(REQUESTS)) {
            List<? extends Callable<?>> all = IntStream.range(0, REQUESTS).mapToObj(i -> request).toList();
            for (Callable<?> one : all) {
                pool.submit(one);
            }
        }
    }
}
