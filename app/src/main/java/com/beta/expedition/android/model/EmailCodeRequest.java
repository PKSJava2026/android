package com.beta.expedition.android.model;

public class EmailCodeRequest {
    private String email;

    public EmailCodeRequest() {}

    public EmailCodeRequest(String email) {
        this.email = email;
    }

    public String email() { return email; }
}
