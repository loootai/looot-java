# looot-java

The Java client for [looot](https://looot.ai). Search the catalog, run a provider endpoint or a
job, read runs and check the balance. Java 17 or later. One dependency: Jackson.

API reference: https://docs.looot.ai/reference

## Install

Maven:

```xml
<dependency>
  <groupId>ai.looot</groupId>
  <artifactId>looot</artifactId>
  <version>0.1.0</version>
</dependency>
```

Gradle:

```kotlin
implementation("ai.looot:looot:0.1.0")
```

The package is not on Maven Central yet. Until it is, build it from this repo with
`./mvnw install` and use the coordinates above.

## Quickstart

Set `LOOOT_TOKEN` to an agent token or a dashboard API key. Then find a work email with the
`people.email.find` job, after checking the balance:

```java
Looot looot = Looot.create(); // reads LOOOT_TOKEN
Balance balance = looot.balance();
if (balance.getAvailable() != null && balance.getAvailable() <= 0) {
  System.out.println("Add credit: " + balance.getTopUpLink().url());
  return;
}
Run run = looot.runJob(JobRunRequest.of("people.email.find",
    Map.of("firstName", "Jane", "lastName", "Doe", "domain", "example.com"))
    .fallback(true).waitSeconds(20));
System.out.println(run.getStatus() + " " + run.getOutcome() + " " + run.getResult());
```

`fallback(true)` lets looot try the next provider on a miss. A miss is a normal answer, not an
error.

## Read the run, not the HTTP code

A run that failed comes back as a `Run` with `status` `failed` and an `error`. It does not
throw. Check `run.isSuccess()`, `run.getOutcome()` and `run.getError()`:

```java
if (run.isFailed()) {
  RunError error = run.getError();
  System.out.println(error.getCode() + ": " + error.getRetryHint());
}
```

`LoootError` is thrown only for a non-2xx answer, for a token route called with no token, and
for a network failure or timeout. It carries `getStatus()`, `getCode()`, `getMessage()`,
`getRequestId()`, `isRetryable()`, `getRetryHint()`, `getRetryAfterSeconds()`, `getBody()` and,
on a 402 `insufficient_balance`, `getTopUp().url()`.

```java
try {
  looot.run(RunRequest.of("icypeas-email-verify", Map.of("email", "jane.doe@example.com")));
} catch (LoootError e) {
  if ("insufficient_balance".equals(e.getCode())) {
    System.out.println("Add credit: " + e.getTopUp().url());
  }
}
```

## Methods

| Method | HTTP | Token | Cost |
| --- | --- | --- | --- |
| `catalogOverview()` | `GET /v1/catalog/overview` | no | free |
| `publicCatalog(params)` | `GET /v1/public-catalog` | no | free |
| `publicCatalogItem(id)` | `GET /v1/public-catalog/{id}` | no | free |
| `comparePublicCatalog(ids)` | `POST /v1/public-catalog/compare` | no | free |
| `search(q)` | `GET /v1/catalog/search` | `catalog.read` | free |
| `discover(params)` | `GET /v1/discover` | `catalog.read` | free |
| `catalogEndpoints(params)` | `GET /v1/catalog/endpoints` | `catalog.read` | free |
| `inspect(endpointId)` | `GET /v1/operations/{endpointId}` | yes | free |
| `run(request)` | `POST /v1/runs` | `runs.execute` | paid |
| `runJob(request)` | `POST /v1/runs` on `job:<id>` | `runs.execute` | paid |
| `getRun(runId)` | `GET /v1/runs/{runId}` | `runs.read` | free |
| `listRuns(params)` | `GET /v1/runs` | `runs.read` | free |
| `cancelRun(runId)` | `POST /v1/runs/{runId}/cancel` | `runs.execute` | free |
| `runAttempts(runId)` | `GET /v1/runs/{runId}/attempts` | `runs.read` | free |
| `balance()` | `GET /v1/balance` | `usage.read` | free |
| `listTopUps()` | `GET /v1/top-ups` | `usage.read` | free |
| `ledger(params)` | `GET /v1/ledger` | `usage.read` | free |
| `whoami()` | `GET /v1/whoami` | `organizations.read` | free |
| `capabilityRequest(request)` | `POST /v1/capability-requests` | yes | free |
| `downloadMedia(path)` | `GET <result.media.downloadPath>` | yes | free |

Helpers: `waitForRun(runId, timeout)` polls until the run settles. `iterRuns(params)` and
`iterPublicCatalog(params)` follow the cursor page by page.

Every response model keeps the fields it does not type. Read them with `get("field")` or
`extra()`. `RunStatus` and `RunOutcome` accept values this version does not know.

## Options

```java
Looot looot = Looot.builder()
    .token(System.getenv("MY_LOOOT_TOKEN")) // default: LOOOT_TOKEN, then LOOOT_API_KEY
    .baseUrl("http://localhost:8787")       // default: https://api.looot.ai
    .timeout(Duration.ofSeconds(75))        // per request, default 75 s
    .maxRetries(2)                          // 0 to 2, default 2
    .agent("my-app")                        // sent as X-Looot-Agent, analytics only
    .httpClient(HttpClient.newHttpClient()) // your own client, for a proxy or tests
    .build();
```

An explicit empty token means no token. It does not fall back to the environment.

## Retries and idempotency

Every `run` and `runJob` sends an `idempotencyKey`. The SDK generates `sdk-<uuid>` when you
give none. Build your own from your record, for example `lead-4821-email`, so a crashed worker
replays the run instead of paying twice.

The client retries 429, retryable 503 answers and network failures up to 2 times, with the same
key. A 500 `internal_error` is retried once. It waits `retry-after` when the gateway sends it,
capped at 30 s, else 0.5 s then 1 s. It never retries another 4xx. Set `maxRetries(0)` to turn this off.

After a failed run, or after `insufficient_balance`, run again with a new key. The same key only
replays the settled answer.

## Top-up

`balance()` never opens a payment session. Show the user `balance.getTopUpLink().url()`: the
checkout link when one is open, else the dashboard link. After payment, run again with a new key.

## Development

```sh
./mvnw verify
```

Tests use MockWebServer. No test calls the real API.

## Links

- Docs: https://docs.looot.ai
- API reference: https://docs.looot.ai/reference
- Run errors: https://docs.looot.ai/errors/run-errors
- looot: https://looot.ai

## License

MIT. See [LICENSE](LICENSE).
