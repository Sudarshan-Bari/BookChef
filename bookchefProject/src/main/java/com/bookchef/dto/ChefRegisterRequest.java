package com.bookchef.dto;

import java.math.BigDecimal;
import java.util.Set;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChefRegisterRequest {

    @NotBlank
    private String name;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    @Size(min = 8)
    private String password;

    @NotBlank
    @Pattern(regexp = "^[0-9]{10}$")
    private String phone;

    @NotNull
    @PositiveOrZero
    private Integer experience;

    @NotBlank
    @Size(max = 1000)
    private String description;

    @NotNull
    @DecimalMin(value = "1.00")
    private BigDecimal hourlyRate;

    private String profileImageUrl;

    @NotBlank
    private String country;

    @NotBlank
    private String state;

    @NotBlank
    private String city;

    private String area;

    @NotBlank
    private String pincode;

    @PositiveOrZero
    private Integer serviceRadius;

    @NotEmpty(message = "Select at least one cuisine")
    private Set<Long> cuisineIds;
}