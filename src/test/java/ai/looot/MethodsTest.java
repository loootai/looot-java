package ai.looot;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ai.looot.model.Balance;
import ai.looot.model.CapabilityRequestReceipt;
import ai.looot.model.CatalogEndpointsPage;
import ai.looot.model.DiscoverResult;
import ai.looot.model.LedgerPage;
import ai.looot.model.Operation;
import ai.looot.model.Prefer;
import ai.looot.model.PublicCatalogComparison;
import ai.looot.model.PublicCatalogItem;
import ai.looot.model.PublicCatalogPage;
import ai.looot.model.Run;
import ai.looot.model.RunAttempts;
import ai.looot.model.RunList;
import ai.looot.model.RunStatus;
import ai.looot.model.RunSummary;
import ai.looot.model.TopUpList;
import ai.looot.model.Whoami;
import com.fasterxml.jackson.databind.JsonNode;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.Test;

/** One test per client method: route, method, auth, query or body, and the decoded model. */
class MethodsTest extends TestSupport {

  @Test
  void catalogOverviewDefaultHasTotals() throws Exception {
    ok("{\"revision\":\"1\",\"depth\":\"summary\",\"totals\":{\"categories\":9,\"jobs\":120,\"runnableEndpoints\":800},\"categories\":[{\"id\":\"enrichment\"}]}");
    var overview = anonymous().catalogOverview();
    assertEquals("/v1/catalog/overview", taken().getPath());
    assertEquals(120, overview.getTotals().getJobs());
    assertEquals("enrichment", overview.getCategories().get(0).path("id").asText());
  }

  @Test
  void publicCatalogSendsNoTokenAndTypesPrice() throws Exception {
    ok("{\"items\":[{\"catalogItemId\":\"anysite-api-emails-verify\",\"revision\":7,\"capabilities\":[\"people_email_verify\"],\"parameters\":[],"
        + "\"price\":{\"state\":\"known\",\"amountMicros\":143880,\"currency\":\"USD\",\"unit\":\"call\"},\"provenanceTier\":\"unverified\"}],"
        + "\"nextCursor\":\"eyJ2\"}");
    PublicCatalogPage page = client().publicCatalog(new PublicCatalogParams().capability("people_email_verify").limit(1));
    RecordedRequest request = taken();
    assertEquals("/v1/public-catalog?capability=people_email_verify&limit=1", request.getPath());
    assertNull(request.getHeader("Authorization"));
    PublicCatalogItem item = page.getItems().get(0);
    assertTrue(item.getPrice().isKnown());
    assertEquals(143880L, item.getPrice().getAmountMicros());
    assertEquals("7", item.getRevision());
    assertEquals("eyJ2", page.getNextCursor());
  }

  @Test
  void publicCatalogItemEncodesIdAndSendsNoToken() throws Exception {
    ok("{\"catalogItemId\":\"icypeas-email-verify\",\"providerId\":\"icypeas\",\"price\":{\"state\":\"unknown\",\"reason\":\"no_price\"}}");
    PublicCatalogItem item = client().publicCatalogItem("icypeas-email-verify");
    RecordedRequest request = taken();
    assertEquals("/v1/public-catalog/icypeas-email-verify", request.getPath());
    assertNull(request.getHeader("Authorization"));
    assertFalse(item.getPrice().isKnown());
    assertEquals("no_price", item.getPrice().getReason());
  }

  @Test
  void iterPublicCatalogFollowsCursorUntilNull() throws Exception {
    ok("{\"items\":[{\"catalogItemId\":\"a\"},{\"catalogItemId\":\"b\"}],\"nextCursor\":\"c2\"}");
    ok("{\"items\":[{\"catalogItemId\":\"c\"}],\"nextCursor\":null}");
    List<String> ids = new ArrayList<>();
    for (PublicCatalogItem item : anonymous().iterPublicCatalog(new PublicCatalogParams().q("email"))) {
      ids.add(item.getCatalogItemId());
    }
    assertEquals(List.of("a", "b", "c"), ids);
    assertEquals("/v1/public-catalog?q=email", taken().getPath());
    assertEquals("/v1/public-catalog?q=email&cursor=c2", taken().getPath());
  }

