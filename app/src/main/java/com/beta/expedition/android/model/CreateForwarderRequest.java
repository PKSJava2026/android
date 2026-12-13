package com.beta.expedition.android.model;

public class CreateForwarderRequest {
    private String nickname;
    private String email;
    private String password;

    public CreateForwarderRequest() {}

    public CreateForwarderRequest(String nickname, String email, String password) {
        this.nickname = nickname;
        this.email = email;
        this.password = password;
    }
}
