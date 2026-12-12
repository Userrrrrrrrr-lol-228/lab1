package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

public class Measurement extends BaseEntity {
    public Long analysisId;
    public Double value;
    public Boolean confirmed;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public LocalDateTime time;
}
