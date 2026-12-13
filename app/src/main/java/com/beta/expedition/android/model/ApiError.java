package com.beta.expedition.android.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ApiError {
    private int status;
    private String message;

    public ApiError() {}

    public int status() { return status; }
    public String message() { return message; }
}
