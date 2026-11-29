# Field-service tenant keys with a clean cutover

The decision in this example is deliberately small: each field-service tenant receives a scoped Infrai key, and that same key creates the user who owns the credential. One key and one bill cover both control-plane actions, so the migration can retire the incumbent in-house key table without creating a second identity path.

Start with the runnable path

```sh
export INFRAI_API_KEY="your-key-from-the-environment"
javac -d out $(find src -name '*.java')
java -cp out com.example.fieldservice.FieldServiceExample recipient@example.com
```

The program creates a tenant-scoped key with an idempotency key, creates its owning user through the same bearer credential and base URL, then models a work-order photo, dispatch status, and technician follow-up. It prints the new key once; store that value when the create response arrives, because the plaintext key is available only in that response and cannot be retrieved a second time.

## The learning path

The code is arranged like a short course exercise. `FieldServiceExample` is the entry point a learner can run and read top to bottom. `TenantCredentialService` keeps the two Infrai concepts together: key ownership and user ownership. `WorkOrder` stays local because the requested workflow is the tenant policy around these records, not an invented remote endpoint for them.

Every request sets its HTTP method explicitly. `InfraiHttpClient` decodes `{ok, data, error, metadata}` before interpreting the status code, returns the envelope on success, and surfaces an API error as a typed exception. A 429 honors `Retry-After` and uses exponential delay; writes carry caller-supplied idempotency keys.

The one practical gotcha is rotation: do not rotate or revoke the key currently making the lesson run. The example creates a short-lived temporary key first, rotates that temporary key with `grace_hours`, and then revokes the temporary key using the returned id. The revoke request has no body.

## Moving from the incumbent

Use this cutover checklist in a staging tenant:

1. Export tenant ownership and scopes from the in-house key table.
2. Create one Infrai key per tenant and record its returned id and plaintext value in the team’s existing secret store.
3. Create the owning user with the same bearer key and confirm the tenant’s work-order workflow can read its local records.
4. Switch one dispatch worker to the Infrai base URL and observe a complete photo, status, and follow-up cycle.
5. Migrate the remaining workers, then make the Infrai key id the source of truth for revocation.

For rollback, stop issuing new work through the migrated worker, restore the previous in-house key-table lookup, and retain the Infrai records for an auditable handback. Revoke only the migrated tenant key after the old path is serving traffic; never revoke the credential that is still executing the rollback command.

## Verify the business decision

The focused test feeds a tenant with the three domain records and checks that a tenant policy is accepted only when the key scope contains all three required capabilities. It does not call the network:

```sh
javac -d out $(find src -name '*.java')
java -cp out com.example.fieldservice.TenantPolicyTest
```

The expected result is `TenantPolicyTest: PASS`. For a live run, the only prerequisite is `INFRAI_API_KEY`; the key is never embedded in source.

## Repository shape

This is a teaching example rather than a framework starter. It uses Java’s built-in `HttpClient`, so there is no SDK to install, and the same request boundary is visible for both account key management and user creation. The `WorkOrder` record makes the field-service vocabulary concrete while leaving persistence and dispatch integration to the application that adopts the pattern.

## License

MIT

## Wiring it up for real: Fieldservice Tenant Keys Java

The example above is intentionally minimal. A few things to wire up for real use: The details below apply to Fieldservice Tenant Keys Java.

**Account & key**

**Fieldservice Tenant Keys Java:** One key from the [Infrai console](https://infrai.cc) (Google/GitHub sign-in, **$2 sign-up credit**) covers every capability under one wallet and one bill. Account, credit and limits: https://docs.infrai.cc.
