package com.ecosort.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClassifyRequest(
        @NotBlank(message = "Enter a waste item to classify.")
        @Size(max = 120, message = "Keep the item description under 120 characters.")
        String itemName
) {
}
