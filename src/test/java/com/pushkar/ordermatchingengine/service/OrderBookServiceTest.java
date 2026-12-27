package com.pushkar.ordermatchingengine.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.pushkar.ordermatchingengine.model.CancelResult;
import com.pushkar.ordermatchingengine.model.Order;
import com.pushkar.ordermatchingengine.model.OrderSide;

class OrderBookServiceTest {

    private OrderBookService service;

    @BeforeEach
    void setUp() {
        service = new OrderBookService();
    }

    @Test
    void shouldCreateSeparateIndependentBooksPerSymbol() {
        Order tataOrder = new Order("TATA", OrderSide.BUY, new BigDecimal("100"), new BigDecimal("10"), "trader-1");
        Order relianceOrder = new Order("RELIANCE", OrderSide.BUY, new BigDecimal("200"), new BigDecimal("5"), "trader-1");

        service.submitOrder(tataOrder);
        service.submitOrder(relianceOrder);

        assertEquals(new BigDecimal("100"), service.getBook("TATA").getBestBidPrice());
        assertEquals(new BigDecimal("200"), service.getBook("RELIANCE").getBestBidPrice());
    }

    @Test
    void cancelOrderShouldReturnNotFoundForUnknownSymbol() {
        CancelResult result = service.cancelOrder("UNKNOWN", "some-id", "trader-1");
        assertEquals(CancelResult.NOT_FOUND, result);
    }

    @Test
    void cancelOrderShouldDelegateToCorrectBook() {
        Order order = new Order("TATA", OrderSide.BUY, new BigDecimal("100"), new BigDecimal("10"), "trader-1");
        service.submitOrder(order);

        CancelResult result = service.cancelOrder("TATA", order.getOrderId(), "trader-1");
        assertEquals(CancelResult.SUCCESS, result);
    }
}