  @Test
  void comparePublicCatalogPostsIdsWithoutToken() throws Exception {
    ok("{\"items\":[{\"catalogItemId\":\"pc_a\"},{\"catalogItemId\":\"pc_b\"}],\"priceComparison\":{\"state\":\"comparable\"}}");
    PublicCatalogComparison result = client().comparePublicCatalog(List.of("pc_a", "pc_b"));
    RecordedRequest request = taken();
    assertEquals("POST", request.getMethod());
    assertEquals("/v1/public-catalog/compare", request.getPath());
    assertNull(request.getHeader("Authorization"));
    assertEquals("{\"catalogItemIds\":[\"pc_a\",\"pc_b\"]}", bodyOf(request).toString());
    assertEquals("comparable", result.getPriceComparison().path("state").asText());
  }

  @Test
  void searchWithPlainQuery() throws Exception {
    ok("{\"query\":\"find a work email\",\"total\":0,\"endpoints\":[],\"nextOffset\":null,\"warnings\":[{\"code\":\"no_supply_for_job\"}]}");
    var result = client().search("find a work email");
    assertEquals("/v1/catalog/search?q=find+a+work+email", taken().getPath());
    assertNull(result.getNextOffset());
    assertEquals("no_supply_for_job", result.getWarnings().get(0).path("code").asText());
  }

  @Test
  void discoverSendsQueryAndDecodesCandidates() throws Exception {
    ok("{\"candidates\":[{\"endpointId\":\"parity-tomba-companies-enrich\",\"provider\":\"tomba\",\"access\":\"runs_now\"}],\"meta\":{\"mode\":\"auto\"}}");
    DiscoverResult result = client().discover(new DiscoverParams().query("enrich a company from its domain").mode("auto").prefer(Prefer.RELIABLE));
    RecordedRequest request = taken();
    assertEquals("/v1/discover?query=enrich+a+company+from+its+domain&mode=auto&prefer=reliable", request.getPath());
    assertEquals("Bearer " + TOKEN, request.getHeader("Authorization"));
    assertEquals("tomba", result.getCandidates().get(0).getProvider());
    assertEquals("auto", result.getMeta().path("mode").asText());
  }

  @Test
  void catalogEndpointsSendsFacetsAndCursor() throws Exception {
    ok("{\"endpoints\":[{\"endpointId\":\"parity-tomba-companies-enrich\",\"access\":\"runs_now\"}],\"nextCursor\":null,\"facets\":{\"provider\":{\"tomba\":1}}}");
    CatalogEndpointsPage page = client().catalogEndpoints(new CatalogEndpointsParams().capability("company.enrich").limit(20).facets(true));
    assertEquals("/v1/catalog/endpoints?capability=company.enrich&limit=20&facets=true", taken().getPath());
    assertEquals("parity-tomba-companies-enrich", page.getEndpoints().get(0).getEndpointId());
    assertEquals(1, page.getFacets().path("provider").path("tomba").asInt());
    assertNull(page.getNextCursor());
  }

  @Test
  void inspectReadsEndpointAndSchema() throws Exception {
    ok("{\"endpoint\":{\"id\":\"parity-tomba-companies-enrich\",\"price\":{\"estimateFormula\":\"$0.0089 / call\"},\"effectClassification\":\"read\"},"
        + "\"inputSchema\":{\"type\":\"object\",\"properties\":{\"domain\":{\"type\":\"string\"}}},\"usageHints\":{}}");
    Operation op = client().inspect("parity-tomba-companies-enrich");
    assertEquals("/v1/operations/parity-tomba-companies-enrich", taken().getPath());
    assertEquals("$0.0089 / call", op.getEndpoint().getPrice().getEstimateFormula());
    assertFalse(op.getEndpoint().isEffectful());
    assertEquals("string", op.getInputSchema().path("properties").path("domain").path("type").asText());
  }

