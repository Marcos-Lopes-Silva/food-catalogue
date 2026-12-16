package com.foodcatalogue.order_service.services;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.foodcatalogue.order_service.dto.ItemOrderRequest;
import com.foodcatalogue.order_service.dto.OrderRequest;
import com.foodcatalogue.order_service.dto.OrderResponse;
import com.foodcatalogue.order_service.exceptions.OrderNotFoundException;
import com.foodcatalogue.order_service.exceptions.ProductNotFoundException;
import com.foodcatalogue.order_service.exceptions.ProductUnavailableException;
import com.foodcatalogue.order_service.infra.client.ProductClient;
import com.foodcatalogue.order_service.models.Order;
import com.foodcatalogue.order_service.models.OrderItem;
import com.foodcatalogue.order_service.repositories.OrderRepository;


@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductClient productClient;

    public OrderService(OrderRepository orderRepository, ProductClient productClient) {
        this.orderRepository = orderRepository;
        this.productClient = productClient;
    }

    public Order findOrderById(UUID id) {
        return this.orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Pedido não encontrado."));
    }

    public List<OrderResponse> getOrders() {
        var orders = this.orderRepository.findAll();

        return orders.stream()
                .map(OrderResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional
    public OrderResponse createOrder(OrderRequest orderRequest, UUID userId) {

        var order = Order.builder()
                .userId(userId)
                .customerName(orderRequest.customerName())
                .customerTel(orderRequest.customerTel())
                .build();

        var productPrices = productClient
                .getPrices(orderRequest.items().stream().map(ItemOrderRequest::id).toList());
        orderRequest.items().forEach(item -> {
            var product = productPrices.stream()
                    .filter(i -> i.productId().equals(item.id()))
                    .findFirst()
                    .orElseThrow(() -> new ProductNotFoundException("Produto não encontrado."));
            
                    if (!product.available()) {
                throw new ProductUnavailableException("Produto indisponível.");
            }

            order.addItem(product.toEntity(item.quantity()));
        });

        order.calculateTotal();
        this.orderRepository.save(order);

        return OrderResponse.fromEntity(order);
    }

    @Transactional
    public OrderResponse updateOrder(UUID id, OrderRequest orderRequest) {
        var order = findOrderById(id);

        var productPrices = productClient
                .getPrices(orderRequest.items().stream().map(ItemOrderRequest::id).toList());
        order.clearItems();
        order.updateDetails(
                orderRequest.customerName(),
                orderRequest.customerTel());

        orderRequest.items().forEach(item -> {
            var product = productPrices.stream()
                    .filter(i -> i.productId().equals(item.id()))
                    .findFirst()
                    .orElseThrow(() -> new ProductNotFoundException("Produto não encontrado."));

            if (!product.available()) {
                throw new ProductUnavailableException("Produto indisponível.");
            }
            
            order.addItem(product.toEntity(item.quantity()));
        });

        order.calculateTotal();

        return OrderResponse.fromEntity(order);
    }

    @Transactional
    public void deleteOrder(UUID id) {
        this.orderRepository.deleteById(findOrderById(id).getId());
    }

    public List<OrderResponse> getOrdersByUserId(UUID userId, Pageable pageable) {
        var orders = this.orderRepository.findByUserId(userId, pageable);

        return orders.stream()
                .map(OrderResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional
    public OrderResponse repeatOrder(UUID orderId, UUID userId) {
        var originalOrder = this.orderRepository.findById(orderId).filter(order -> userId.equals(order.getUserId())) 
                .orElseThrow(() -> new OrderNotFoundException("Pedido não encontrado."));

        var newOrder = Order.builder()
                .userId(userId)
                .customerName(originalOrder.getCustomerName())
                .customerTel(originalOrder.getCustomerTel())
                .build();

        var productPrices = productClient
                .getPrices(originalOrder.getItems().stream().map(OrderItem::getProductId).toList());

        originalOrder.getItems().forEach(item -> {
            var product = productPrices.stream()
                    .filter(i -> i.productId().equals(item.getProductId()))
                    .findFirst()
                    .orElseThrow(() -> new ProductNotFoundException("Produto não encontrado."));
            if (!product.available()) {
                throw new ProductUnavailableException("Produto indisponível.");
            }
            newOrder.addItem(product.toEntity(item.getQuantity()));
        });

        newOrder.calculateTotal();

        this.orderRepository.save(newOrder);

        return OrderResponse.fromEntity(newOrder);
    }

}
