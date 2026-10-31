package ai.looot;

import java.util.Objects;

/**
 * A run of one catalog endpoint, for {@link Looot#run(RunRequest)}.
 *
 * <pre>{@code
 * RunRequest.of("icypeas-email-verify", Map.of("email", "jane.doe@example.com"))
 *     .idempotencyKey("verify-jane-doe-1")
 *     .waitSeconds(20);
 * }</pre>
 */
public final class RunRequest {
  private final String endpointId;
  private final Object input;
  private String idempotencyKey;
  private Fallback fallback;
  private Object output;
  private String waitValue;

  private RunRequest(String endpointId, Object input) {
    this.endpointId = Objects.requireNonNull(endpointId, "endpointId");
    this.input = Objects.requireNonNull(input, "input");
  }

  /** A run of {@code endpointId} with {@code input}, any object Jackson can write as JSON. */
  public static RunRequest of(String endpointId, Object input) {
    return new RunRequest(endpointId, input);
  }

  /**
   * Your own key, built from your record (for example {@code lead-4821-email}), so a retry
   * replays the run instead of paying twice. The SDK generates {@code sdk-<uuid>} when unset.
   */
  public RunRequest idempotencyKey(String idempotencyKey) {
    this.idempotencyKey = idempotencyKey;
    return this;
  }

  /** Try the next provider on a miss or a failure. */
  public RunRequest fallback(Fallback fallback) {
    this.fallback = fallback;
    return this;
  }

  /** {@code true} is {@link Fallback#on()}; {@code false} sends no fallback field. */
  public RunRequest fallback(boolean fallback) {
    this.fallback = fallback ? Fallback.on() : null;
    return this;
  }

  /** Output selection pin, sent as is. */
  public RunRequest output(Object output) {
    this.output = output;
    return this;
  }

  /** Wait up to this many seconds (0 to 60) for the run to settle before the answer comes back. */
  public RunRequest waitSeconds(int seconds) {
    if (seconds < 0 || seconds > 60) {
      throw new IllegalArgumentException("waitSeconds must be 0 to 60, got " + seconds);
    }
    this.waitValue = Integer.toString(seconds);
    return this;
  }

  /** Wait the gateway's default window (20 s). Sends {@code wait=true}. */
  public RunRequest waitDefault() {
    this.waitValue = "true";
    return this;
  }

  String getEndpointId() {
    return endpointId;
  }

  Object getInput() {
    return input;
  }

  String getIdempotencyKey() {
    return idempotencyKey;
  }

  Fallback getFallback() {
    return fallback;
  }

  Object getOutput() {
    return output;
  }

  String getWaitValue() {
    return waitValue;
  }
}
