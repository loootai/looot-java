package ai.looot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ai.looot.model.Run;
import ai.looot.model.RunStatus;
import java.util.Map;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.Test;

/** Token source, base URL, headers and open response models. */
class ClientConfigTest extends TestSupport {

  @Test
  void defaultsMatchTheContract() {
    assertEquals("https://api.looot.ai", Looot.DEFAULT_BASE_URL);
    assertEquals("https://api.looot.ai", Looot.builder().env(n -> null).build().baseUrl());
    assertEquals(75, Looot.DEFAULT_TIMEOUT.toSeconds());
    assertEquals("0.1.0", Looot.VERSION);
  }

  @Test
  void tokenComesFromLoootTokenTrimmed() throws Exception {
    ok("{\"available\":1}");
    Map<String, String> env = Map.of("LOOOT_TOKEN", "  env-token  ");
    builder().env(env::get).build().balance();
    assertEquals("Bearer env-token", taken().getHeader("Authorization"));
  }

  @Test
  void loootApiKeyIsTheSecondEnvSource() throws Exception {
    ok("{\"available\":1}");
    Map<String, String> env = Map.of("LOOOT_TOKEN", " ", "LOOOT_API_KEY", "key-2");
    builder().env(env::get).build().balance();
    assertEquals("Bearer key-2", taken().getHeader("Authorization"));
  }

  @Test
  void explicitTokenWinsAndEmptyTokenMeansNone() throws Exception {
    Map<String, String> env = Map.of("LOOOT_TOKEN", "env-token");
    ok("{\"available\":1}");
    builder().env(env::get).token("explicit").build().balance();
    assertEquals("Bearer explicit", taken().getHeader("Authorization"));
    Looot empty = builder().env(env::get).token("").build();
    assertFalse(empty.hasToken());
    assertEquals("missing_token", assertThrows(LoootError.class, empty::balance).getCode());
  }

  @Test
  void trailingSlashesAreStripped() throws Exception {
    ok("{}");
    Looot looot = Looot.builder().baseUrl(baseUrl() + "//").env(n -> null).build();
    assertFalse(looot.baseUrl().endsWith("/"));
    looot.catalogOverview();
    assertEquals("/v1/catalog/overview", taken().getPath());
  }

  @Test
  void userAgentIsSentAndAgentOnlyWhenSet() throws Exception {
    ok("{}");
    ok("{}");
    client().catalogOverview();
    builder().agent("Claude Code").build().catalogOverview();
    RecordedRequest plain = taken();
    RecordedRequest named = taken();
    assertTrue(plain.getHeader("User-Agent").matches("looot-java/0\\.1\\.0 java/\\d+"));
    assertNull(plain.getHeader("X-Looot-Agent"));
    assertEquals("Claude Code", named.getHeader("X-Looot-Agent"));
  }

  @Test
  void agentLongerThan64IsRefused() {
    assertThrows(IllegalArgumentException.class, () -> builder().agent("a".repeat(65)).build());
  }

  @Test
  void unknownFieldsAndStatusesAreKept() throws Exception {
    ok("{\"runId\":\"run_1\",\"status\":\"brand_new_status\",\"outcome\":\"surprising\",\"newField\":{\"x\":1}}");
    Run run = client().getRun("run_1");
    assertEquals("brand_new_status", run.getStatus().value());
    assertFalse(run.isTerminal());
    assertEquals("surprising", run.getOutcome().value());
    assertEquals(1, run.get("newField").path("x").asInt());
    assertEquals(1, run.extra().get("newField").path("x").asInt());
    assertEquals("run_1", run.json().path("runId").asText());
    assertEquals(RunStatus.of("completed"), RunStatus.COMPLETED);
    assertTrue(RunStatus.RECONCILIATION_PENDING.isTerminal());
  }

  @Test
  void jobIdInInspectPathStaysOneSegment() throws Exception {
    ok("{}");
    client().inspect("odd id/with:chars");
    assertEquals("/v1/operations/odd%20id%2Fwith%3Achars", taken().getPath());
  }
}
