package com.pushkar.ordermatchingengine.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.pushkar.ordermatchingengine.model.CancelResult;
import com.pushkar.ordermatchingengine.repository.TradeRepository;
import com.pushkar.ordermatchingengine.service.OrderBookService;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderBookService orderBookService;

    @MockitoBean
    private TradeRepository tradeRepository;

    @Test
    void submitOrderShouldReturn201WithValidRequest() throws Exception {
        when(orderBookService.submitOrder(any())).thenReturn(List.of());

        mockMvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"symbol":"TATA","side":"BUY","price":100.00,"quantity":10,"ownerId":"trader-1"}
                    """))
                .andExpect(status().isCreated());
    }

    @Test
    void submitOrderShouldReturn400WhenPriceIsMissing() throws Exception {
        mockMvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"symbol":"TATA","side":"BUY","quantity":10,"ownerId":"trader-1"}
                    """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void cancelOrderShouldReturn403WhenNotOwner() throws Exception {
        when(orderBookService.cancelOrder(any(), any(), any())).thenReturn(CancelResult.FORBIDDEN);

        mockMvc.perform(delete("/api/orders/TATA/some-id").param("ownerId", "trader-2"))
                .andExpect(status().isForbidden());
    }
}