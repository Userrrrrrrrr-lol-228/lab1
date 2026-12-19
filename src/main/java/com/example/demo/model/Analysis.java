package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

@Entity
@Table(name = "analyses")
public class Analysis extends BaseEntity {
    public enum Status { DRAFT, IN_PROGRESS, PASSED, FAILED, CANCELLED }

    public Long sampleId;
    public Long methodId;

    @Enumerated(EnumType.STRING)
    public Status status;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public Double averageValue;
}
