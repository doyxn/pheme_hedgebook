package com.pheme.provider.kalshi.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/*
models the response from "GET /events"
 */
@Getter
@Setter
public class GetEventsResponse {
    private List<KalshiEventResponse> events;
    private String cursor;
}
