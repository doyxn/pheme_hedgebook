package com.pheme.client;

import com.pheme.provider.kalshi.dto.GetEventResponse;
import com.pheme.provider.kalshi.dto.KalshiMarketResponse;
import com.pheme.provider.kalshi.dto.KalshiSeriesResponse;

import java.util.List;

public class KalshiClient {

    private List<KalshiMarketResponse> getMarkets(){
        List<KalshiMarketResponse> marketResponseList;
        return marketResponseList;
    }

    public GetEventResponse getEvent(String ticker){
        GetEventResponse eventResponse = new GetEventResponse();
        return eventResponse;
    }

    public List<KalshiSeriesResponse> getSeries(){
        List<KalshiSeriesResponse> seriesResponseList;
        return seriesResponseList;
    }
}
