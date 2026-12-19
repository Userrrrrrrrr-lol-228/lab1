package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "samples")
public class Sample extends BaseEntity {
    public enum Status { RECEIVED, IN_PROGRESS, ACCEPTED, REJECTED }

    public String material;
    public Long customerId;

    @Enumerated(EnumType.STRING)
    public Status status;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public LocalDate receivedDate;
}

