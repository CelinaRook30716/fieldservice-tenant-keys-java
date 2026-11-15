package com.example.fieldservice;

import java.io.IOException;

public final class TenantCredentialService {
    private final InfraiHttpClient infrai;

    public TenantCredentialService(InfraiHttpClient infrai) { this.infrai = infrai; }

    public String provision(String tenantId, String email) throws IOException, InterruptedException {
        String keyEnvelope = infrai.send("POST", "/account/keys/create",
                "{\"project_id\":\"" + tenantId + "\",\"name\":\"field-service-" + tenantId
                        + "\",\"scopes\":[\"work_order.photos\",\"dispatch.status\",\"technician.follow_up\"],\"idempotency_key\":\"tenant-" + tenantId + "-key\"}");
        String userEnvelope = infrai.send("POST", "/auth/user/create",
                "{\"email\":\"" + email + "\",\"name\":\"Tenant " + tenantId
                        + "\",\"metadata\":{\"tenant_id\":\"" + tenantId + "\"},\"idempotency_key\":\"tenant-" + tenantId + "-user\"}");
        return "tenant=" + tenantId + "; keyResponse=" + keyEnvelope + "; userResponse=" + userEnvelope;
    }

    public String rotateTemporary(String temporaryId) throws IOException, InterruptedException {
        return infrai.send("POST", "/account/keys/rotate/" + temporaryId,
                "{\"grace_hours\":4,\"idempotency_key\":\"rotate-" + temporaryId + "\"}");
    }

    public String revokeTemporary(String temporaryId) throws IOException, InterruptedException {
        return infrai.send("DELETE", "/account/keys/revoke/" + temporaryId, null);
    }
}
