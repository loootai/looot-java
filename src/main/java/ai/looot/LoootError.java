package ai.looot;

import ai.looot.model.TopUp;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.Map;

/**
 * The one error type of this SDK. Raised for every non-2xx answer, for a token route called
 * without a token ({@code missing_token}), and for transport failures ({@code status} 0, code
 * {@code network_error} or {@code timeout}).
 *
 * <p>A failed run is not an error: it comes back as a {@link ai.looot.model.Run} with {@code
 * status: "failed"}.
 */
public class LoootError extends RuntimeException {
  private static final long serialVersionUID = 1L;

  private static final Map<String, String> HINTS =
      Map.ofEntries(
          Map.entry("validation_error", "Fix the field named in the message, then send the request again."),
          Map.entry("runs_cursor_invalid", "Page again with no cursor."),
          Map.entry("catalog_cursor_stale", "The catalog changed. Page again with no cursor."),
          Map.entry("missing_token", "Set LOOOT_TOKEN or pass a token to the client."),
          Map.entry("unauthorized", "The token is not valid. Create a new one in the looot dashboard."),
          Map.entry("token_revoked", "The token was revoked. Create a new one in the looot dashboard."),
          Map.entry("insufficient_balance", "Add credit with the top-up link, then run again with a new idempotency key."),
          Map.entry("key_spend_limit_reached", "Raise this key's monthly spend limit in the looot dashboard."),
          Map.entry("forbidden", "The token lacks the scope this route needs. Add the scope."),
          Map.entry("platform_operator_required", "Only a looot operator can call this route."),
          Map.entry("idempotency_conflict", "This key was used for a different request. Use a new idempotency key."),
          Map.entry("rows_mode_unsupported", "Drop the rows option for this endpoint."),
          Map.entry("too_many_inflight_runs", "Wait for the retry-after time, then retry with the same idempotency key."),
          Map.entry("run_rate_limited", "Wait for the retry-after time, then retry with the same idempotency key."),
          Map.entry("rate_limit_exceeded", "Wait for the retry-after time, then retry with the same idempotency key."),
          Map.entry("internal_error", "Retry once. If it repeats, report the request id to looot."),
          Map.entry("catalog_loading", "The catalog is loading. Wait for the retry-after time, then retry."),
          Map.entry("storage_busy", "Wait for the retry-after time, then retry with the same idempotency key."),
          Map.entry("storage_uncertain", "Wait for the retry-after time, then retry with the same idempotency key."),
          Map.entry("runtime_bridge_timeout", "Wait for the retry-after time, then retry with the same idempotency key."),
          Map.entry("billing_unavailable", "Billing is down on looot's side. Try again later."),
          Map.entry("network_error", "The request did not reach looot. Check the network and retry."),
          Map.entry("timeout", "No answer before the timeout. Retry with the same idempotency key, or raise the timeout."));

  private final int status;
  private final String code;
  private final String requestId;
  private final transient Object body;
  private final boolean retryable;
  private final String retryHint;
  private final Double retryAfterSeconds;
  private final transient TopUp topUp;

  LoootError(
      int status,
      String code,
      String message,
      String requestId,
      Object body,
      Boolean retryable,
      String retryHint,
      Double retryAfterSeconds,
      TopUp topUp,
      Throwable cause) {
    super(message, cause);
    this.status = status;
    this.code = code;
    this.requestId = requestId;
    this.body = body;
    this.retryable = retryable != null ? retryable : defaultRetryable(status, code);
    this.retryHint = retryHint != null ? retryHint : HINTS.get(code);
    this.retryAfterSeconds = retryAfterSeconds;
    this.topUp = topUp;
  }

  /** Retryable by the contract table: 429, 500, and 503 except {@code billing_unavailable}. */
  static boolean defaultRetryable(int status, String code) {
    if (status == 0) {
      return "network_error".equals(code) || "timeout".equals(code);
    }
    if (status == 503) {
      return !"billing_unavailable".equals(code);
    }
    return status == 429 || status == 500;
  }

  /** The HTTP status, or 0 for a transport failure. */
  public int getStatus() {
    return status;
  }

  /** The gateway's {@code error.code}, else {@code http_<status>}. Never a closed set. */
  public String getCode() {
    return code;
  }

  /** The gateway's request id, from the body or the {@code x-request-id} header. May be null. */
  public String getRequestId() {
    return requestId;
  }

  /** The decoded body: a {@link JsonNode}, or the raw text when it was not JSON. Null for local errors. */
  public Object getBody() {
    return body;
  }

  /** The decoded body as JSON, or null when it was not JSON. */
  public JsonNode getBodyJson() {
    return body instanceof JsonNode ? (JsonNode) body : null;
  }

  /** True when the same request may succeed later. */
  public boolean isRetryable() {
    return retryable;
  }

  /** One sentence on what to do next. */
  public String getRetryHint() {
    return retryHint;
  }

  /** Seconds to wait before retrying, from the body or the {@code retry-after} header. May be null. */
  public Double getRetryAfterSeconds() {
    return retryAfterSeconds;
  }

  /** On a 402 {@code insufficient_balance}: where the user adds credit. May be null. */
  public TopUp getTopUp() {
    return topUp;
  }

  @Override
  public String toString() {
    return "LoootError{status="
        + status
        + ", code="
        + code
        + (requestId != null ? ", requestId=" + requestId : "")
        + ", retryable="
        + retryable
        + ", message="
        + getMessage()
        + "}";
  }
}
