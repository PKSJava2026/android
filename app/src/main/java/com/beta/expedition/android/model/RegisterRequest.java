package com.beta.expedition.android.model;

public class RegisterRequest {
    private String nickname;
    private String email;
    private String password;
    private Role role;
    private String code;

    public RegisterRequest() {}

    public RegisterRequest(String nickname, String email, String password, Role role, String code) {
        this.nickname = nickname;
        this.email = email;
        this.password = password;
        this.role = role;
        this.code = code;
    }
}
