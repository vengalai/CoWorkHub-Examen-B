package com.coworkhub.negocio.model;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum IncidentType {
    EQUIPMENT, CLEANING, NOISE, OTHER;

    @JsonCreator
    public static IncidentType fromValue(String value) {
        return IncidentType.valueOf(value);
    }
}
