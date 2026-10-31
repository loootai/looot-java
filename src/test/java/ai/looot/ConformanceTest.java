package ai.looot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ai.looot.model.CatalogOverview;
import ai.looot.model.Prefer;
import ai.looot.model.Run;
import ai.looot.model.RunStatus;
import ai.looot.model.SearchResult;
import com.fasterxml.jackson.databind.JsonNode;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.Test;

/** The eight conformance tests from section 12 of the looot SDK contract. */
class ConformanceTest extends TestSupport {

  @Test
  void catalogOverviewSendsTopicAndNoAuthorization() throws Exception {
    ok("{\"revision\":\"118131\",\"topic\":\"email\",\"matchCount\":74,\"truncated\":true,"
        + "\"jobs\":[{\"id\":\"people.email.find\",\"providerCount\":17,\"cheapestPerCall\":0.003598,\"cheapestPerResult\":0.019}]}");
    CatalogOverview overview = client().catalogOverview(new CatalogOverviewParams().topic("email"));
    RecordedRequest request = taken();
    assertEquals("GET", request.getMethod());
    assertEquals("/v1/catalog/overview?topic=email", request.getPath());
    assertNull(request.getHeader("Authorization"));
    assertEquals("application/json", request.getHeader("Accept"));
    assertNull(request.getHeader("Content-Type"));
    assertEquals("118131", overview.getRevision());
    assertEquals(74, overview.getMatchCount());
    assertEquals("people.email.find", overview.getJobs().get(0).getId());
    assertEquals(0.019, overview.getJobs().get(0).getCheapestPerResult());
  }

  @Test
  void searchSendsBearerAndMapsParamsAndDropsUnset() throws Exception {
    ok("{\"query\":\"verify an email\",\"total\":7,\"nextOffset\":5,\"endpoints\":[{\"endpointId\":\"icypeas-email-verify\","
        + "\"capability\":\"people.email.verify\",\"estimatedPrice\":0.0019,\"priceBasis\":\"perCall\",\"access\":\"runs_now\","
        + "\"works\":{\"rate\":0.98,\"runs\":120,\"p50Ms\":380,\"thin\":false}}]}");
    SearchResult result =
        client().search(new SearchParams().q("verify an email").prefer(Prefer.CHEAPEST).maxPriceMicros(5000L).keyless(true));
    RecordedRequest request = taken();
    assertEquals("Bearer " + TOKEN, request.getHeader("Authorization"));
    assertEquals("/v1/catalog/search?q=verify+an+email&prefer=cheapest&maxPriceMicros=5000&keyless=true", request.getPath());
    assertFalse(request.getPath().contains("limit"));
    assertEquals(5, result.getNextOffset());
    assertTrue(result.getEndpoints().get(0).runsNow());
    assertEquals(380L, result.getEndpoints().get(0).getWorks().getP50Ms());
  }

  @Test
  void tokenRouteWithoutTokenRaisesMissingTokenAndSendsNothing() {
    LoootError error = assertThrows(LoootError.class, () -> anonymous().balance());
    assertEquals(401, error.getStatus());
    assertEquals("missing_token", error.getCode());
    assertEquals("GET /v1/balance needs a token: set LOOOT_TOKEN or pass token", error.getMessage());
    assertFalse(error.isRetryable());
    assertEquals(0, server.getRequestCount());
  }

  @Test
  void runJobPostsJobIdWaitInQueryAndMergesPreferIntoFallback() throws Exception {
    reply(201, "{\"runId\":\"run_1\",\"status\":\"completed\",\"outcome\":\"hit\",\"requestedJob\":{\"job\":\"people.email.verify\","
        + "\"pickedEndpointId\":\"icypeas-email-verify\",\"skipped\":[]},\"route\":{\"servedBy\":\"icypeas-email-verify\",\"chargedUsd\":0.0019,"
        + "\"capped\":false,\"attempts\":[{\"n\":1,\"endpointId\":\"icypeas-email-verify\",\"outcome\":\"hit\",\"chargedUsd\":0.0019,\"ms\":380}],\"skipped\":[]}}");
    Run run =
        client()
            .runJob(
                JobRunRequest.of("people.email.verify", map("email", "jane.doe@example.com"))
                    .prefer(Prefer.CHEAPEST)
                    .fallback(Fallback.options().maxAttempts(3))
                    .idempotencyKey("k1")
                    .waitSeconds(20));
    RecordedRequest request = taken();
    assertEquals("POST", request.getMethod());
    assertEquals("/v1/runs?wait=20", request.getPath());
    assertEquals("application/json", request.getHeader("Content-Type"));
    JsonNode body = bodyOf(request);
    assertEquals("job:people.email.verify", body.get("endpointId").asText());
    assertEquals("{\"maxAttempts\":3,\"prefer\":\"cheapest\"}", body.get("fallback").toString());
    assertEquals("k1", body.get("idempotencyKey").asText());
    assertFalse(body.has("wait"));
    assertFalse(body.has("prefer"));
    assertTrue(run.getOutcome().isHit());
    assertEquals("icypeas-email-verify", run.getRoute().getServedBy());
    assertEquals(380L, run.getRoute().getAttempts().get(0).getMs());
  }

