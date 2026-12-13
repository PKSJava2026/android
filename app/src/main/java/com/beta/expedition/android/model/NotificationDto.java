package com.beta.expedition.android.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.OffsetDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public class NotificationDto {
    private Long id;
    private String message;
    private Long changeRequestId;
    private boolean read;
    private OffsetDateTime createdAt;

    public NotificationDto() {}

    public Long id() { return id; }
    public String message() { return message; }
    public Long changeRequestId() { return changeRequestId; }
    public boolean read() { return read; }
    public OffsetDateTime createdAt() { return createdAt; }
}
