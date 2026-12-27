package com.pushkar.ordermatchingengine.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.TreeMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class OrderBook {
    private final String symbol;
    private final TreeMap<BigDecimal, Queue<Order>> buyOrders = new TreeMap<>(Comparator.reverseOrder());
    private final TreeMap<BigDecimal, Queue<Order>> sellOrders = new TreeMap<>(Comparator.naturalOrder());
    private final ReentrantLock lock = new ReentrantLock();
    private final Map<String, Order> orderIndex = new HashMap<>();

    public OrderBook(String symbol) {
        this.symbol = symbol;
    }

    public List<Trade> submitOrder(Order order) {
        lock.lock();
        try {
            List<Trade> trades = new ArrayList<>();
            match(order, trades);
            if(order.getQuantity().compareTo(BigDecimal.ZERO) > 0) addToBook(order);
            return trades;
        } finally {
            lock.unlock();
        }
    }

    private void match(Order incoming, List<Trade> trades) {
        TreeMap<BigDecimal, Queue<Order>> oppositeBook = incoming.getSide() == OrderSide.BUY ? sellOrders : buyOrders;
        while(incoming.getQuantity().compareTo(BigDecimal.ZERO) > 0 && !oppositeBook.isEmpty()) {
            BigDecimal bestPrice = oppositeBook.firstKey();
            boolean priceCrosses = incoming.getSide() == OrderSide.BUY ? incoming.getPrice().compareTo(bestPrice) >= 0 : incoming.getPrice().compareTo(bestPrice) <= 0; 
            if(!priceCrosses) break;

            Queue<Order> queue = oppositeBook.get(bestPrice);
            Order resting = queue.peek();
            BigDecimal tradeQty = incoming.getQuantity().min(resting.getQuantity());

            String buyOrderId = incoming.getSide() == OrderSide.BUY ? incoming.getOrderId() : resting.getOrderId();
            String sellOrderId = incoming.getSide() == OrderSide.SELL ? incoming.getOrderId() : resting.getOrderId();

            trades.add(new Trade(buyOrderId, sellOrderId, bestPrice, tradeQty));
            log.info("Trade executed: symbol={}, qty={}, price={}, buyOrderId={}, sellOrderId={}", symbol, tradeQty, bestPrice, buyOrderId, sellOrderId);
            incoming.setQuantity(incoming.getQuantity().subtract(tradeQty));
            resting.setQuantity(resting.getQuantity().subtract(tradeQty));

            if(resting.getQuantity().compareTo(BigDecimal.ZERO) == 0) {
                queue.poll();
                orderIndex.remove(resting.getOrderId());
            }
            if(queue.isEmpty()) oppositeBook.remove((bestPrice));
        }
    }

    private void addToBook(Order order) {
        TreeMap<BigDecimal, Queue<Order>> book = order.getSide() == OrderSide.BUY ? buyOrders : sellOrders;
        book.computeIfAbsent(order.getPrice(), price -> new LinkedList<>()).add(order);
        orderIndex.put(order.getOrderId(), order);
    }

    public CancelResult cancelOrder(String orderId, String ownerId) {
        lock.lock();
        try {
            Order order = orderIndex.get(orderId);
            if(order == null) return CancelResult.NOT_FOUND;
            if (!order.getOwnerId().equals(ownerId)) return CancelResult.FORBIDDEN;

            TreeMap<BigDecimal, Queue<Order>> book = order.getSide() == OrderSide.BUY ? buyOrders : sellOrders;
            Queue<Order> queue = book.get(order.getPrice());

            if(queue != null) {
                queue.remove(order);
                if(queue.isEmpty()) book.remove(order.getPrice());
            }
            orderIndex.remove(orderId);
            return CancelResult.SUCCESS;
        } finally {
            lock.unlock();
        }
    }
    
    public BigDecimal getBestBidPrice() {
        lock.lock();
        try {
            return buyOrders.isEmpty() ? null : buyOrders.firstKey();
        } finally {
            lock.unlock();
        }
    }

    public BigDecimal getBestAskPrice() {
        lock.lock();
        try {
            return sellOrders.isEmpty() ? null : sellOrders.firstKey();
        } finally {
            lock.unlock();
        }
    }

    public List<PriceLevel> getBidDepth() {
        lock.lock();
        try {
            return buildDepth(buyOrders);
        } finally {
            lock.unlock();
        }
    }

    public List<PriceLevel> getAskDepth() {
        lock.lock();
        try {
            return buildDepth(sellOrders);
        } finally {
            lock.unlock();
        }
    }

    private List<PriceLevel> buildDepth(TreeMap<BigDecimal, Queue<Order>> book) {
        return book.entrySet().stream()
                .map(entry -> new PriceLevel(entry.getKey(), sumQuantity(entry.getValue())))
                .collect(Collectors.toList());
    }

    private BigDecimal sumQuantity(Queue<Order> queue) {
        BigDecimal total = BigDecimal.ZERO;
        for (Order order : queue) {
            total = total.add(order.getQuantity());
        }
        return total;
    }
}
