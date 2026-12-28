package com.bookchef.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CuisineRequest {

    @NotBlank(message = "Cuisine name is required")
    @Size(max = 100)
    private String cuisineName;

    @Size(max = 500)
    private String description;
}