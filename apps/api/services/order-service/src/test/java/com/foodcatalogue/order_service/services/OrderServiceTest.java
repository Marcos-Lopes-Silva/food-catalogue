package com.foodcatalogue.order_service.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import com.foodcatalogue.order_service.dto.ItemOrderRequest;
import com.foodcatalogue.order_service.dto.OrderRequest;
import com.foodcatalogue.order_service.dto.ProductPriceResponse;
import com.foodcatalogue.order_service.exceptions.OrderNotFoundException;
import com.foodcatalogue.order_service.exceptions.ProductNotFoundException;
import com.foodcatalogue.order_service.exceptions.ProductUnavailableException;
import com.foodcatalogue.order_service.infra.client.ProductClient;
import com.foodcatalogue.order_service.models.Order;
import com.foodcatalogue.order_service.models.OrderItem;
import com.foodcatalogue.order_service.repositories.OrderRepository;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    private static final UUID PIZZA_ID = UUID.randomUUID();
    private static final UUID SODA_ID = UUID.randomUUID();
    private static final UUID USER_ID = UUID.randomUUID();

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductClient productClient;

    @InjectMocks
    private OrderService orderService;

    private ProductPriceResponse pizza() {
        return new ProductPriceResponse(PIZZA_ID, new BigDecimal("25.50"), "Pizza", true);
    }

    private ProductPriceResponse soda() {
        return new ProductPriceResponse(SODA_ID, new BigDecimal("8.00"), "Refri", true);
    }

    private OrderRequest request(ItemOrderRequest... items) {
        return new OrderRequest("Ana", "16999", List.of(items));
    }

    private Order existingOrder(UUID ownerId, OrderItem... items) {
        var order = Order.builder()
                .id(UUID.randomUUID())
                .userId(ownerId)
                .customerName("Ana")
                .customerTel("16999")
                .createdAt(Instant.parse("2026-12-01T12:00:00Z"))
                .build();
        for (var item : items) {
            order.addItem(item);
        }
        order.calculateTotal();
        return order;
    }

    private OrderItem orderItem(UUID productId, String price, int quantity) {
        return OrderItem.builder()
                .id(UUID.randomUUID())
                .productId(productId)
                .name("Antigo")
                .price(new BigDecimal(price))
                .quantity(quantity)
                .build();
    }

    @Test
    void findOrderByIdShouldReturnOrder() {
        var order = existingOrder(USER_ID);
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));

        assertThat(orderService.findOrderById(order.getId())).isSameAs(order);
    }

    @Test
    void findOrderByIdShouldThrowWhenMissing() {
        var id = UUID.randomUUID();
        when(orderRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.findOrderById(id))
                .isInstanceOf(OrderNotFoundException.class);
    }

    @Test
    void getOrdersShouldMapAllOrders() {
        when(orderRepository.findAll()).thenReturn(List.of(existingOrder(USER_ID), existingOrder(null)));

        assertThat(orderService.getOrders()).hasSize(2);
    }

    @Test
    void createOrderShouldPriceItemsFromCatalogAndSave() {
        when(productClient.getPrices(List.of(PIZZA_ID, SODA_ID))).thenReturn(List.of(pizza(), soda()));

        var response = orderService.createOrder(
                request(new ItemOrderRequest(PIZZA_ID, 2), new ItemOrderRequest(SODA_ID, 1)), USER_ID);

        var captor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).save(captor.capture());
        var saved = captor.getValue();
        assertThat(saved.getUserId()).isEqualTo(USER_ID);
        assertThat(saved.getCustomerName()).isEqualTo("Ana");
        assertThat(saved.getTotalPrice()).isEqualByComparingTo("59.00");
        assertThat(saved.getItems()).extracting(OrderItem::getProductId).containsExactly(PIZZA_ID, SODA_ID);
        assertThat(saved.getItems()).allSatisfy(item -> {
            assertThat(item.getId()).isNull();
            assertThat(item.getOrder()).isSameAs(saved);
        });
        assertThat(response.totalPrice()).isEqualByComparingTo("59.00");
        assertThat(response.items()).hasSize(2);
    }

    @Test
    void createOrderShouldAllowAnonymousCustomer() {
        when(productClient.getPrices(List.of(PIZZA_ID))).thenReturn(List.of(pizza()));

        var response = orderService.createOrder(request(new ItemOrderRequest(PIZZA_ID, 1)), null);

        assertThat(response.userId()).isNull();
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void createOrderShouldFailWhenProductIsMissing() {
        when(productClient.getPrices(List.of(PIZZA_ID))).thenReturn(List.of());

        assertThatThrownBy(() -> orderService.createOrder(request(new ItemOrderRequest(PIZZA_ID, 1)), USER_ID))
                .isInstanceOf(ProductNotFoundException.class);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void createOrderShouldFailWhenProductIsUnavailable() {
        var unavailable = new ProductPriceResponse(PIZZA_ID, new BigDecimal("25.50"), "Pizza", false);
        when(productClient.getPrices(List.of(PIZZA_ID))).thenReturn(List.of(unavailable));

        assertThatThrownBy(() -> orderService.createOrder(request(new ItemOrderRequest(PIZZA_ID, 1)), USER_ID))
                .isInstanceOf(ProductUnavailableException.class);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void updateOrderShouldReplaceItemsAndRecalculateTotal() {
        var order = existingOrder(USER_ID, orderItem(PIZZA_ID, "25.50", 2));
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));
        when(productClient.getPrices(List.of(SODA_ID))).thenReturn(List.of(soda()));

        var response = orderService.updateOrder(order.getId(),
                new OrderRequest("Bia", "222", List.of(new ItemOrderRequest(SODA_ID, 3))));

        assertThat(order.getCustomerName()).isEqualTo("Bia");
        assertThat(order.getCustomerTel()).isEqualTo("222");
        assertThat(order.getItems()).extracting(OrderItem::getProductId).containsExactly(SODA_ID);
        assertThat(order.getTotalPrice()).isEqualByComparingTo("24.00");
        assertThat(response.totalPrice()).isEqualByComparingTo("24.00");
        assertThat(response.createdAt()).isEqualTo(order.getCreatedAt());
    }

    @Test
    void updateOrderShouldFailWhenOrderIsMissing() {
        var id = UUID.randomUUID();
        when(orderRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.updateOrder(id, request(new ItemOrderRequest(PIZZA_ID, 1))))
                .isInstanceOf(OrderNotFoundException.class);
        verifyNoInteractions(productClient);
    }

    @Test
    void updateOrderShouldFailWhenProductIsMissing() {
        var order = existingOrder(USER_ID, orderItem(PIZZA_ID, "25.50", 1));
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));
        when(productClient.getPrices(anyList())).thenReturn(List.of());

        assertThatThrownBy(() -> orderService.updateOrder(order.getId(), request(new ItemOrderRequest(SODA_ID, 1))))
                .isInstanceOf(ProductNotFoundException.class);
    }

    @Test
    void updateOrderShouldFailWhenProductIsUnavailable() {
        var order = existingOrder(USER_ID, orderItem(PIZZA_ID, "25.50", 1));
        var unavailable = new ProductPriceResponse(SODA_ID, new BigDecimal("8.00"), "Refri", false);
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));
        when(productClient.getPrices(List.of(SODA_ID))).thenReturn(List.of(unavailable));

        assertThatThrownBy(() -> orderService.updateOrder(order.getId(), request(new ItemOrderRequest(SODA_ID, 1))))
                .isInstanceOf(ProductUnavailableException.class);
    }

    @Test
    void deleteOrderShouldDeleteExistingOrder() {
        var order = existingOrder(USER_ID);
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));

        orderService.deleteOrder(order.getId());

        verify(orderRepository).deleteById(order.getId());
    }

    @Test
    void deleteOrderShouldFailWhenOrderIsMissing() {
        var id = UUID.randomUUID();
        when(orderRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.deleteOrder(id)).isInstanceOf(OrderNotFoundException.class);
        verify(orderRepository, never()).deleteById(any());
    }

    @Test
    void getOrdersByUserIdShouldUseGivenPageable() {
        var pageable = PageRequest.of(1, 5, Sort.by("totalPrice"));
        when(orderRepository.findByUserId(USER_ID, pageable))
                .thenReturn(new PageImpl<>(List.of(existingOrder(USER_ID)), pageable, 6));

        var orders = orderService.getOrdersByUserId(USER_ID, pageable);

        assertThat(orders).hasSize(1);
        assertThat(orders.getFirst().userId()).isEqualTo(USER_ID);
    }

    @Test
    void repeatOrderShouldCreateNewOrderWithCurrentPrices() {
        var original = existingOrder(USER_ID, orderItem(PIZZA_ID, "20.00", 2));
        when(orderRepository.findById(original.getId())).thenReturn(Optional.of(original));
        when(productClient.getPrices(List.of(PIZZA_ID))).thenReturn(List.of(pizza()));

        var response = orderService.repeatOrder(original.getId(), USER_ID);

        var captor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).save(captor.capture());
        var saved = captor.getValue();
        assertThat(saved).isNotSameAs(original);
        assertThat(saved.getId()).isNull();
        assertThat(saved.getUserId()).isEqualTo(USER_ID);
        assertThat(saved.getItems()).singleElement().satisfies(item -> {
            assertThat(item.getId()).isNull();
            assertThat(item.getProductId()).isEqualTo(PIZZA_ID);
            assertThat(item.getPrice()).isEqualByComparingTo("25.50");
            assertThat(item.getQuantity()).isEqualTo(2);
        });
        assertThat(response.totalPrice()).isEqualByComparingTo("51.00");
        assertThat(original.getItems()).hasSize(1);
    }

    @Test
    void repeatOrderShouldNotAllowAnotherUsersOrder() {
        var original = existingOrder(UUID.randomUUID(), orderItem(PIZZA_ID, "20.00", 1));
        when(orderRepository.findById(original.getId())).thenReturn(Optional.of(original));

        assertThatThrownBy(() -> orderService.repeatOrder(original.getId(), USER_ID))
                .isInstanceOf(OrderNotFoundException.class);
        verifyNoInteractions(productClient);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void repeatOrderShouldFailWhenOrderIsMissing() {
        var id = UUID.randomUUID();
        when(orderRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.repeatOrder(id, USER_ID))
                .isInstanceOf(OrderNotFoundException.class);
    }

    @Test
    void repeatOrderShouldFailWhenProductIsNoLongerAvailable() {
        var original = existingOrder(USER_ID, orderItem(PIZZA_ID, "20.00", 1));
        var unavailable = new ProductPriceResponse(PIZZA_ID, new BigDecimal("25.50"), "Pizza", false);
        when(orderRepository.findById(original.getId())).thenReturn(Optional.of(original));
        when(productClient.getPrices(List.of(PIZZA_ID))).thenReturn(List.of(unavailable));

        assertThatThrownBy(() -> orderService.repeatOrder(original.getId(), USER_ID))
                .isInstanceOf(ProductUnavailableException.class);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void repeatOrderShouldFailWhenProductWasRemoved() {
        var original = existingOrder(USER_ID, orderItem(PIZZA_ID, "20.00", 1));
        when(orderRepository.findById(original.getId())).thenReturn(Optional.of(original));
        when(productClient.getPrices(List.of(PIZZA_ID))).thenReturn(List.of());

        assertThatThrownBy(() -> orderService.repeatOrder(original.getId(), USER_ID))
                .isInstanceOf(ProductNotFoundException.class);
        verify(orderRepository, never()).save(any());
    }
}