  @Test
  void runWithFallbackTrueAndDefaultWaitAndOutput() throws Exception {
    reply(201, "{\"runId\":\"run_2\",\"status\":\"completed\",\"replayed\":true,\"pricing\":{\"finalChargeMicros\":1900},\"actualCost\":0.0019}");
    Run run =
        client()
            .run(RunRequest.of("icypeas-email-verify", map("email", "jane.doe@example.com"))
                .fallback(true)
                .idempotencyKey("verify-jane-doe-1")
                .output(map("format", "json"))
                .waitDefault());
    RecordedRequest request = taken();
    assertEquals("/v1/runs?wait=true", request.getPath());
    JsonNode body = bodyOf(request);
    assertTrue(body.get("fallback").isBoolean());
    assertTrue(body.get("fallback").asBoolean());
    assertEquals("verify-jane-doe-1", body.get("idempotencyKey").asText());
    assertEquals("json", body.get("output").path("format").asText());
    assertTrue(run.isReplayed());
    assertTrue(run.isSuccess());
    assertEquals(1900L, run.getPricing().getFinalChargeMicros());
  }

  @Test
  void runWithoutWaitSendsNoQuery() throws Exception {
    reply(201, "{\"runId\":\"run_3\",\"status\":\"running\"}");
    client().run(RunRequest.of("linkup-search", map("q", "x")));
    RecordedRequest request = taken();
    assertEquals("/v1/runs", request.getPath());
    assertFalse(bodyOf(request).has("fallback"));
  }

  @Test
  void runRejectsWaitOutsideRange() {
    assertThrows(IllegalArgumentException.class, () -> RunRequest.of("x", map()).waitSeconds(61));
    assertThrows(IllegalArgumentException.class, () -> JobRunRequest.of("x", map()).waitSeconds(-1));
  }

  @Test
  void runJobWithoutPreferOrFallbackSendsNoFallback() throws Exception {
    reply(201, "{\"runId\":\"run_4\",\"status\":\"queued\"}");
    client().runJob(JobRunRequest.of("people.email.find", map("firstName", "Jane", "lastName", "Doe", "domain", "example.com")));
    JsonNode body = bodyOf(taken());
    assertEquals("job:people.email.find", body.get("endpointId").asText());
    assertFalse(body.has("fallback"));
    assertTrue(body.get("idempotencyKey").asText().startsWith("sdk-"));
  }

  @Test
  void runJobPreferWithFallbackTrueSendsPreferObject() throws Exception {
    reply(201, "{\"runId\":\"run_5\",\"status\":\"queued\"}");
    reply(201, "{\"runId\":\"run_6\",\"status\":\"queued\"}");
    client().runJob(JobRunRequest.of("people.email.verify", map("email", "a@b.co")).fallback(true).prefer(Prefer.FASTEST));
    client().runJob(JobRunRequest.of("people.email.verify", map("email", "a@b.co")).prefer(Prefer.BALANCED).output(map("k", 1)));
    assertEquals("{\"prefer\":\"fastest\"}", bodyOf(taken()).get("fallback").toString());
    JsonNode second = bodyOf(taken());
    assertEquals("{\"prefer\":\"balanced\"}", second.get("fallback").toString());
    assertEquals(1, second.get("output").path("k").asInt());
  }

  @Test
  void fallbackOptionsSerializeEveryField() {
    JsonNode node =
        Fallback.options().enabled(true).maxAttempts(4).maxCostUsd(0.5).prefer(Prefer.CHEAPEST).exclude("hunter", "tomba").stopAtFirstMiss(true).toJson();
    assertEquals(
        "{\"enabled\":true,\"maxAttempts\":4,\"maxCostUsd\":0.5,\"prefer\":\"cheapest\",\"exclude\":[\"hunter\",\"tomba\"],\"stopAtFirstMiss\":true}",
        node.toString());
    assertEquals("{\"enabled\":false}", Fallback.off().toJson().toString());
    assertEquals("true", Fallback.on().toJson().toString());
    assertEquals("{\"maxAttempts\":2}", Fallback.on().maxAttempts(2).toJson().toString());
  }

