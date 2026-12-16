package com.foodcatalogue.order_service.controllers.handlers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import com.foodcatalogue.order_service.dto.OrderRequest;
import com.foodcatalogue.order_service.exceptions.OrderNotFoundException;
import com.foodcatalogue.order_service.exceptions.ProductNotFoundException;
import com.foodcatalogue.order_service.exceptions.ProductUnavailableException;

import feign.FeignException;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @SuppressWarnings("unused")
    private void endpoint(OrderRequest request) {
    }

    @Test
    void productNotFoundShouldReturn404() {
        var result = handler.handleNotFound(new ProductNotFoundException("Produto não encontrado."));

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(result.getBody()).containsEntry("error", "Produto não encontrado.");
    }

    @Test
    void productUnavailableShouldReturn400() {
        var result = handler.handleUnavailable(new ProductUnavailableException("Produto indisponível."));

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(result.getBody()).containsEntry("error", "Produto indisponível.");
    }

    @Test
    void orderNotFoundShouldReturn404() {
        var result = handler.handleOrderNotFound(new OrderNotFoundException("Pedido não encontrado."));

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(result.getBody()).containsEntry("error", "Pedido não encontrado.");
    }

    @Test
    void feignFailureShouldReturn503() {
        var exception = mock(FeignException.class);
        when(exception.getMessage()).thenReturn("Connection refused");

        var result = handler.handleFeign(exception);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
    }

    @Test
    void validationShouldReturnFieldErrors() throws NoSuchMethodException {
        var bindingResult = new BeanPropertyBindingResult(new Object(), "orderRequest");
        bindingResult.addError(new FieldError("orderRequest", "customerName", "must not be blank"));
        bindingResult.addError(new FieldError("orderRequest", "items[0].quantity", "must be greater than 0"));
        var parameter = new MethodParameter(
                GlobalExceptionHandlerTest.class.getDeclaredMethod("endpoint", OrderRequest.class), 0);

        var result = handler.handleValidation(new MethodArgumentNotValidException(parameter, bindingResult));

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(result.getBody())
                .containsEntry("customerName", "must not be blank")
                .containsEntry("items[0].quantity", "must be greater than 0");
    }
}
