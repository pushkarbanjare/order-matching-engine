package com.pushkar.ordermatchingengine.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

class OrderBookConcurrencyTest {

    @Test
    void shouldMatchExactTotalQuantityUnderConcurrentLoad() throws InterruptedException {
        OrderBook book = new OrderBook("TATA");

        Order bigSeller = new Order("TATA", OrderSide.SELL, new BigDecimal("100.00"), new BigDecimal("500"), "market-maker");
        book.submitOrder(bigSeller);

        int threadCount = 50;
        ExecutorService executor = Executors.newFixedThreadPool(10);
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger totalTradedQuantity = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            final int traderNum = i;
            executor.submit(() -> {
                try {
                    Order buy = new Order("TATA", OrderSide.BUY, new BigDecimal("100.00"), new BigDecimal("10"), "trader-" + traderNum);
                    List<Trade> trades = book.submitOrder(buy);
                    int qty = trades.stream().mapToInt(t -> t.getQuantity().intValue()).sum();
                    totalTradedQuantity.addAndGet(qty);
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();

        assertEquals(500, totalTradedQuantity.get(), "All 500 shares should be matched exactly once - no lost or duplicated trades");
        assertNull(book.getBestAskPrice(), "Seller should be fully filled with no ask remaining");
    }
}