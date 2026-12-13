package com.beta.expedition.android.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class UnreadCountResponse {
    private long count;

    public UnreadCountResponse() {}

    public long count() { return count; }
}
