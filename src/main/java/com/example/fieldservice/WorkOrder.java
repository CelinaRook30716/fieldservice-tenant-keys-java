package com.example.fieldservice;

import java.util.Objects;

public record WorkOrder(String id, String photoUrl, String dispatchStatus, String technicianFollowUp) {
    public WorkOrder {
        Objects.requireNonNull(id);
        Objects.requireNonNull(photoUrl);
        Objects.requireNonNull(dispatchStatus);
        Objects.requireNonNull(technicianFollowUp);
    }
}
