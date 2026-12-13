package com.beta.expedition.android.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class LoginResponse {
    private String token;
    private UserDto user;

    public LoginResponse() {}

    public String token() { return token; }
    public UserDto user() { return user; }
}
