package com.beta.expedition.android.model;

public class RatingRequest {
    private int score;
    private String comment;

    public RatingRequest() {}

    public RatingRequest(int score, String comment) {
        this.score = score;
        this.comment = comment;
    }
}
