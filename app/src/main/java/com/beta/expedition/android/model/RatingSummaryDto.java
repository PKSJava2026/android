package com.beta.expedition.android.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RatingSummaryDto {
    private long count;
    private double average;

    public RatingSummaryDto() {}

    public long count() { return count; }
    public double average() { return average; }
}
