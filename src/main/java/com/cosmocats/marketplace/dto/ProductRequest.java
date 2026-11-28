package com.cosmocats.marketplace.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.cosmocats.marketplace.validation.CosmicWordCheck;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductRequest {

    @NotBlank(message = "must not be blank")
    @Size(min = 3, max = 100, message = "must be between 3 and 100 characters")
    @CosmicWordCheck
    private String name;

    @Size(max = 500, message = "must be at most 500 characters")
    private String description;

    @NotNull(message = "must not be null")
    @DecimalMin(value = "0.0", inclusive = false, message = "must be greater than 0")
    private BigDecimal price;

    @NotNull(message = "must not be null")
    private Long categoryId;

}