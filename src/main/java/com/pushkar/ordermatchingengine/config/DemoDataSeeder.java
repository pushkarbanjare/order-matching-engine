package com.pushkar.ordermatchingengine.config;

import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.pushkar.ordermatchingengine.model.Order;
import com.pushkar.ordermatchingengine.model.OrderSide;
import com.pushkar.ordermatchingengine.service.OrderBookService;

@Component
public class DemoDataSeeder implements CommandLineRunner {

    private final OrderBookService orderBookService;

    public DemoDataSeeder(OrderBookService orderBookService) {
        this.orderBookService = orderBookService;
    }

    @Override
    public void run(String... args) {
        seedSymbol("TATA", new BigDecimal("100.00"));
        seedSymbol("RELIANCE", new BigDecimal("2500.00"));
    }

    private void seedSymbol(String symbol, BigDecimal basePrice) {
        submit(symbol, OrderSide.BUY, basePrice.subtract(new BigDecimal("1.00")), new BigDecimal("10"), "demo-trader-1");
        submit(symbol, OrderSide.BUY, basePrice.subtract(new BigDecimal("2.00")), new BigDecimal("15"), "demo-trader-2");
        submit(symbol, OrderSide.SELL, basePrice.add(new BigDecimal("1.00")), new BigDecimal("10"), "demo-trader-3");
        submit(symbol, OrderSide.SELL, basePrice.add(new BigDecimal("2.00")), new BigDecimal("20"), "demo-trader-4");
    }

    private void submit(String symbol, OrderSide side, BigDecimal price, BigDecimal qty, String ownerId) {
        orderBookService.submitOrder(new Order(symbol, side, price, qty, ownerId));
    }
}