package com.pheme.client;

import com.pheme.dto.EventResponse;
import com.pheme.dto.KalshiMarketResponse;

import java.util.List;

public class KalshiClient {

    private List<KalshiMarketResponse> getMarkets(){
        List<KalshiMarketResponse> marketResponseList;
        return marketResponseList;
    }

    public EventResponse getEvent(String ticker){
        EventResponse eventResponse = new EventResponse();
        return eventResponse;
    }

    public List<SeriesResponse> getSeries(){
        List<SeriesResponse> seriesResponseList;
        return seriesResponseList;
    }
}
