package com.beta.expedition.android.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class UpdatedCountResponse {
    private int updated;

    public UpdatedCountResponse() {}

    public int updated() { return updated; }
}