  @Test
  void runKeepsExplicitFallbackObjectAndGeneratesSdkKey() throws Exception {
    reply(201, "{\"runId\":\"run_000028\",\"status\":\"queued\",\"estimatedCost\":0.0019,\"reservationId\":\"res_000025\"}");
    Run run =
        client()
            .run(RunRequest.of("icypeas-email-verify", map("email", "jane.doe@example.com"))
                .fallback(Fallback.options().maxAttempts(2).maxCostUsd(0.05)));
    JsonNode body = bodyOf(taken());
    assertEquals("{\"maxAttempts\":2,\"maxCostUsd\":0.05}", body.get("fallback").toString());
    assertTrue(body.get("idempotencyKey").asText().matches("sdk-[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}"));
    assertEquals("{\"email\":\"jane.doe@example.com\"}", body.get("input").toString());
    assertEquals(RunStatus.QUEUED, run.getStatus());
    assertFalse(run.isTerminal());
    assertEquals("res_000025", run.getReservationId());
  }

  @Test
  void insufficientBalanceBecomesLoootError() throws Exception {
    reply(402, "{\"error\":{\"code\":\"insufficient_balance\",\"message\":\"Balance too low\",\"requestId\":\"req_1\"},"
        + "\"topUp\":{\"checkoutUrl\":null,\"dashboardUrl\":\"https://looot.ai/usage?top_up=1\"}}");
    LoootError error =
        assertThrows(LoootError.class, () -> client().run(RunRequest.of("icypeas-email-verify", map("email", "a@b.co"))));
    assertEquals(402, error.getStatus());
    assertEquals("insufficient_balance", error.getCode());
    assertEquals("req_1", error.getRequestId());
    assertEquals("Balance too low", error.getMessage());
    assertFalse(error.isRetryable());
    assertTrue(error.getRetryHint().contains("new idempotency key"));
    assertEquals("https://looot.ai/usage?top_up=1", error.getTopUp().url());
    assertEquals("insufficient_balance", error.getBodyJson().path("error").path("code").asText());
    assertEquals(1, server.getRequestCount());
  }

  @Test
  void createdFailedRunComesBackAsRunNotError() throws Exception {
    reply(201, "{\"runId\":\"run_9\",\"status\":\"failed\",\"outcome\":\"rejected\",\"actualCost\":0,\"result\":{\"code\":\"unknown_job\"},"
        + "\"error\":{\"code\":\"validation_error\",\"message\":\"Unknown job\",\"whoseError\":\"customer\",\"retryable\":false,"
        + "\"retryHint\":\"Pick a job id from catalogOverview.\"}}");
    Run run = client().runJob(JobRunRequest.of("people.made.up", map()));
    assertEquals(RunStatus.FAILED, run.getStatus());
    assertTrue(run.isFailed());
    assertFalse(run.isSuccess());
    assertEquals("validation_error", run.getError().getCode());
    assertEquals("customer", run.getError().getWhoseError());
    assertFalse(run.getError().isRetryable());
    assertEquals("Pick a job id from catalogOverview.", run.getError().getRetryHint());
    assertEquals("unknown_job", run.getResult().path("code").asText());
    assertEquals(0.0, run.getActualCost());
  }

  @Test
  void pathSegmentsAreEncoded() throws Exception {
    ok("{\"runId\":\"a/b\",\"status\":\"completed\"}");
    client().getRun("a/b");
    assertEquals("/v1/runs/a%2Fb", taken().getPath());
  }
}
