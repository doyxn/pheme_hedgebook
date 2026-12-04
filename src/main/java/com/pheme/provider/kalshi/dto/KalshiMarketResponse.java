package com.pheme.provider.kalshi.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

@Getter
@Setter
public class KalshiMarketResponse {

    private String ticker;

    @JsonProperty("event_ticker")
    private String eventTicker;

    @JsonProperty("market_type")
    private String marketType;

    @JsonProperty("yes_sub_title")
    private String yesSubTitle;

    @JsonProperty("no_sub_title")
    private String noSubTitle;

    @JsonProperty("created_time")
    private OffsetDateTime createdTime;

    @JsonProperty("updated_time")
    private OffsetDateTime updatedTime;

    @JsonProperty("open_time")
    private OffsetDateTime openTime;

    @JsonProperty("close_time")
    private OffsetDateTime closeTime;

    @JsonProperty("latest_expiration_time")
    private OffsetDateTime latestExpirationTime;

    @JsonProperty("settlement_timer_seconds")
    private Integer settlementTimerSeconds;

    @JsonProperty("yes_bid_dollars")
    private String yesBidDollars;

    @JsonProperty("yes_bid_size_fp")
    private String yesBidSizeFp;

    @JsonProperty("yes_ask_dollars")
    private String yesAskDollars;

    @JsonProperty("yes_ask_size_fp")
    private String yesAskSizeFp;

    @JsonProperty("no_bid_dollars")
    private String noBidDollars;

    @JsonProperty("no_ask_dollars")
    private String noAskDollars;

    @JsonProperty("last_price_dollars")
    private String lastPriceDollars;

    @JsonProperty("volume_fp")
    private String volumeFp;

    @JsonProperty("volume_24h_fp")
    private String volume24hFp;

    @JsonProperty("can_close_early")
    private Boolean canCloseEarly;

    @JsonProperty("open_interest_fp")
    private String openInterestFp;

    @JsonProperty("notional_value_dollars")
    private String notionalValueDollars;

    @JsonProperty("previous_yes_bid_dollars")
    private String previousYesBidDollars;

    @JsonProperty("previous_yes_ask_dollars")
    private String previousYesAskDollars;

    @JsonProperty("previous_price_dollars")
    private String previousPriceDollars;

    @JsonProperty("expiration_value")
    private String expirationValue;

    @JsonProperty("rules_primary")
    private String rulesPrimary;

    @JsonProperty("rules_secondary")
    private String rulesSecondary;

    @JsonProperty("price_level_structure")
    private String priceLevelStructure;

    @JsonProperty("price_ranges")
    private List<KalshiPriceRange> priceRanges;

    private String title;

    private String status;

    private String result;

    private String subtitle;

    @JsonProperty("expected_expiration_time")
    private OffsetDateTime expectedExpirationTime;

    @JsonProperty("expiration_time")
    private OffsetDateTime expirationTime;

    @JsonProperty("liquidity_dollars")
    private String liquidityDollars;

    @JsonProperty("settlement_value_dollars")
    private String settlementValueDollars;

    @JsonProperty("settlement_ts")
    private OffsetDateTime settlementTs;

    @JsonProperty("occurrence_datetime")
    private OffsetDateTime occurrenceDatetime;

    @JsonProperty("fee_waiver_expiration_time")
    private OffsetDateTime feeWaiverExpirationTime;

    @JsonProperty("early_close_condition")
    private String earlyCloseCondition;

    @JsonProperty("floor_strike")
    private Double floorStrike;

    @JsonProperty("cap_strike")
    private Double capStrike;

    @JsonProperty("functional_strike")
    private String functionalStrike;

    @JsonProperty("custom_strike")
    private Map<String, Object> customStrike;

    @JsonProperty("mve_collection_ticker")
    private String mveCollectionTicker;

    @JsonProperty("mve_selected_legs")
    private List<KalshiMveSelectedLeg> mveSelectedLegs;

    @JsonProperty("primary_participant_key")
    private String primaryParticipantKey;

    @JsonProperty("is_provisional")
    private Boolean isProvisional;

    @JsonProperty("exchange_index")
    private Integer exchangeIndex;
}
