package com.beta.expedition.android.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.OffsetDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public class UserDto {
    private Long id;
    private String nickname;
    private String email;
    private Role role;
    private boolean active;
    private OffsetDateTime createdAt;

    public UserDto() {}

    public Long id() { return id; }
    public String nickname() { return nickname; }
    public String email() { return email; }
    public Role role() { return role; }
    public boolean active() { return active; }
    public OffsetDateTime createdAt() { return createdAt; }
}
