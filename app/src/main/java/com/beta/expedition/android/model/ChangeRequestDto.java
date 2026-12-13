package com.beta.expedition.android.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ChangeRequestDto {
    private Long id;
    private ContractKind kind;
    private Long contractId;
    private ChangeRequestType type;
    private Long initiatedBy;
    private String initiatorNickname;
    private BigDecimal proposedPrice;
    private String proposedTerms;
    private LocalDate proposedStartDate;
    private LocalDate proposedEndDate;
    private ChangeRequestStatus status;
    private OffsetDateTime createdAt;
    private OffsetDateTime resolvedAt;

    public ChangeRequestDto() {}

    public Long id() { return id; }
    public ContractKind kind() { return kind; }
    public Long contractId() { return contractId; }
    public ChangeRequestType type() { return type; }
    public Long initiatedBy() { return initiatedBy; }
    public String initiatorNickname() { return initiatorNickname; }
    public BigDecimal proposedPrice() { return proposedPrice; }
    public String proposedTerms() { return proposedTerms; }
    public LocalDate proposedStartDate() { return proposedStartDate; }
    public LocalDate proposedEndDate() { return proposedEndDate; }
    public ChangeRequestStatus status() { return status; }
    public OffsetDateTime createdAt() { return createdAt; }
    public OffsetDateTime resolvedAt() { return resolvedAt; }
}
