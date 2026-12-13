package com.beta.expedition.android.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.OffsetDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RatingDto {
    private Long id;
    private Long orderId;
    private Long fromUserId;
    private String fromNickname;
    private Long toUserId;
    private int score;
    private String comment;
    private OffsetDateTime createdAt;

    public RatingDto() {}

    public Long id() { return id; }
    public Long orderId() { return orderId; }
    public Long fromUserId() { return fromUserId; }
    public String fromNickname() { return fromNickname; }
    public Long toUserId() { return toUserId; }
    public int score() { return score; }
    public String comment() { return comment; }
    public OffsetDateTime createdAt() { return createdAt; }
}
