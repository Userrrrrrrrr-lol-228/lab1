package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public abstract class BaseEntity {
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public Long id;
}
