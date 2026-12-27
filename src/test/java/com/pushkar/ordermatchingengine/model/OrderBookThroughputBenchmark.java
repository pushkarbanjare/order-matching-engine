package com.pushkar.ordermatchingengine.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

class OrderBookThroughputBenchmark {

    @Test
    void measureThroughputUnderConcurrentLoad() throws InterruptedException {
        OrderBook book = new OrderBook("TATA");

        int warmupOrders = 10_000;
        int benchmarkOrders = 100_000;
        int threadCount = 8;

        // Warm-up first: lets the JVM JIT-compile hot code paths so the real
        // measurement isn't skewed by one-time startup/interpretation overhead
        runOrders(book, warmupOrders, threadCount);

        long start = System.nanoTime();
        runOrders(book, benchmarkOrders, threadCount);
        long elapsedNanos = System.nanoTime() - start;

        double elapsedSeconds = elapsedNanos / 1_000_000_000.0;
        double throughput = benchmarkOrders / elapsedSeconds;

        System.out.printf("Processed %d orders in %.3f sec -> %.0f orders/sec%n",
                benchmarkOrders, elapsedSeconds, throughput);
    }

    private void runOrders(OrderBook book, int totalOrders, int threadCount) throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(totalOrders);

        for (int i = 0; i < totalOrders; i++) {
            final int n = i;
            executor.submit(() -> {
                try {
                    OrderSide side = (n % 2 == 0) ? OrderSide.BUY : OrderSide.SELL;
                    BigDecimal price = BigDecimal.valueOf(100 + (n % 5)); // spread across a few price levels
                    Order order = new Order("TATA", side, price, BigDecimal.ONE, "bench-trader-" + n);
                    book.submitOrder(order);
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();
    }
}