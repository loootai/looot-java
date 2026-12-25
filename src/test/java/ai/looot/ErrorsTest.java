package ai.looot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ai.looot.model.Run;
import java.time.Duration;
import java.util.List;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.SocketPolicy;
import org.junit.jupiter.api.Test;

/** HTTP errors, retries and transport failures. */
class ErrorsTest extends TestSupport {

  @Test
  void nonJsonErrorFallsBackToStatusAndHeaderRequestId() {
    server.enqueue(new MockResponse().setResponseCode(500).setHeader("x-request-id", "req_hdr").setBody("upstream exploded"));
    LoootError error = assertThrows(LoootError.class, () -> client().balance());
    assertEquals(500, error.getStatus());
    assertEquals("http_500", error.getCode());
    assertEquals("GET /v1/balance failed with HTTP 500", error.getMessage());
    assertEquals("req_hdr", error.getRequestId());
    assertEquals("upstream exploded", error.getBody());
    assertNull(error.getBodyJson());
    assertTrue(error.isRetryable());
    assertEquals(1, server.getRequestCount());
  }

  @Test
  void validationErrorIsNotRetried() {
    reply(400, "{\"error\":{\"code\":\"validation_error\",\"message\":\"limit must be 1 to 50\",\"requestId\":\"req_2\"}}");
    LoootError error = assertThrows(LoootError.class, () -> client().listRuns(new ListRunsParams().limit(99)));
    assertEquals("validation_error", error.getCode());
    assertFalse(error.isRetryable());
    assertTrue(error.getRetryHint().startsWith("Fix the field"));
    assertEquals(1, server.getRequestCount());
    assertTrue(sleeps.isEmpty());
  }

  @Test
  void bodyRetryableAndRetryHintWinOverTheTable() {
    reply(409, "{\"error\":{\"code\":\"idempotency_conflict\",\"message\":\"Key reused\",\"requestId\":\"r\",\"retryable\":true,\"retryHint\":\"Use a new key.\"}}");
    LoootError error = assertThrows(LoootError.class, () -> client().run(RunRequest.of("x", map())));
    assertTrue(error.isRetryable());
    assertEquals("Use a new key.", error.getRetryHint());
    assertEquals(1, server.getRequestCount());
  }

  @Test
  void rateLimitIsRetriedWithSameIdempotencyKeyAndRetryAfter() throws Exception {
    server.enqueue(new MockResponse().setResponseCode(429).setHeader("retry-after", "3")
        .setBody("{\"error\":{\"code\":\"too_many_inflight_runs\",\"message\":\"Too many\",\"requestId\":\"r1\"}}"));
    reply(201, "{\"runId\":\"run_1\",\"status\":\"queued\"}");
    Run run = client().run(RunRequest.of("icypeas-email-verify", map("email", "a@b.co")));
    assertEquals("run_1", run.getRunId());
    String first = bodyOf(taken()).get("idempotencyKey").asText();
    String second = bodyOf(taken()).get("idempotencyKey").asText();
    assertEquals(first, second);
    assertEquals(List.of(Duration.ofSeconds(3)), sleeps);
  }

  @Test
  void retryAfterInBodyIsCappedAt30Seconds() {
    reply(503, "{\"error\":{\"code\":\"catalog_loading\",\"message\":\"Loading\",\"requestId\":\"r\"},\"retryAfterSeconds\":120}");
    ok("{\"query\":\"x\",\"endpoints\":[]}");
    client().search("x");
    assertEquals(List.of(Duration.ofSeconds(30)), sleeps);
  }

  @Test
  void retriesStopAfterMaxRetriesWithBackoff() {
    for (int i = 0; i < 3; i++) {
      reply(503, "{\"error\":{\"code\":\"storage_busy\",\"message\":\"Busy\",\"requestId\":\"r" + i + "\"}}");
    }
    LoootError error = assertThrows(LoootError.class, () -> client().balance());
    assertEquals("storage_busy", error.getCode());
    assertEquals("r2", error.getRequestId());
    assertTrue(error.isRetryable());
    assertEquals(3, server.getRequestCount());
    assertEquals(List.of(Duration.ofMillis(500), Duration.ofSeconds(1)), sleeps);
  }

  @Test
  void billingUnavailableIsNotRetried() {
    reply(503, "{\"error\":{\"code\":\"billing_unavailable\",\"message\":\"Billing down\",\"requestId\":\"r\"}}");
    LoootError error = assertThrows(LoootError.class, () -> client().balance());
    assertFalse(error.isRetryable());
    assertEquals(1, server.getRequestCount());
  }

