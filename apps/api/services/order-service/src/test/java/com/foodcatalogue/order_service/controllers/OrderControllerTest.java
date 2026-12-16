package com.foodcatalogue.order_service.controllers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;

import com.foodcatalogue.order_service.dto.ItemOrderRequest;
import com.foodcatalogue.order_service.dto.OrderRequest;
import com.foodcatalogue.order_service.dto.OrderResponse;
import com.foodcatalogue.order_service.services.OrderService;

@ExtendWith(MockitoExtension.class)
class OrderControllerTest {

    private static final UUID USER_ID = UUID.randomUUID();

    @Mock
    private OrderService orderService;

    @InjectMocks
    private OrderController orderController;

    private final OrderRequest request = new OrderRequest("Ana", "16999",
            List.of(new ItemOrderRequest(UUID.randomUUID(), 1)));

    private OrderResponse response(UUID userId) {
        return new OrderResponse(UUID.randomUUID(), "Ana", userId, "16999", new BigDecimal("10.00"), Instant.now(), List.of());
    }

    private Jwt jwt() {
        return Jwt.withTokenValue("token").header("alg", "RS256").subject(USER_ID.toString()).build();
    }

    @Test
    void createOrderShouldUseAuthenticatedUser() {
        var created = response(USER_ID);
        when(orderService.createOrder(request, USER_ID)).thenReturn(created);

        var result = orderController.createOrder(request, jwt());

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(result.getHeaders().getLocation()).hasToString("/orders/" + created.id());
        assertThat(result.getBody()).isEqualTo(created);
    }

    @Test
    void createOrderShouldAllowAnonymousRequest() {
        when(orderService.createOrder(request, null)).thenReturn(response(null));

        var result = orderController.createOrder(request, null);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        verify(orderService).createOrder(eq(request), isNull());
    }

    @Test
    void getOrdersShouldReturnOk() {
        when(orderService.getOrders()).thenReturn(List.of(response(USER_ID)));

        var result = orderController.getOrders();

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).hasSize(1);
    }

    @Test
    void updateOrderShouldReturnOk() {
        var id = UUID.randomUUID();
        var updated = response(USER_ID);
        when(orderService.updateOrder(id, request)).thenReturn(updated);

        var result = orderController.updateOrder(id, request);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isEqualTo(updated);
    }

    @Test
    void deleteOrderShouldReturnNoContent() {
        var id = UUID.randomUUID();

        var result = orderController.deleteOrder(id);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(orderService).deleteOrder(id);
    }

    @Test
    void getOrdersByUserIdShouldForwardPageable() {
        var pageable = PageRequest.of(0, 10);
        when(orderService.getOrdersByUserId(USER_ID, pageable)).thenReturn(List.of(response(USER_ID)));

        var result = orderController.getOrdersByUserId(USER_ID, pageable);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).hasSize(1);
    }

    @Test
    void repeatOrderShouldUseAuthenticatedUser() {
        var orderId = UUID.randomUUID();
        var repeated = response(USER_ID);
        when(orderService.repeatOrder(orderId, USER_ID)).thenReturn(repeated);

        var result = orderController.repeatOrder(orderId, jwt());

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(result.getHeaders().getLocation()).hasToString("/orders/" + repeated.id());
    }
}
