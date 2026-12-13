package com.beta.expedition.android.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.OffsetDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CooperationRequestDto {
    private Long id;
    private Long carrierId;
    private String carrierNickname;
    private String description;
    private String vehicleInfo;
    private CooperationStatus status;
    private OffsetDateTime createdAt;

    public CooperationRequestDto() {}

    public Long id() { return id; }
    public Long carrierId() { return carrierId; }
    public String carrierNickname() { return carrierNickname; }
    public String description() { return description; }
    public String vehicleInfo() { return vehicleInfo; }
    public CooperationStatus status() { return status; }
    public OffsetDateTime createdAt() { return createdAt; }
}
