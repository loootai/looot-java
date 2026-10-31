package ai.looot;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

/** Shared mock server setup. No test reaches the real API. */
abstract class TestSupport {
  static final String TOKEN = "test-token-not-real";
  static final ObjectMapper JSON = new ObjectMapper();

  MockWebServer server;
  final List<Duration> sleeps = new ArrayList<>();

  @BeforeEach
  void startServer() throws Exception {
    server = new MockWebServer();
    server.start();
  }

  @AfterEach
  void stopServer() throws Exception {
    server.shutdown();
  }

  String baseUrl() {
    return server.url("/").toString();
  }

  Looot.Builder builder() {
    return Looot.builder().baseUrl(baseUrl()).env(name -> null).sleeper(sleeps::add);
  }

  Looot client() {
    return builder().token(TOKEN).build();
  }

  Looot anonymous() {
    return builder().build();
  }

  void reply(int status, String body) {
    server.enqueue(new MockResponse().setResponseCode(status).setHeader("content-type", "application/json").setBody(body));
  }

  void ok(String body) {
    reply(200, body);
  }

  RecordedRequest taken() throws InterruptedException {
    return server.takeRequest();
  }

  static JsonNode bodyOf(RecordedRequest request) throws Exception {
    return JSON.readTree(request.getBody().readUtf8());
  }

  static Map<String, Object> map(Object... pairs) {
    Map<String, Object> out = new java.util.LinkedHashMap<>();
    for (int i = 0; i < pairs.length; i += 2) {
      out.put((String) pairs[i], pairs[i + 1]);
    }
    return out;
  }
}
