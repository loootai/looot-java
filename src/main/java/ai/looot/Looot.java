package ai.looot;

import ai.looot.model.Balance;
import ai.looot.model.CapabilityRequestReceipt;
import ai.looot.model.CatalogEndpointsPage;
import ai.looot.model.CatalogOverview;
import ai.looot.model.DiscoverResult;
import ai.looot.model.LedgerPage;
import ai.looot.model.LoootObject;
import ai.looot.model.Operation;
import ai.looot.model.PublicCatalogComparison;
import ai.looot.model.PublicCatalogItem;
import ai.looot.model.PublicCatalogPage;
import ai.looot.model.Run;
import ai.looot.model.RunAttempts;
import ai.looot.model.RunList;
import ai.looot.model.RunSummary;
import ai.looot.model.SearchResult;
import ai.looot.model.TopUp;
import ai.looot.model.TopUpList;
import ai.looot.model.Whoami;
import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.StringJoiner;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.UnaryOperator;

/**
 * Client for the looot API. One instance is safe to share across threads.
 *
 * <pre>{@code
 * Looot looot = Looot.builder().build(); // token from LOOOT_TOKEN
 * Balance balance = looot.balance();
 * Run run = looot.runJob(JobRunRequest.of("people.email.find", input).fallback(true).waitSeconds(20));
 * }</pre>
 *
 * <p>Methods return typed models. A failed run comes back as a {@link Run} with {@code status:
 * "failed"}; only non-2xx answers, a missing token and transport failures throw {@link
 * LoootError}.
 */
public final class Looot {
  /** The production API. */
  public static final String DEFAULT_BASE_URL = "https://api.looot.ai";

  /** This SDK's version. */
  public static final String VERSION = "0.1.0";

  /** Default per-request timeout, enough for a 60 s {@code wait}. */
  public static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(75);

  /**
   * Default number of automatic retries on 429, retryable 503 and transport failures. A 500 {@code
   * internal_error} is retried once at most.
   */
  public static final int DEFAULT_MAX_RETRIES = 2;

  static final double MAX_RETRY_WAIT_SECONDS = 30;