  @Test
  void getRunWithTrimmingParams() throws Exception {
    ok("{\"runId\":\"run_000028\",\"status\":\"failed\",\"outcome\":\"error\",\"actualCost\":0,\"trimmed\":{\"fields\":[\"emails\"]},"
        + "\"error\":{\"code\":\"provider_error\",\"providerStatus\":502,\"message\":\"The provider returned an error response.\","
        + "\"requestId\":\"req_x\",\"whoseError\":\"provider\",\"retryable\":true,\"retryHint\":\"Retry the run.\"}}");
    Run run = client().getRun("run_000028", new GetRunParams().fields("emails,domain").maxItems(10));
    assertEquals("/v1/runs/run_000028?fields=emails%2Cdomain&max_items=10", taken().getPath());
    assertEquals(502, run.getError().getProviderStatus());
    assertTrue(run.getError().isRetryable());
    assertTrue(run.isTerminal());
    assertEquals("emails", run.getTrimmed().path("fields").get(0).asText());
  }

  @Test
  void listRunsSendsFiltersAndDecodesSummaries() throws Exception {
    ok("{\"nextCursor\":\"run_91f\",\"runs\":[{\"runId\":\"run_06d\",\"endpointId\":\"linkup-search\",\"providerId\":\"linkup\","
        + "\"status\":\"completed\",\"actualCost\":0.005,\"error\":null,\"resultBytes\":2048}]}");
    RunList list = client().listRuns(new ListRunsParams().status("completed").limit(5).includeResult(false));
    assertEquals("/v1/runs?status=completed&limit=5&includeResult=false", taken().getPath());
    RunSummary row = list.getRuns().get(0);
    assertEquals(RunStatus.COMPLETED, row.getStatus());
    assertEquals(2048L, row.getResultBytes());
    assertNull(row.getError());
    assertEquals("run_91f", list.getNextCursor());
  }

  @Test
  void listRunsDefaultSendsNoQuery() throws Exception {
    ok("{\"runs\":[],\"nextCursor\":null}");
    client().listRuns();
    assertEquals("/v1/runs", taken().getPath());
  }

  @Test
  void iterRunsFollowsCursor() throws Exception {
    ok("{\"runs\":[{\"runId\":\"r1\"}],\"nextCursor\":\"r1\"}");
    ok("{\"runs\":[],\"nextCursor\":\"r2\"}");
    ok("{\"runs\":[{\"runId\":\"r3\"}],\"nextCursor\":null}");
    List<String> ids = new ArrayList<>();
    client().iterRuns(new ListRunsParams().limit(1)).forEach(run -> ids.add(run.getRunId()));
    assertEquals(List.of("r1", "r3"), ids);
    assertEquals("/v1/runs?limit=1", taken().getPath());
    assertEquals("/v1/runs?limit=1&cursor=r1", taken().getPath());
    assertEquals("/v1/runs?limit=1&cursor=r2", taken().getPath());
  }

  @Test
  void cancelRunPostsWithNoBody() throws Exception {
    ok("{\"runId\":\"run_000028\",\"status\":\"stopped\"}");
    Run run = client().cancelRun("run_000028");
    RecordedRequest request = taken();
    assertEquals("POST", request.getMethod());
    assertEquals("/v1/runs/run_000028/cancel", request.getPath());
    assertEquals(0, request.getBodySize());
    assertNull(request.getHeader("Content-Type"));
    assertEquals(RunStatus.STOPPED, run.getStatus());
  }

  @Test
  void runAttemptsListsAttempts() throws Exception {
    ok("{\"attempts\":[{\"providerId\":\"hunter\",\"status\":\"succeeded\",\"costMicros\":12250,\"latencyMs\":410}]}");
    RunAttempts attempts = client().runAttempts("run_000028");
    assertEquals("/v1/runs/run_000028/attempts", taken().getPath());
    assertEquals(12250L, attempts.getAttempts().get(0).getCostMicros());
    assertEquals(410, attempts.getAttempts().get(0).extra().get("latencyMs").asInt());
  }

  @Test
  void waitForRunPollsUntilTerminal() throws Exception {
    ok("{\"runId\":\"run_7\",\"status\":\"queued\"}");
    ok("{\"runId\":\"run_7\",\"status\":\"running\"}");
    ok("{\"runId\":\"run_7\",\"status\":\"completed\",\"outcome\":\"miss\"}");
    Run run = client().waitForRun("run_7", Duration.ofMinutes(1));
    assertEquals(RunStatus.COMPLETED, run.getStatus());
    assertFalse(run.getOutcome().isHit());
    assertEquals(3, server.getRequestCount());
    assertEquals(List.of(Duration.ofSeconds(1), Duration.ofMillis(1500)), sleeps);
  }

