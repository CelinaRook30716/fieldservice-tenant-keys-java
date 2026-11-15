package com.example.fieldservice;

import java.util.Set;

public final class TenantPolicy {
    private static final Set<String> REQUIRED = Set.of("work_order.photos", "dispatch.status", "technician.follow_up");

    private TenantPolicy() { }

    public static boolean accepts(WorkOrder order, Set<String> scopes) {
        return order != null && !order.photoUrl().isBlank() && !order.dispatchStatus().isBlank()
                && !order.technicianFollowUp().isBlank() && scopes.containsAll(REQUIRED);
    }
}
