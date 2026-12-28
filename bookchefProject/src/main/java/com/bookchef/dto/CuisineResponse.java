package com.bookchef.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CuisineResponse {

    private Long id;
    private String cuisineName;
    private String description;
}