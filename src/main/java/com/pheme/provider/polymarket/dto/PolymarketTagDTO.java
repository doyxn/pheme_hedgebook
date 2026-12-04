package com.pheme.provider.polymarket.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class PolymarketTagDTO {
    private String id;
    private String label;
    private String slug;
}
