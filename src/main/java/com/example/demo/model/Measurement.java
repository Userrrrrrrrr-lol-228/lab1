package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "measurements")
public class Measurement extends BaseEntity {
    public Long analysisId;
    public Double value;
    public Boolean confirmed;

    @Column(name = "measured_at")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public LocalDateTime time;
}
