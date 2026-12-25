# Changelog

All notable changes to this SDK. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/)
and the version follows [Semantic Versioning](https://semver.org/).

## [Unreleased]

### Changed

- A 500 `internal_error` is retried once, with the same idempotency key. `capabilityRequest` is
  not retried on a 500.

### Fixed

- The README quickstart no longer throws when the gateway omits `available`.
- `mvnw` checks the SHA-256 of the Maven archive it downloads, on Linux and macOS.

## [0.1.0] - 2026-10-31

### Added

- `Looot` client on `java.net.http` with Jackson, for Java 17 and later.
- The 12 core methods: `catalogOverview`, `publicCatalog`, `publicCatalogItem`, `search`,
  `inspect`, `run`, `runJob`, `getRun`, `listRuns`, `cancelRun`, `runAttempts`, `balance`.
- Extended methods: `discover`, `catalogEndpoints`, `comparePublicCatalog`, `whoami`,
  `listTopUps`, `ledger`, `capabilityRequest`, `downloadMedia`.
- Helpers: `waitForRun`, `iterRuns`, `iterPublicCatalog`.
- Typed models that keep unknown fields, and `RunStatus` / `RunOutcome` that accept new values.
- `LoootError` with `status`, `code`, `requestId`, `retryable`, `retryHint`, `retryAfterSeconds`
  and a typed `topUp` on a 402.
- Automatic retries (default 2) on 429, retryable 503 and transport failures, with the same
  idempotency key.
- `sdk-<uuid>` idempotency keys when the caller gives none.
- `User-Agent: looot-java/0.1.0 java/<version>` and an optional `X-Looot-Agent`.
