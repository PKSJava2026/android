package com.beta.expedition.android.model;

public class CreateCooperationRequest {
    private String description;
    private String vehicleInfo;

    public CreateCooperationRequest() {}

    public CreateCooperationRequest(String description, String vehicleInfo) {
        this.description = description;
        this.vehicleInfo = vehicleInfo;
    }
}
