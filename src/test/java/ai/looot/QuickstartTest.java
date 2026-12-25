package ai.looot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

import ai.looot.model.Balance;
import ai.looot.model.Run;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** The README quickstart, line for line, against the mock server. */
class QuickstartTest extends TestSupport {

  @Test
  void readmeQuickstartRuns() throws Exception {
    ok("{\"available\":4.2,\"topUpLink\":{\"dashboardUrl\":\"https://looot.ai/usage?top_up=1\"}}");
    reply(201, "{\"runId\":\"run_1\",\"status\":\"completed\",\"outcome\":\"hit\",\"result\":{\"email\":\"jane.doe@example.com\"}}");
    Looot looot = builder().env(Map.of("LOOOT_TOKEN", TOKEN)::get).build();

    Balance balance = looot.balance();
    if (balance.getAvailable() != null && balance.getAvailable() <= 0) {
      System.out.println("Add credit: " + balance.getTopUpLink().url());
      return;
    }
    Run run = looot.runJob(JobRunRequest.of("people.email.find",
        Map.of("firstName", "Jane", "lastName", "Doe", "domain", "example.com"))
        .fallback(true).waitSeconds(20));
    System.out.println(run.getStatus() + " " + run.getOutcome() + " " + run.getResult());

    assertEquals("/v1/balance", taken().getPath());
    var post = taken();
    assertEquals("/v1/runs?wait=20", post.getPath());
    var body = bodyOf(post);
    assertEquals("job:people.email.find", body.get("endpointId").asText());
    assertEquals("true", body.get("fallback").toString());
    assertEquals("jane.doe@example.com", run.getResult().path("email").asText());
  }

  @Test
  void balanceCheckSurvivesAMissingAvailable() {
    ok("{}");
    Balance balance = client().balance();
    assertNull(balance.getAvailable());
    assertFalse(balance.getAvailable() != null && balance.getAvailable() <= 0);
  }
}
