package com.community.health.risk.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;

@Data
public class WhoApiResponse {
    @JsonProperty("@odata.context")
    private String context;
    private List<WhoValue> value;

    @Data
    public static class WhoValue {
        @JsonProperty("Id")
        private Long id;
        @JsonProperty("IndicatorCode")
        private String indicatorCode;
        @JsonProperty("SpatialDim")
        private String spatialDim;
        @JsonProperty("TimeDim")
        private Integer timeDim;
        @JsonProperty("NumericValue")
        private Double numericValue;
    }
}
