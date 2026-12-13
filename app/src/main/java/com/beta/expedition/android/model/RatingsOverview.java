package com.beta.expedition.android.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RatingsOverview {
    private RatingSummaryDto summary;
    private List<RatingDto> ratings;

    public RatingsOverview() {}

    public RatingSummaryDto summary() { return summary; }
    public List<RatingDto> ratings() { return ratings; }
}
