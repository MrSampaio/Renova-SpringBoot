package com.renova.renova.features.products.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

public record CreateProductRequest(

        @NotBlank(message = "O nome é obrigatório.")
        String productName,

        String description,

        @NotBlank(message = "A categoria é obrigatória.")
        String category,

        @NotNull(message = "O preço é obrigatório.")
        @DecimalMin(value = "0.01", message = "O preço deve ser maior que zero.")
        @DecimalMax(value = "999999999.99", message = "O preço máximo permitido é R$ 999.999.999,99.")
        BigDecimal price,

        @NotBlank(message = "O tipo de tamanho é obrigatório.")
        String sizeType,

        @NotBlank(message = "O tamanho é obrigatório.")
        String size,

        @NotBlank(message = "O estado (condição) da roupa é obrigatório.")
        String condition


) {}