  @Test
  void balanceDecodesTopUpLink() throws Exception {
    ok("{\"workspaceId\":\"ws_1\",\"currency\":\"USD\",\"available\":94.628918,\"reserved\":0,\"topUpLink\":{\"minimumUsd\":5,"
        + "\"suggestedUsd\":5,\"checkoutUrl\":null,\"dashboardUrl\":\"https://looot.ai/usage?top_up=1\",\"reason\":\"balance_sufficient\"}}");
    Balance balance = client().balance();
    assertEquals("/v1/balance", taken().getPath());
    assertEquals(94.628918, balance.getAvailable());
    assertEquals(5.0, balance.getTopUpLink().getMinimumUsd());
    assertEquals("https://looot.ai/usage?top_up=1", balance.getTopUpLink().url());
  }

  @Test
  void listTopUpsLedgerAndWhoami() throws Exception {
    ok("{\"topUps\":[{\"amountMicros\":20000000,\"status\":\"succeeded\"}]}");
    ok("{\"entries\":[{\"entryId\":\"le_1\",\"kind\":\"charge\"}],\"nextCursor\":\"le_1\"}");
    ok("{\"workspaceId\":\"ws_1\",\"membershipId\":\"m_1\",\"role\":\"owner\"}");
    TopUpList topUps = client().listTopUps();
    LedgerPage ledger = client().ledger(new LedgerParams().limit(10));
    Whoami me = client().whoami();
    assertEquals("/v1/top-ups", taken().getPath());
    assertEquals("/v1/ledger?limit=10", taken().getPath());
    assertEquals("/v1/whoami", taken().getPath());
    assertEquals(20000000L, topUps.getTopUps().get(0).getAmountMicros());
    assertEquals("charge", ledger.getEntries().get(0).extra().get("kind").asText());
    assertEquals("owner", me.getRole());
  }

  @Test
  void capabilityRequestPostsBodyWithGeneratedIds() throws Exception {
    reply(201, "{\"requestId\":\"req-x\",\"status\":\"open\"}");
    CapabilityRequestReceipt receipt =
        client().capabilityRequest(CapabilityRequest.of("Instagram follower count", "Followers for a public handle").desiredInputs("handle"));
    RecordedRequest request = taken();
    assertEquals("/v1/capability-requests", request.getPath());
    JsonNode body = bodyOf(request);
    assertTrue(body.get("requestId").asText().matches("req-[0-9a-f-]{36}"));
    assertEquals("Instagram follower count", body.get("title").asText());
    assertEquals("[\"handle\"]", body.get("desiredInputs").toString());
    assertFalse(body.has("desiredOutputs"));
    assertTrue(body.get("idempotencyKey").asText().startsWith("sdk-"));
    assertEquals("open", receipt.getStatus());
  }

  @Test
  void downloadMediaReturnsBytesWithToken() throws Exception {
    byte[] png = {(byte) 0x89, 'P', 'N', 'G'};
    server.enqueue(new MockResponse().setHeader("content-type", "image/png").setBody(new okio.Buffer().write(png)));
    MediaDownload file = client().downloadMedia("/v1/runs/run_1/media/0");
    RecordedRequest request = taken();
    assertEquals("/v1/runs/run_1/media/0", request.getPath());
    assertEquals("Bearer " + TOKEN, request.getHeader("Authorization"));
    assertArrayEquals(png, file.getBytes());
    assertEquals("image/png", file.getContentType());
  }

  @Test
  void downloadMediaAcceptsFullUrlOnBaseAndRefusesOtherHosts() throws Exception {
    server.enqueue(new MockResponse().setBody("hello"));
    Looot looot = client();
    MediaDownload file = looot.downloadMedia(looot.baseUrl() + "/v1/media/abc");
    assertEquals("/v1/media/abc", taken().getPath());
    assertEquals("hello", new String(file.getBytes(), StandardCharsets.UTF_8));
    assertThrows(IllegalArgumentException.class, () -> looot.downloadMedia("https://evil.example/v1/media/abc"));
    assertThrows(IllegalArgumentException.class, () -> looot.downloadMedia("//evil.example/x"));
    assertEquals(1, server.getRequestCount());
  }
}