  @Test
  void internalErrorIsRetriedOnceWithTheSameIdempotencyKey() throws Exception {
    reply(500, "{\"error\":{\"code\":\"internal_error\",\"message\":\"Oops\",\"requestId\":\"r1\"}}");
    reply(201, "{\"runId\":\"run_1\",\"status\":\"queued\"}");
    Run run = client().run(RunRequest.of("icypeas-email-verify", map("email", "a@b.co")));
    assertEquals("run_1", run.getRunId());
    assertEquals(bodyOf(taken()).get("idempotencyKey").asText(), bodyOf(taken()).get("idempotencyKey").asText());
    assertEquals(List.of(Duration.ofMillis(500)), sleeps);
  }

  @Test
  void repeatedInternalErrorStopsAfterOneRetry() {
    for (int i = 0; i < 3; i++) {
      reply(500, "{\"error\":{\"code\":\"internal_error\",\"message\":\"Oops\",\"requestId\":\"r" + i + "\"}}");
    }
    LoootError error = assertThrows(LoootError.class, () -> client().balance());
    assertEquals("r1", error.getRequestId());
    assertEquals(2, server.getRequestCount());
  }

  @Test
  void internalErrorIsNotRetriedWhenTheBodySaysSoOrOnCapabilityRequest() {
    reply(500, "{\"error\":{\"code\":\"internal_error\",\"message\":\"Oops\",\"retryable\":false}}");
    reply(500, "{\"error\":{\"code\":\"internal_error\",\"message\":\"Oops\"}}");
    assertThrows(LoootError.class, () -> client().balance());
    assertEquals(1, server.getRequestCount());
    assertThrows(LoootError.class, () -> client().capabilityRequest(CapabilityRequest.of("t", "d")));
    assertEquals(2, server.getRequestCount());
    assertTrue(sleeps.isEmpty());
  }

  @Test
  void retriesCanBeTurnedOff() {
    reply(429, "{\"error\":{\"code\":\"run_rate_limited\",\"message\":\"Slow down\",\"requestId\":\"r\"}}");
    LoootError error = assertThrows(LoootError.class, () -> builder().token(TOKEN).maxRetries(0).build().balance());
    assertEquals(429, error.getStatus());
    assertTrue(error.isRetryable());
    assertEquals(1, server.getRequestCount());
  }

  @Test
  void timeoutBecomesLoootError() {
    server.enqueue(new MockResponse().setSocketPolicy(SocketPolicy.NO_RESPONSE));
    Looot looot = builder().token(TOKEN).timeout(Duration.ofMillis(300)).maxRetries(0).build();
    LoootError error = assertThrows(LoootError.class, looot::balance);
    assertEquals(0, error.getStatus());
    assertEquals("timeout", error.getCode());
    assertTrue(error.isRetryable());
  }

  @Test
  void networkErrorBecomesLoootErrorAndIsRetried() throws Exception {
    String url = baseUrl();
    server.shutdown();
    Looot looot = Looot.builder().baseUrl(url).token(TOKEN).env(n -> null).sleeper(sleeps::add).build();
    LoootError error = assertThrows(LoootError.class, looot::balance);
    assertEquals(0, error.getStatus());
    assertEquals("network_error", error.getCode());
    assertTrue(error.isRetryable());
    assertEquals(2, sleeps.size());
  }

  @Test
  void capabilityRequestIsNotRetriedOnNetworkError() throws Exception {
    String url = baseUrl();
    server.shutdown();
    Looot looot = Looot.builder().baseUrl(url).token(TOKEN).env(n -> null).sleeper(sleeps::add).build();
    LoootError error = assertThrows(LoootError.class, () -> looot.capabilityRequest(CapabilityRequest.of("t", "d")));
    assertEquals("network_error", error.getCode());
    assertTrue(sleeps.isEmpty());
  }

  @Test
  void errorTextNeverContainsTheToken() {
    reply(401, "{\"error\":{\"code\":\"unauthorized\",\"message\":\"Invalid token\",\"requestId\":\"r\"}}");
    LoootError error = assertThrows(LoootError.class, () -> client().balance());
    assertFalse(error.toString().contains(TOKEN));
    assertFalse(error.getMessage().contains(TOKEN));
    assertFalse(client().toString().contains(TOKEN));
    assertEquals("unauthorized", error.getCode());
  }
}