  private static final ObjectMapper MAPPER =
      JsonMapper.builder()
          .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
          .visibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.NONE)
          .visibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY)
          .build();

  private static final ObjectMapper INPUT_MAPPER = JsonMapper.builder().build();

  /** Waits between retries and polls. Replaced in tests. */
  interface Sleeper {
    void sleep(Duration duration) throws InterruptedException;
  }

  private final String token;
  private final String baseUrl;
  private final Duration timeout;
  private final String agent;
  private final int maxRetries;
  private final HttpClient http;
  private final String userAgent;
  private final Sleeper sleeper;

  private Looot(Builder builder) {
    UnaryOperator<String> env = builder.env != null ? builder.env : System::getenv;
    this.token = resolveToken(builder.token, builder.tokenSet, env);
    String base = builder.baseUrl != null ? builder.baseUrl : DEFAULT_BASE_URL;
    this.baseUrl = base.replaceAll("/+$", "");
    this.timeout = builder.timeout != null ? builder.timeout : DEFAULT_TIMEOUT;
    if (builder.agent != null && builder.agent.length() > 64) {
      throw new IllegalArgumentException("agent must be at most 64 characters");
    }
    this.agent = builder.agent != null && !builder.agent.isBlank() ? builder.agent : null;
    this.maxRetries = builder.maxRetries != null ? builder.maxRetries : DEFAULT_MAX_RETRIES;
    if (maxRetries < 0 || maxRetries > 2) {
      throw new IllegalArgumentException("maxRetries must be 0 to 2");
    }
    this.http =
        builder.httpClient != null
            ? builder.httpClient
            : HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    this.userAgent = "looot-java/" + VERSION + " java/" + Runtime.version().feature();
    this.sleeper = builder.sleeper != null ? builder.sleeper : d -> Thread.sleep(d.toMillis());
  }

  // Constructor value first (an explicit "" means no token), then LOOOT_TOKEN, then LOOOT_API_KEY.
  private static String resolveToken(String explicit, boolean set, UnaryOperator<String> env) {
    if (set) {
      return explicit == null || explicit.trim().isEmpty() ? null : explicit.trim();
    }
    for (String name : new String[] {"LOOOT_TOKEN", "LOOOT_API_KEY"}) {
      String value = env.apply(name);
      if (value != null && !value.trim().isEmpty()) {
        return value.trim();
      }
    }
    return null;
  }

  /** A client with every default: token from {@code LOOOT_TOKEN}, production base URL. */
  public static Looot create() {
    return builder().build();
  }

  /** Starts a client builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** The base URL requests go to, with no trailing slash. */
  public String baseUrl() {
    return baseUrl;
  }

  /** True when the client has a token. The token itself is never exposed. */
  public boolean hasToken() {
    return token != null;
  }

  @Override
  public String toString() {
    return "Looot{baseUrl=" + baseUrl + ", token=" + (token != null ? "set" : "unset") + "}";
  }

  // ---- free routes, no token ----

  /** {@code GET /v1/catalog/overview}. Free, no token. Categories and totals. */
  public CatalogOverview catalogOverview() {
    return catalogOverview(new CatalogOverviewParams());
  }

  /** {@code GET /v1/catalog/overview}. Free, no token. Pass {@code topic} to list matching jobs. */
  public CatalogOverview catalogOverview(CatalogOverviewParams params) {
    return send(Call.get("/v1/catalog/overview").query(params.toQuery()).noAuth(), CatalogOverview.class);
  }

  /** {@code GET /v1/public-catalog}. Free, no token. Published items with parameters and price. */
  public PublicCatalogPage publicCatalog() {
    return publicCatalog(new PublicCatalogParams());
  }

  /** {@code GET /v1/public-catalog}. Free, no token. */
  public PublicCatalogPage publicCatalog(PublicCatalogParams params) {
    return send(Call.get("/v1/public-catalog").query(params.toQuery()).noAuth(), PublicCatalogPage.class);
  }

  /** Every public catalog item matching {@code params}, following {@code nextCursor}. */
  public Iterable<PublicCatalogItem> iterPublicCatalog(PublicCatalogParams params) {
    Map<String, String> base = params.toQuery();
    return () ->
        new CursorIterator<>(
            cursor -> {
              Map<String, String> query = new LinkedHashMap<>(base);
              putOrRemove(query, "cursor", cursor);
              PublicCatalogPage page =
                  send(Call.get("/v1/public-catalog").query(query).noAuth(), PublicCatalogPage.class);
              return new Page<>(page.getItems(), page.getNextCursor());
            },
            base.get("cursor"));
  }

  /** {@code GET /v1/public-catalog/{catalogItemId}}. Free, no token. 404 {@code not_found} when hidden or missing. */
  public PublicCatalogItem publicCatalogItem(String catalogItemId) {
    return send(Call.get("/v1/public-catalog/" + segment(catalogItemId)).noAuth(), PublicCatalogItem.class);
  }

  /** {@code POST /v1/public-catalog/compare}. Free, no token. Compares 2 to 20 items. */
  public PublicCatalogComparison comparePublicCatalog(List<String> catalogItemIds) {
    ObjectNode body = JsonNodeFactory.instance.objectNode();
    ArrayNode ids = body.putArray("catalogItemIds");
    catalogItemIds.forEach(ids::add);
    return send(Call.post("/v1/public-catalog/compare", body).noAuth(), PublicCatalogComparison.class);
  }

  // ---- catalog, token ----

  /** {@code GET /v1/catalog/search} with plain-words {@code q}. Free, needs {@code catalog.read}. */
  public SearchResult search(String q) {
    return search(new SearchParams().q(q));
  }

  /** {@code GET /v1/catalog/search}. Free, needs {@code catalog.read}. Paged by {@code offset}. */
  public SearchResult search(SearchParams params) {
    return send(Call.get("/v1/catalog/search").query(params.toQuery()), SearchResult.class);
  }

  /** {@code GET /v1/discover}. Free, needs {@code catalog.read}. Up to 5 candidates. */
  public DiscoverResult discover(DiscoverParams params) {
    return send(Call.get("/v1/discover").query(params.toQuery()), DiscoverResult.class);
  }

  /** {@code GET /v1/catalog/endpoints}. Free, needs {@code catalog.read}. Cursor paged. */
  public CatalogEndpointsPage catalogEndpoints(CatalogEndpointsParams params) {
    return send(Call.get("/v1/catalog/endpoints").query(params.toQuery()), CatalogEndpointsPage.class);
  }

  /** {@code GET /v1/operations/{endpointId}}. Free, token. Inputs, price range, most it can cost. */
  public Operation inspect(String endpointId) {
    return send(Call.get("/v1/operations/" + segment(endpointId)), Operation.class);
  }

  // ---- runs ----

  /**
   * {@code POST /v1/runs}. Paid, needs {@code runs.execute}. Returns the run even when it failed:
   * read {@code status}, {@code outcome} and {@code error}.
   */
  public Run run(RunRequest request) {
    ObjectNode body = JsonNodeFactory.instance.objectNode();
    body.put("endpointId", request.getEndpointId());
    body.set("input", INPUT_MAPPER.valueToTree(request.getInput()));
    String key = request.getIdempotencyKey();
    body.put("idempotencyKey", key != null && !key.isEmpty() ? key : newIdempotencyKey());
    if (request.getFallback() != null) {
      body.set("fallback", request.getFallback().toJson());
    }
    if (request.getOutput() != null) {
      body.set("output", INPUT_MAPPER.valueToTree(request.getOutput()));
    }
    Map<String, String> query = new LinkedHashMap<>();
    putOrRemove(query, "wait", request.getWaitValue());
    return send(Call.post("/v1/runs", body).query(query), Run.class);
  }

  /**
   * {@code POST /v1/runs} on {@code job:<id>}. Paid, needs {@code runs.execute}. A job refusal
   * comes back as a failed run that charged $0.
   */
  public Run runJob(JobRunRequest request) {
    return run(request.toRunRequest());
  }

  /** {@code GET /v1/runs/{runId}}. Free, needs {@code runs.read}. */
  public Run getRun(String runId) {
    return getRun(runId, new GetRunParams());
  }

  /** {@code GET /v1/runs/{runId}} with {@code fields} or {@code max_items} trimming. */
  public Run getRun(String runId, GetRunParams params) {
    return send(Call.get("/v1/runs/" + segment(runId)).query(params.toQuery()), Run.class);
  }

  /** {@code GET /v1/runs}. Free, needs {@code runs.read}. Newest first. */
  public RunList listRuns() {
    return listRuns(new ListRunsParams());
  }

  /** {@code GET /v1/runs}. Free, needs {@code runs.read}. */
  public RunList listRuns(ListRunsParams params) {
    return send(Call.get("/v1/runs").query(params.toQuery()), RunList.class);
  }

  /** Every run matching {@code params}, newest first, following {@code nextCursor}. */
  public Iterable<RunSummary> iterRuns(ListRunsParams params) {
    Map<String, String> base = params.toQuery();
    return () ->
        new CursorIterator<>(
            cursor -> {
              Map<String, String> query = new LinkedHashMap<>(base);
              putOrRemove(query, "cursor", cursor);
              RunList page = send(Call.get("/v1/runs").query(query), RunList.class);
              return new Page<>(page.getRuns(), page.getNextCursor());
            },
            base.get("cursor"));
  }

  /** {@code POST /v1/runs/{runId}/cancel}. Free, needs {@code runs.execute}. A settled run comes back unchanged. */
  public Run cancelRun(String runId) {
    return send(Call.post("/v1/runs/" + segment(runId) + "/cancel", null), Run.class);
  }

  /** {@code GET /v1/runs/{runId}/attempts}. Free, needs {@code runs.read}. */
  public RunAttempts runAttempts(String runId) {
    return send(Call.get("/v1/runs/" + segment(runId) + "/attempts"), RunAttempts.class);
  }

  /**
   * Polls {@link #getRun(String)} until the run reaches a terminal status or {@code timeout}
   * passes, waiting 1 s first and backing off to 5 s. Returns the last run read, which is not
   * terminal when the time ran out.
   */
  public Run waitForRun(String runId, Duration timeout) {
    long deadline = System.nanoTime() + timeout.toNanos();
    Duration interval = Duration.ofSeconds(1);
    Run run = getRun(runId);
    while (!run.isTerminal()) {
      long left = deadline - System.nanoTime();
      if (left <= 0) {
        return run;
      }
      sleep(Duration.ofNanos(Math.min(interval.toNanos(), left)));
      interval = Duration.ofMillis(Math.min(5000, interval.toMillis() * 3 / 2));
      run = getRun(runId);
    }
    return run;
  }

  /**
   * Downloads a file a run produced, from its {@code result.media.downloadPath}. Needs a token.
   * Only paths on this client's base URL are fetched, so the token never goes to another host.
   */
  public MediaDownload downloadMedia(String downloadPath) {
    String path = downloadPath;
    if (path.startsWith(baseUrl + "/")) {
      path = path.substring(baseUrl.length());
    }
    if (!path.startsWith("/") || path.startsWith("//")) {
      throw new IllegalArgumentException("downloadPath must be a path on " + baseUrl);
    }
    Call call = Call.get(path);
    call.binary = true;
    return send(call, MediaDownload.class);
  }

  // ---- money and workspace ----

  /** {@code GET /v1/balance}. Free, needs {@code usage.read}. Never opens a payment session. */
  public Balance balance() {
    return send(Call.get("/v1/balance"), Balance.class);
  }

  /** {@code GET /v1/top-ups}. Free, needs {@code usage.read}. Past top-ups. */
  public TopUpList listTopUps() {
    return send(Call.get("/v1/top-ups"), TopUpList.class);
  }

  /** {@code GET /v1/ledger}. Free, needs {@code usage.read}. Newest first, cursor paged. */
  public LedgerPage ledger() {
    return ledger(new LedgerParams());
  }

  /** {@code GET /v1/ledger}. Free, needs {@code usage.read}. */
  public LedgerPage ledger(LedgerParams params) {
    return send(Call.get("/v1/ledger").query(params.toQuery()), LedgerPage.class);
  }

  /** {@code GET /v1/whoami}. Needs {@code organizations.read}. The workspace behind the token. */
  public Whoami whoami() {
    return send(Call.get("/v1/whoami"), Whoami.class);
  }

  /** {@code POST /v1/capability-requests}. Ask looot for a missing provider or job. */
  public CapabilityRequestReceipt capabilityRequest(CapabilityRequest request) {
    ObjectNode body = JsonNodeFactory.instance.objectNode();
    String requestId = request.getRequestId();
    body.put("requestId", requestId != null ? requestId : "req-" + UUID.randomUUID());
    body.put("title", request.getTitle());
    body.put("description", request.getDescription());
    if (request.getDesiredInputs() != null) {
      ArrayNode list = body.putArray("desiredInputs");
      request.getDesiredInputs().forEach(list::add);
    }
    if (request.getDesiredOutputs() != null) {
      ArrayNode list = body.putArray("desiredOutputs");
      request.getDesiredOutputs().forEach(list::add);
    }
    String key = request.getIdempotencyKey();
    body.put("idempotencyKey", key != null ? key : newIdempotencyKey());
    Call call = Call.post("/v1/capability-requests", body);
    call.retrySafe = false;
    return send(call, CapabilityRequestReceipt.class);
  }

  // ---- transport ----

  static String newIdempotencyKey() {
    return "sdk-" + UUID.randomUUID();
  }

  /** Percent-encodes one path segment, so {@code a/b} stays one segment. */
  static String segment(String value) {
    Objects.requireNonNull(value, "path segment");
    return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
  }

  private static void putOrRemove(Map<String, String> query, String key, String value) {
    if (value == null) {
      query.remove(key);
    } else {
      query.put(key, value);
    }
  }

  private <T> T send(Call call, Class<T> type) {
    if (call.auth && token == null) {
      throw new LoootError(
          401,
          "missing_token",
          call.method + " " + call.path + " needs a token: set LOOOT_TOKEN or pass token",
          null,
          null,
          false,
          null,
          null,
          null,
          null);
    }
    HttpRequest request = buildRequest(call);
    for (int attempt = 0; ; attempt++) {
      LoootError error;
      try {
        HttpResponse<byte[]> response = http.send(request, HttpResponse.BodyHandlers.ofByteArray());
        int status = response.statusCode();
        if (status >= 200 && status < 300) {
          return decode(call, response, type);
        }
        error = errorFrom(call, response);
      } catch (HttpTimeoutException e) {
        error = transportError("timeout", call.method + " " + call.path + " timed out after " + timeout.toSeconds() + " s", e);
      } catch (IOException e) {
        error = transportError("network_error", call.method + " " + call.path + " failed: " + e.getMessage(), e);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        throw new LoootError(0, "interrupted", call.method + " " + call.path + " was interrupted", null, null, false, null, null, null, e);
      }
      if (attempt >= maxRetries || !shouldRetry(call, error, attempt)) {
        throw error;
      }
      sleep(retryDelay(error, attempt));
    }
  }

  private static boolean shouldRetry(Call call, LoootError error, int attempt) {
    if (error.getStatus() == 0) {
      return call.retrySafe && error.isRetryable();
    }
    if (error.getStatus() == 429) {
      return true;
    }
    if (error.getStatus() == 500) {
      // Once at most, and only for the gateway's own code, not for a proxy's bare 500.
      return attempt == 0
          && call.retrySafe
          && "internal_error".equals(error.getCode())
          && error.isRetryable();
    }
    return error.getStatus() == 503 && !"billing_unavailable".equals(error.getCode());
  }

  static Duration retryDelay(LoootError error, int attempt) {
    Double after = error.getRetryAfterSeconds();
    double seconds = after != null && after >= 0 ? after : 0.5 * Math.pow(2, attempt);
    return Duration.ofMillis(Math.round(Math.min(seconds, MAX_RETRY_WAIT_SECONDS) * 1000));
  }

  private void sleep(Duration duration) {
    try {
      sleeper.sleep(duration);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new LoootError(0, "interrupted", "Interrupted while waiting", null, null, false, null, null, null, e);
    }
  }

  private static LoootError transportError(String code, String message, Throwable cause) {
    return new LoootError(0, code, message, null, null, true, null, null, null, cause);
  }

  private HttpRequest buildRequest(Call call) {
    StringBuilder url = new StringBuilder(baseUrl).append(call.path);
    if (!call.query.isEmpty()) {
      StringJoiner joiner = new StringJoiner("&");
      call.query.forEach(
          (key, value) ->
              joiner.add(
                  URLEncoder.encode(key, StandardCharsets.UTF_8)
                      + "="
                      + URLEncoder.encode(value, StandardCharsets.UTF_8)));
      url.append('?').append(joiner);
    }
    HttpRequest.Builder builder =
        HttpRequest.newBuilder(URI.create(url.toString()))
            .timeout(timeout)
            .header("Accept", "application/json")
            .header("User-Agent", userAgent);
    if (call.auth) {
      builder.header("Authorization", "Bearer " + token);
    }
    if (agent != null) {
      builder.header("X-Looot-Agent", agent);
    }
    if (call.body != null) {
      builder.header("Content-Type", "application/json");
      builder.method(call.method, HttpRequest.BodyPublishers.ofString(call.body.toString(), StandardCharsets.UTF_8));
    } else if ("POST".equals(call.method)) {
      builder.POST(HttpRequest.BodyPublishers.noBody());
    } else {
      builder.GET();
    }
    return builder.build();
  }

  @SuppressWarnings("unchecked")
  private <T> T decode(Call call, HttpResponse<byte[]> response, Class<T> type) {
    if (call.binary) {
      return (T) new MediaDownload(response.body(), response.headers().firstValue("content-type").orElse(null));
    }
    try {
      byte[] bytes = response.body();
      JsonNode node = bytes.length == 0 ? JsonNodeFactory.instance.objectNode() : MAPPER.readTree(bytes);
      T value = MAPPER.treeToValue(node, type);
      if (value instanceof LoootObject) {
        ((LoootObject) value).attachJson(node);
      }
      return value;
    } catch (IOException e) {
      throw new LoootError(
          response.statusCode(),
          "invalid_json",
          call.method + " " + call.path + " returned a body this SDK could not read: " + e.getMessage(),
          response.headers().firstValue("x-request-id").orElse(null),
          new String(response.body(), StandardCharsets.UTF_8),
          false,
          null,
          null,
          null,
          e);
    }
  }

  private static LoootError errorFrom(Call call, HttpResponse<byte[]> response) {
    int status = response.statusCode();
    HttpHeaders headers = response.headers();
    String text = new String(response.body(), StandardCharsets.UTF_8);
    Object body = text;
    JsonNode json = null;
    try {
      if (!text.isBlank()) {
        json = MAPPER.readTree(text);
        body = json;
      }
    } catch (IOException ignored) {
      // Not JSON: keep the raw text as the body.
    }
    JsonNode err = json != null && json.path("error").isObject() ? json.get("error") : null;
    String code = textOf(err, "code").orElse("http_" + status);
    String message =
        textOf(err, "message").orElse(call.method + " " + call.path + " failed with HTTP " + status);
    String requestId =
        textOf(err, "requestId").orElseGet(() -> headers.firstValue("x-request-id").orElse(null));
    Boolean retryable = err != null && err.path("retryable").isBoolean() ? err.get("retryable").asBoolean() : null;
    String retryHint = textOf(err, "retryHint").orElse(null);
    Double retryAfter = numberOf(json, "retryAfterSeconds");
    if (retryAfter == null) {
      retryAfter = numberOf(err, "retryAfterSeconds");
    }
    if (retryAfter == null) {
      retryAfter = headers.firstValue("retry-after").map(Looot::parseSeconds).orElse(null);
    }
    TopUp topUp = null;
    JsonNode topUpNode = json != null && json.path("topUp").isObject() ? json.get("topUp") : null;
    if (topUpNode == null && err != null && err.path("topUp").isObject()) {
      topUpNode = err.get("topUp");
    }
    if (topUpNode != null) {
      try {
        topUp = MAPPER.treeToValue(topUpNode, TopUp.class);
        topUp.attachJson(topUpNode);
      } catch (IOException ignored) {
        // Leave topUp null; the body still has it.
      }
    }
    return new LoootError(status, code, message, requestId, body, retryable, retryHint, retryAfter, topUp, null);
  }

  private static Optional<String> textOf(JsonNode node, String field) {
    if (node == null || !node.path(field).isTextual()) {
      return Optional.empty();
    }
    return Optional.of(node.get(field).asText());
  }

  private static Double numberOf(JsonNode node, String field) {
    return node != null && node.path(field).isNumber() ? node.get(field).asDouble() : null;
  }

  private static Double parseSeconds(String value) {
    try {
      return Double.parseDouble(value.trim());
    } catch (NumberFormatException e) {
      return null; // An HTTP-date retry-after falls back to the backoff.
    }
  }

  /** One HTTP call. */
  private static final class Call {
    final String method;
    final String path;
    final JsonNode body;
    Map<String, String> query = new LinkedHashMap<>();
    boolean auth = true;
    boolean binary = false;
    boolean retrySafe = true;

    private Call(String method, String path, JsonNode body) {
      this.method = method;
      this.path = path;
      this.body = body;
    }

    static Call get(String path) {
      return new Call("GET", path, null);
    }

    static Call post(String path, JsonNode body) {
      return new Call("POST", path, body);
    }

    Call query(Map<String, String> values) {
      this.query = values;
      return this;
    }

    Call noAuth() {
      this.auth = false;
      return this;
    }
  }

  private static final class Page<T> {
    final List<T> items;
    final String nextCursor;

    Page(List<T> items, String nextCursor) {
      this.items = items != null ? items : new ArrayList<>();
      this.nextCursor = nextCursor;
    }
  }

  /** Follows {@code nextCursor} until it is null, fetching one page at a time. */
  private static final class CursorIterator<T> implements Iterator<T> {
    private final Function<String, Page<T>> fetch;
    private String cursor;
    private boolean done;
    private Iterator<T> current = java.util.Collections.emptyIterator();

    CursorIterator(Function<String, Page<T>> fetch, String startCursor) {
      this.fetch = fetch;
      this.cursor = startCursor;
    }

    @Override
    public boolean hasNext() {
      while (!current.hasNext() && !done) {
        Page<T> page = fetch.apply(cursor);
        current = page.items.iterator();
        cursor = page.nextCursor;
        done = cursor == null || cursor.isEmpty();
      }
      return current.hasNext();
    }

    @Override
    public T next() {
      if (!hasNext()) {
        throw new NoSuchElementException();
      }
      return current.next();
    }
  }

  /** Builds a {@link Looot} client. */
  public static final class Builder {
    private String token;
    private boolean tokenSet;
    private String baseUrl;
    private Duration timeout;
    private String agent;
    private Integer maxRetries;
    private HttpClient httpClient;
    private UnaryOperator<String> env;
    private Sleeper sleeper;

    private Builder() {}

    /** The bearer token. When never called, the client reads {@code LOOOT_TOKEN}, then {@code LOOOT_API_KEY}. An empty string means no token. */
    public Builder token(String token) {
      this.token = token;
      this.tokenSet = true;
      return this;
    }

    /** Another base URL, for example a local gateway. Trailing slashes are dropped. */
    public Builder baseUrl(String baseUrl) {
      this.baseUrl = baseUrl;
      return this;
    }

    /** Per-request timeout. Default 75 s. */
    public Builder timeout(Duration timeout) {
      this.timeout = timeout;
      return this;
    }

    /** Your app or agent name, sent as {@code X-Looot-Agent}, at most 64 characters. Analytics only. */
    public Builder agent(String agent) {
      this.agent = agent;
      return this;
    }

    /**
     * Automatic retries on 429, retryable 503 and transport failures, 0 to 2. Default 2. A 500
     * {@code internal_error} is retried once at most.
     */
    public Builder maxRetries(int maxRetries) {
      this.maxRetries = maxRetries;
      return this;
    }

    /** Your own {@link HttpClient}, for a proxy, an executor or tests. */
    public Builder httpClient(HttpClient httpClient) {
      this.httpClient = httpClient;
      return this;
    }

    Builder env(UnaryOperator<String> env) {
      this.env = env;
      return this;
    }

    Builder sleeper(Sleeper sleeper) {
      this.sleeper = sleeper;
      return this;
    }

    /** The client. */
    public Looot build() {
      return new Looot(this);
    }
  }
}
