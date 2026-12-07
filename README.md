# Draft Service

Minimal immutable JSONB draft storage for the Temporal policy-creation pipeline.

## API

`POST /api/drafts` accepts any JSON document and returns a UUIDv7 `draftId`.

`GET /api/drafts/{draftId}` returns the stored JSON snapshot.

Drafts are immutable in v0.1. No insurance-domain schema is imposed by this service.
