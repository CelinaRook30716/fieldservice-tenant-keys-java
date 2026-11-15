package com.example.fieldservice;

import java.util.Set;

public final class TenantPolicyTest {
    public static void main(String[] args) {
        WorkOrder order = new WorkOrder("WO-1", "photo.jpg", "en_route", "confirm access code");
        Set<String> complete = Set.of("work_order.photos", "dispatch.status", "technician.follow_up");
        Set<String> incomplete = Set.of("work_order.photos", "dispatch.status");
        if (!TenantPolicy.accepts(order, complete) || TenantPolicy.accepts(order, incomplete)) {
            throw new AssertionError("tenant scope decision is incorrect");
        }
        System.out.println("TenantPolicyTest: PASS");
    }
}
