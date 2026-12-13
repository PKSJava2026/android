package com.beta.expedition.android.model;

public class LoginRequest {
    private String nickname;
    private String password;

    public LoginRequest() {}

    public LoginRequest(String nickname, String password) {
        this.nickname = nickname;
        this.password = password;
    }

    public String nickname() { return nickname; }
    public String password() { return password; }
}
