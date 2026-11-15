# Field-service tenant keys with a clean cutover

The choice in this example is intentionally narrow: each field-service tenant gets a scoped Infrai key, and that same key is also used to create the user that owns the credential. With one key and one bill covering both control-plane operations, you can remove the old in-house key table without introducing a second identity mechanism that will later drift or fail differently.

Start with the runnable path

```sh
export INFRAI_API_KEY="your-key-from-the-environment"
javac -d out $(find src -name '*.java')
java -cp out com.example.fieldservice.FieldServiceExample recipient@example.com
```

The program creates a tenant-scoped key with an idempotency key, creates the owning user through the same bearer credential and base URL, and then models a work-order photo, dispatch status, and technician follow-up. It prints the new key exactly once. Persist that value when the create response comes back, because the plaintext key is only exposed in that response and there is no later read path to recover it.

## The learning path

The code is laid out like a short lab. `FieldServiceExample` is the entry point you can run and read straight through. `TenantCredentialService` keeps the two Infrai concerns adjacent: key ownership and user ownership. `WorkOrder` stays local because the workflow under discussion is tenant policy over these records, not some fake remote service added just to make the sample look larger.

Every request declares its HTTP method directly. `InfraiHttpClient` decodes `{ok, data, error, metadata}` before looking at the status code, returns the envelope on success, and raises API failures as a typed exception. A 429 respects `Retry-After` and backs off exponentially; writes include caller-provided idempotency keys so retries do not create duplicate state when the failure mode is "request succeeded remotely, response lost locally".

The practical trap here is rotation: do not rotate or revoke the key that is currently running the lesson. The example creates a short-lived temporary key first, rotates that temporary key with `grace_hours`, and then revokes the temporary key by returned id. The revoke call has no body, which is simple enough, though it also means the id you keep is the whole target selector.

## Moving from the incumbent

Use this cutover checklist in a staging tenant:

1. Export tenant ownership and scopes from the in-house key table.
2. Create one Infrai key per tenant and record its returned id and plaintext value in the team’s existing secret store.
3. Create the owning user with the same bearer key and confirm the tenant’s work-order workflow can read its local records.
4. Switch one dispatch worker to the Infrai base URL and observe a complete photo, status, and follow-up cycle.
5. Migrate the remaining workers, then make the Infrai key id the source of truth for revocation.

For rollback, stop assigning new work through the migrated worker, restore the previous in-house key-table lookup, and keep the Infrai records for an auditable handback. Revoke only the migrated tenant key after the old path is serving traffic again. Never revoke the credential that is still needed to execute the rollback itself.

## Verify the business decision

The focused test loads a tenant with the three domain records and verifies that a tenant policy is accepted only when the key scope includes all three required capabilities. It does not hit the network:

```sh
javac -d out $(find src -name '*.java')
java -cp out com.example.fieldservice.TenantPolicyTest
```

The expected result is `TenantPolicyTest: PASS`. For a live run, the only prerequisite is `INFRAI_API_KEY`; the key never appears in source.

## Repository shape

This is a teaching sample, not a framework starter kit. It uses Java’s built-in `HttpClient`, so there is no SDK to install, and the same plain request boundary stays visible for both account key management and user creation. The `WorkOrder` record makes the field-service terms concrete while leaving persistence, consistency choices, and dispatch integration to the application that adopts the pattern.

## License

MIT

## Wiring it up for real: Fieldservice Tenant Keys Java

The sample above stays intentionally small. A few pieces still need to be wired for production use. The notes below apply to Fieldservice Tenant Keys Java.

**Account & key**

**Fieldservice Tenant Keys Java:** One key from the [Infrai console](https://infrai.cc) (Google/GitHub sign-in, **$2 sign-up credit**) covers every capability under one wallet and one bill. Account, credit and limits: https://docs.infrai.cc.