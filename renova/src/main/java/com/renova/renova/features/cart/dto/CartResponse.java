package com.renova.renova.features.cart.dto;

import com.renova.renova.features.cart.Cart;
import com.renova.renova.features.products.Product;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public record CartResponse(
        String cartId,
        List<Product> items,
        int itemCount,
        BigDecimal totalPrice
) {
    public static CartResponse from(Cart cart) {
        List<Product> items = cart.getProducts() != null ? cart.getProducts() : List.of();
        BigDecimal total = items.stream()
                .map(Product::getPrice)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartResponse(
                cart.getCartId(),
                items,
                items.size(),
                total
        );
    }
}