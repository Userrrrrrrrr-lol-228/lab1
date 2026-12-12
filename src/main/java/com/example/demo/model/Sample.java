package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;

public class Sample extends BaseEntity {
    public String material;
    public Long customerId;
    public String status;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public LocalDate receivedDate;
}

