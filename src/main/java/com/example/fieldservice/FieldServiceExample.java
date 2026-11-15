package com.example.fieldservice;

import java.util.Set;

public final class FieldServiceExample {
    public static void main(String[] args) throws Exception {
        String key = System.getenv("INFRAI_API_KEY");
        if (key == null || key.isBlank()) throw new IllegalStateException("Set INFRAI_API_KEY before running");
        if (args.length != 1 || args[0].isBlank()) {
            throw new IllegalArgumentException("Usage: java -cp out com.example.fieldservice.FieldServiceExample <recipient-email>");
        }
        WorkOrder order = new WorkOrder("WO-1042", "photo-1042.jpg", "dispatched", "call customer after repair");
        if (!TenantPolicy.accepts(order, Set.of("work_order.photos", "dispatch.status", "technician.follow_up"))) {
            throw new IllegalStateException("tenant policy rejected the work order");
        }
        TenantCredentialService service = new TenantCredentialService(new InfraiHttpClient(key));
        System.out.println(service.provision("tenant-berlin-7", args[0]));
        System.out.println("Local work order accepted: " + order.id());
        System.out.println("Create a separate temporary key before calling rotateTemporary or revokeTemporary.");
    }
}
