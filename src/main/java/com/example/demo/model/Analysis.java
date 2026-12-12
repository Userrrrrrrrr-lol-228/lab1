package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Analysis extends BaseEntity {
    public Long sampleId;
    public Long methodId;
    public String status;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public Double averageValue;
}
